package com.mycompany.starent.view.pelanggan;

import com.mycompany.starent.controller.PelangganController;
import com.mycompany.starent.model.Barang;
import com.mycompany.starent.util.AppException;
import com.mycompany.starent.util.Format;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Pelanggan melihat barang yang bisa disewa dan memasukkannya ke keranjang. */
public class KatalogPage extends JPanel implements UI.Refreshable {

    private static final String SEMUA = "Semua kategori";

    private final PelangganController controller;
    private final Runnable onKeranjangBerubah;
    private final JTextField txtCari = UI.field(18);
    private final JComboBox<String> cmbKategori = new JComboBox<>();
    private final DefaultTableModel model = UI.model("Kode", "Nama", "Kategori", "Harga/Hari", "Deposit", "Stok");
    private final JTable table = UI.table(model);
    private final JLabel lblDeskripsi = UI.muted("Pilih barang untuk melihat deskripsinya.");
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private List<Barang> rows = new ArrayList<>();
    private boolean memuatKategori;

    public KatalogPage(PelangganController controller, Runnable onKeranjangBerubah) {
        this.controller = controller;
        this.onKeranjangBerubah = onKeranjangBerubah;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(UI.title("Katalog Barang"), BorderLayout.NORTH);
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);
        filter.add(UI.label("Cari:"));
        filter.add(txtCari);
        filter.add(cmbKategori);
        filter.add(UI.neutralButton("Cari", e -> muat()));
        top.add(filter, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        UI.alignRight(table, 3, 4, 5);
        UI.widths(table, 90, 220, 150, 110, 110, 60);
        add(UI.scroll(table), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setOpaque(false);
        bawah.add(lblDeskripsi, BorderLayout.NORTH);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(UI.label("Jumlah:"));
        aksi.add(spnJumlah);
        aksi.add(UI.button("Tambah ke Keranjang", e -> tambah()));
        bawah.add(aksi, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        txtCari.addActionListener(e -> muat());
        cmbKategori.addActionListener(e -> { if (!memuatKategori) muat(); });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0) return;
            Barang b = rows.get(table.convertRowIndexToModel(r));
            lblDeskripsi.setText(b.nama + ": " + (b.deskripsi == null || b.deskripsi.isEmpty() ? "-" : b.deskripsi)
                    + (b.stok == 0 ? "  (STOK HABIS)" : ""));
        });
    }

    @Override
    public void refresh() {
        try {
            memuatKategori = true;
            Object dipilih = cmbKategori.getSelectedItem();
            cmbKategori.removeAllItems();
            cmbKategori.addItem(SEMUA);
            for (String k : controller.kategori()) cmbKategori.addItem(k);
            if (dipilih != null) cmbKategori.setSelectedItem(dipilih);
            if (cmbKategori.getSelectedIndex() < 0) cmbKategori.setSelectedIndex(0);
        } catch (AppException e) {
            UI.error(this, e);
        } finally {
            memuatKategori = false;
        }
        muat();
    }

    private void muat() {
        try {
            Object k = cmbKategori.getSelectedItem();
            String kategori = (k == null || SEMUA.equals(k)) ? "" : (String) k;
            rows = controller.katalog(txtCari.getText(), kategori);
            model.setRowCount(0);
            for (Barang b : rows) {
                model.addRow(new Object[]{b.kode, b.nama, b.kategori, Format.rupiah(b.hargaPerHari),
                        Format.rupiah(b.deposit), b.stok == 0 ? "Habis" : String.valueOf(b.stok)});
            }
        } catch (AppException e) {
            UI.error(this, e);
        }
    }

    private void tambah() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UI.info(this, "Pilih barang dari tabel dulu.");
            return;
        }
        Barang b = rows.get(table.convertRowIndexToModel(row));
        try {
            controller.tambahKeKeranjang(b, (Integer) spnJumlah.getValue());
            onKeranjangBerubah.run();
            UI.info(this, b.nama + " ditambahkan ke keranjang.");
            spnJumlah.setValue(1);
        } catch (AppException e) {
            UI.error(this, e);
        }
    }
}
