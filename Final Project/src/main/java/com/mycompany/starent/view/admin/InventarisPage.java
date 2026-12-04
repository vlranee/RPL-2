package com.mycompany.starent.view.admin;

import com.mycompany.starent.controller.AdminController;
import com.mycompany.starent.model.Barang;
import com.mycompany.starent.util.Format;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Inventaris: cari, filter, tambah, ubah, dan hapus barang. */
public class InventarisPage extends JPanel implements UI.Refreshable {

    private static final String SEMUA = "Semua kategori";

    private final AdminController controller;
    private final JTextField txtCari = UI.field(18);
    private final JComboBox<String> cmbKategori = new JComboBox<>();
    private final DefaultTableModel model = UI.model("Kode", "Nama", "Kategori", "Harga/Hari", "Deposit", "Stok");
    private final JTable table = UI.table(model);
    private List<Barang> rows = new ArrayList<>();
    private boolean memuatKategori;

    public InventarisPage(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(UI.title("Inventaris"), BorderLayout.NORTH);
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

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(UI.button("Tambah Barang", e -> form(null)));
        bar.add(UI.neutralButton("Ubah", e -> ubah()));
        bar.add(UI.dangerButton("Hapus", e -> hapus()));
        add(bar, BorderLayout.SOUTH);

        txtCari.addActionListener(e -> muat());
        cmbKategori.addActionListener(e -> { if (!memuatKategori) muat(); });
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
        } catch (Exception e) {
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
            rows = controller.barang(txtCari.getText(), kategori);
            model.setRowCount(0);
            for (Barang b : rows) {
                model.addRow(new Object[]{b.kode, b.nama, b.kategori, Format.rupiah(b.hargaPerHari),
                        Format.rupiah(b.deposit), b.stok});
            }
        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private Barang terpilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UI.info(this, "Pilih satu barang dulu.");
            return null;
        }
        return rows.get(table.convertRowIndexToModel(row));
    }

    private void ubah() {
        Barang b = terpilih();
        if (b != null) form(b);
    }

    private void form(Barang b) {
        BarangDialog d = new BarangDialog(SwingUtilities.getWindowAncestor(this), controller, b);
        d.setVisible(true);
        if (d.berhasil()) refresh();
    }

    private void hapus() {
        Barang b = terpilih();
        if (b == null) return;
        if (!UI.confirm(this, "Hapus barang \"" + b.nama + "\"?")) return;
        try {
            controller.hapusBarang(b.id);
            refresh();
        } catch (Exception e) {
            UI.error(this, e);
        }
    }
}
