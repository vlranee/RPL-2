package com.mycompany.starent.view.admin;

import com.mycompany.starent.controller.AdminController;
import com.mycompany.starent.model.Barang;
import com.mycompany.starent.util.AppException;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import javax.swing.*;

/** Form tambah / ubah barang. */
public class BarangDialog extends JDialog {

    private final AdminController controller;
    private final Barang barang;          // null = barang baru
    private boolean berhasil;

    private final JTextField txtKode = UI.field(20);
    private final JTextField txtNama = UI.field(20);
    private final JComboBox<String> cmbKategori = new JComboBox<>();
    private final JSpinner spnHarga = new JSpinner(new SpinnerNumberModel(0L, 0L, 100_000_000L, 1000L));
    private final JSpinner spnDeposit = new JSpinner(new SpinnerNumberModel(0L, 0L, 100_000_000L, 1000L));
    private final JSpinner spnStok = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
    private final JTextField txtDeskripsi = UI.field(20);

    public BarangDialog(Window owner, AdminController controller, Barang barang) {
        super(owner, barang == null ? "Tambah Barang" : "Ubah Barang", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.barang = barang;

        cmbKategori.setEditable(true);   // boleh mengetik kategori baru
        try {
            for (String k : controller.kategori()) cmbKategori.addItem(k);
        } catch (AppException e) {
            UI.error(this, e);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        String[] label = {"Kode barang", "Nama barang", "Kategori", "Harga per hari (Rp)",
                          "Deposit per unit (Rp)", "Stok", "Deskripsi"};
        JComponent[] input = {txtKode, txtNama, cmbKategori, spnHarga, spnDeposit, spnStok, txtDeskripsi};
        for (int i = 0; i < label.length; i++) {
            c.gridx = 0; c.gridy = i; c.weightx = 0;
            form.add(UI.label(label[i]), c);
            c.gridx = 1; c.weightx = 1;
            form.add(input[i], c);
        }

        if (barang != null) {
            txtKode.setText(barang.kode);
            txtNama.setText(barang.nama);
            cmbKategori.setSelectedItem(barang.kategori);
            spnHarga.setValue(barang.hargaPerHari);
            spnDeposit.setValue(barang.deposit);
            spnStok.setValue(barang.stok);
            txtDeskripsi.setText(barang.deskripsi == null ? "" : barang.deskripsi);
        }

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bar.setBackground(Theme.BG);
        bar.add(UI.neutralButton("Batal", e -> dispose()));
        bar.add(UI.button("Simpan", e -> simpan()));

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(bar, BorderLayout.SOUTH);
        pack();
        setMinimumSize(new Dimension(440, getHeight()));
        setLocationRelativeTo(owner);
    }

    public boolean berhasil() { return berhasil; }

    private void simpan() {
        Barang b = barang == null ? new Barang() : barang;
        b.kode = txtKode.getText();
        b.nama = txtNama.getText();
        Object k = cmbKategori.getEditor().getItem();
        b.kategori = k == null ? "" : k.toString();
        b.hargaPerHari = ((Number) spnHarga.getValue()).longValue();
        b.deposit = ((Number) spnDeposit.getValue()).longValue();
        b.stok = ((Number) spnStok.getValue()).intValue();
        b.deskripsi = txtDeskripsi.getText().trim();
        try {
            controller.simpanBarang(b);
            berhasil = true;
            dispose();
        } catch (AppException e) {
            UI.error(this, e);
        }
    }
}
