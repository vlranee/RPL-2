package com.mycompany.starent.view.pelanggan;

import com.mycompany.starent.controller.PelangganController;
import com.mycompany.starent.model.CartItem;
import com.mycompany.starent.util.AppException;
import com.mycompany.starent.util.Format;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Keranjang: atur jumlah, tanggal dan lama sewa, lalu "Sewa Sekarang". */
public class KeranjangPage extends JPanel implements UI.Refreshable {

    private final PelangganController controller;
    private final Runnable onBerubah;   // isi keranjang berubah (perbarui badge)
    private final Runnable onSelesai;   // checkout berhasil (pindah ke riwayat)
    private final DefaultTableModel model = UI.model("Barang", "Harga/Hari", "Jumlah", "Subtotal");
    private final JTable table = UI.table(model);
    private final JSpinner spnTanggal = UI.dateSpinner(LocalDate.now());
    private final JSpinner spnLama = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JLabel lblKembali = UI.label("-");
    private final JLabel lblSewa = UI.label("Rp0");
    private final JLabel lblDeposit = UI.label("Rp0");
    private final JLabel lblTotal = new JLabel("Rp0");

    public KeranjangPage(PelangganController controller, Runnable onBerubah, Runnable onSelesai) {
        this.controller = controller;
        this.onBerubah = onBerubah;
        this.onSelesai = onSelesai;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        add(UI.title("Keranjang Sewa"), BorderLayout.NORTH);

        UI.alignRight(table, 1, 2, 3);
        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.setOpaque(false);
        tengah.add(UI.scroll(table), BorderLayout.CENTER);
        JPanel aksiItem = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksiItem.setOpaque(false);
        aksiItem.add(UI.neutralButton("Ubah Jumlah", e -> ubahJumlah()));
        aksiItem.add(UI.dangerButton("Hapus Item", e -> hapus()));
        tengah.add(aksiItem, BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);

        // ringkasan di kanan
        JPanel kartu = UI.card();
        kartu.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        c.gridx = 0;
        c.gridwidth = 2;
        int row = 0;
        c.gridy = row++; kartu.add(UI.label("Tanggal sewa"), c);
        c.gridy = row++; kartu.add(spnTanggal, c);
        c.gridy = row++; kartu.add(UI.label("Lama sewa (hari)"), c);
        c.gridy = row++; kartu.add(spnLama, c);
        c.gridy = row++; kartu.add(UI.muted("Dikembalikan paling lambat:"), c);
        c.gridy = row++; kartu.add(lblKembali, c);
        c.gridy = row++; c.insets = new Insets(14, 0, 4, 0); kartu.add(new JSeparator(), c);

        c.insets = new Insets(4, 0, 4, 0);
        c.gridwidth = 1;
        c.gridy = row; c.gridx = 0; kartu.add(UI.label("Total sewa"), c);
        c.gridx = 1; lblSewa.setHorizontalAlignment(SwingConstants.RIGHT); kartu.add(lblSewa, c);
        row++;
        c.gridy = row; c.gridx = 0; kartu.add(UI.label("Deposit (dikembalikan)"), c);
        c.gridx = 1; lblDeposit.setHorizontalAlignment(SwingConstants.RIGHT); kartu.add(lblDeposit, c);
        row++;
        JLabel tl = UI.label("Total dibayar");
        tl.setFont(Theme.BOLD);
        c.gridy = row; c.gridx = 0; kartu.add(tl, c);
        lblTotal.setFont(Theme.BOLD.deriveFont(18f));
        lblTotal.setForeground(Theme.ACCENT);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        c.gridx = 1; kartu.add(lblTotal, c);
        row++;
        c.gridy = row; c.gridx = 0; c.gridwidth = 2; c.insets = new Insets(16, 0, 0, 0);
        kartu.add(UI.button("Sewa Sekarang", e -> checkout()), c);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        kanan.setPreferredSize(new Dimension(350, 0));   // lebar kolom kanan; tinggi mengikuti isi
        kanan.add(kartu, BorderLayout.NORTH);
        add(kanan, BorderLayout.EAST);

        spnLama.addChangeListener(e -> hitung());
        spnTanggal.addChangeListener(e -> hitung());
    }

    @Override
    public void refresh() {
        spnTanggal.setValue(java.util.Date.from(
                LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
        hitung();
    }

    private int lama() { return (Integer) spnLama.getValue(); }

    /** Menghitung ulang tabel dan total (dipanggil saat isi keranjang / lama sewa berubah). */
    private void hitung() {
        int lama = lama();
        model.setRowCount(0);
        for (CartItem i : controller.keranjang()) {
            model.addRow(new Object[]{i.barang.nama, Format.rupiah(i.barang.hargaPerHari), i.jumlah,
                    Format.rupiah(i.subtotal(lama))});
        }
        long sewa = controller.totalSewa(lama);
        long deposit = controller.totalDeposit();
        lblSewa.setText(Format.rupiah(sewa));
        lblDeposit.setText(Format.rupiah(deposit));
        lblTotal.setText(Format.rupiah(sewa + deposit));
        lblKembali.setText(Format.tanggal(UI.dateValue(spnTanggal).plusDays(lama)));
    }

    private int terpilih() {
        int row = table.getSelectedRow();
        if (row < 0) UI.info(this, "Pilih satu item di keranjang dulu.");
        return row < 0 ? -1 : table.convertRowIndexToModel(row);
    }

    private void ubahJumlah() {
        int i = terpilih();
        if (i < 0) return;
        List<CartItem> items = controller.keranjang();
        JSpinner s = new JSpinner(new SpinnerNumberModel(items.get(i).jumlah, 1, 99, 1));
        int ok = JOptionPane.showConfirmDialog(this, s, "Jumlah " + items.get(i).barang.nama,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            controller.ubahJumlah(i, (Integer) s.getValue());
            hitung();
        } catch (AppException e) {
            UI.error(this, e);
        }
    }

    private void hapus() {
        int i = terpilih();
        if (i < 0) return;
        controller.hapus(i);
        hitung();
        onBerubah.run();
    }

    private void checkout() {
        if (controller.keranjang().isEmpty()) {
            UI.info(this, "Keranjang masih kosong. Pilih barang dari Katalog dulu.");
            return;
        }
        long total = controller.totalSewa(lama()) + controller.totalDeposit();
        if (!UI.confirm(this, "Sewa sekarang?\nTotal yang dibayar: " + Format.rupiah(total)
                + "\n(sudah termasuk deposit " + Format.rupiah(controller.totalDeposit()) + ")")) return;
        try {
            String kode = controller.checkout(UI.dateValue(spnTanggal), lama());
            UI.info(this, "Penyewaan berhasil!\nKode: " + kode
                    + "\nSilakan ambil barang di toko dan tunjukkan invoice dari menu Riwayat Sewa.");
            onSelesai.run();
        } catch (AppException e) {
            UI.error(this, e);
            hitung();
        }
    }
}
