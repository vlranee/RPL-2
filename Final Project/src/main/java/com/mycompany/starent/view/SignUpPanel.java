package com.mycompany.starent.view;

import com.mycompany.starent.Main;
import com.mycompany.starent.controller.AuthController;
import com.mycompany.starent.model.Pelanggan;
import com.mycompany.starent.util.AppException;
import java.awt.*;
import javax.swing.*;

/** Pendaftaran akun: pelanggan (data diri lengkap) atau admin (butuh kode admin). */
public class SignUpPanel extends JPanel {

    private static final String PELANGGAN = "Pelanggan";
    private static final String ADMIN = "Admin";

    private final AuthController controller = new AuthController();

    private final JComboBox<String> cmbPeran = new JComboBox<>(new String[]{PELANGGAN, ADMIN});
    private final JTextField txtUser = UI.field(20);
    private final JPasswordField txtPass = new JPasswordField(20);
    private final JPasswordField txtKonfirmasi = new JPasswordField(20);

    private final JTextField txtNama = UI.field(20);
    private final JTextField txtKtp = UI.field(20);
    private final JTextField txtTelp = UI.field(20);
    private final JTextArea txtAlamat = new JTextArea(3, 20);
    private final JPasswordField txtKodeAdmin = new JPasswordField(20);

    private final CardLayout extraLayout = new CardLayout();
    private final JPanel extra = new JPanel(extraLayout);

    public SignUpPanel() {
        setLayout(new GridBagLayout());
        setBackground(Theme.BG);

        JPanel card = UI.card();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 36, 20, 36));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        c.gridy = row++; c.insets = new Insets(0, 0, 14, 0);
        card.add(UI.title("Buat Akun Baru"), c);

        row = tambah(card, c, row, "Daftar sebagai", cmbPeran);
        row = tambah(card, c, row, "Username", txtUser);
        row = tambah(card, c, row, "Password (min. 6 karakter)", txtPass);
        row = tambah(card, c, row, "Konfirmasi password", txtKonfirmasi);

        // bagian yang berubah sesuai peran
        JPanel formPelanggan = new JPanel(new GridBagLayout());
        formPelanggan.setOpaque(false);
        GridBagConstraints p = new GridBagConstraints();
        p.gridx = 0;
        p.fill = GridBagConstraints.HORIZONTAL;
        int pr = 0;
        pr = tambah(formPelanggan, p, pr, "Nama lengkap", txtNama);
        pr = tambah(formPelanggan, p, pr, "No. KTP (16 digit)", txtKtp);
        pr = tambah(formPelanggan, p, pr, "No. telepon", txtTelp);
        txtAlamat.setFont(Theme.BODY);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        tambah(formPelanggan, p, pr, "Alamat", new JScrollPane(txtAlamat));

        JPanel formAdmin = new JPanel(new GridBagLayout());
        formAdmin.setOpaque(false);
        GridBagConstraints a = new GridBagConstraints();
        a.gridx = 0;
        a.fill = GridBagConstraints.HORIZONTAL;
        tambah(formAdmin, a, 0, "Kode admin (dari pemilik toko)", txtKodeAdmin);

        extra.setOpaque(false);
        extra.add(formPelanggan, PELANGGAN);
        extra.add(formAdmin, ADMIN);
        c.gridy = row++; c.insets = new Insets(0, 0, 0, 0);
        card.add(extra, c);

        cmbPeran.addActionListener(e -> {
            extraLayout.show(extra, (String) cmbPeran.getSelectedItem());
            revalidate();
        });

        c.gridy = row++; c.insets = new Insets(14, 0, 6, 0);
        card.add(UI.button("Daftar", e -> doSignUp()), c);
        c.gridy = row; c.insets = new Insets(0, 0, 0, 0);
        card.add(UI.link("Sudah punya akun? Login", e -> Main.showLogin()), c);

        add(card);
    }

    /** Menambah pasangan label + input ke panel; mengembalikan nomor baris berikutnya. */
    private int tambah(JPanel panel, GridBagConstraints c, int row, String label, JComponent input) {
        c.gridy = row++; c.insets = new Insets(4, 0, 2, 0);
        panel.add(UI.label(label), c);
        c.gridy = row++; c.insets = new Insets(0, 0, 6, 0);
        if (input instanceof JPasswordField) input.setFont(Theme.BODY);
        panel.add(input, c);
        return row;
    }

    private void doSignUp() {
        String pass = new String(txtPass.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());
        try {
            if (ADMIN.equals(cmbPeran.getSelectedItem())) {
                controller.daftarAdmin(txtUser.getText(), pass, konfirmasi,
                        new String(txtKodeAdmin.getPassword()));
            } else {
                Pelanggan p = new Pelanggan();
                p.username = txtUser.getText();
                p.nama = txtNama.getText().trim();
                p.noIdentitas = txtKtp.getText().trim();
                p.noTelepon = txtTelp.getText().trim();
                p.alamat = txtAlamat.getText().trim();
                controller.daftarPelanggan(p, pass, konfirmasi);
            }
            UI.info(this, "Pendaftaran berhasil! Silakan login.");
            Main.showLogin();
        } catch (AppException e) {
            UI.error(this, e);
        }
    }
}
