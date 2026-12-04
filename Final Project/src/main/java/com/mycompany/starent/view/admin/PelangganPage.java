package com.mycompany.starent.view.admin;

import com.mycompany.starent.controller.AdminController;
import com.mycompany.starent.model.Pelanggan;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Daftar pelanggan terdaftar (hanya lihat + cari). */
public class PelangganPage extends JPanel implements UI.Refreshable {

    private final AdminController controller;
    private final JTextField txtCari = UI.field(20);
    private final DefaultTableModel model = UI.model("Username", "Nama", "No. KTP", "No. Telepon", "Alamat");

    public PelangganPage(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(UI.title("Pelanggan"), BorderLayout.NORTH);
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);
        filter.add(UI.label("Cari nama / username / telepon:"));
        filter.add(txtCari);
        filter.add(UI.neutralButton("Cari", e -> refresh()));
        top.add(filter, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        add(UI.scroll(UI.table(model)), BorderLayout.CENTER);
        txtCari.addActionListener(e -> refresh());
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (Pelanggan p : controller.pelanggan(txtCari.getText())) {
                model.addRow(new Object[]{p.username, p.nama, p.noIdentitas, p.noTelepon, p.alamat});
            }
        } catch (Exception e) {
            UI.error(this, e);
        }
    }
}
