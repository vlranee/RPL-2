package com.mycompany.starent.view;

import com.mycompany.starent.Main;
import com.mycompany.starent.controller.AuthController;
import com.mycompany.starent.model.Akun;
import com.mycompany.starent.util.AppException;
import java.awt.*;
import javax.swing.*;

/** Layar login untuk admin maupun pelanggan (peran dikenali otomatis dari akunnya). */
public class LoginPanel extends JPanel {

    private final AuthController controller = new AuthController();
    private final JTextField txtUser = UI.field(18);
    private final JPasswordField txtPass = new JPasswordField(18);

    public LoginPanel() {
        setLayout(new GridBagLayout());
        setBackground(Theme.BG);

        JPanel card = UI.card();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(32, 40, 28, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridy = 0; c.insets = new Insets(0, 0, 2, 0);
        card.add(UI.title("StaRent Camp"), c);
        c.gridy = 1; c.insets = new Insets(0, 0, 20, 0);
        card.add(UI.muted("Sewa perlengkapan camping, mudah dan rapi"), c);

        c.gridy = 2; c.insets = new Insets(4, 0, 2, 0);
        card.add(UI.label("Username"), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 10, 0);
        card.add(txtUser, c);
        c.gridy = 4; c.insets = new Insets(4, 0, 2, 0);
        card.add(UI.label("Password"), c);
        c.gridy = 5; c.insets = new Insets(0, 0, 18, 0);
        txtPass.setFont(Theme.BODY);
        card.add(txtPass, c);

        c.gridy = 6; c.insets = new Insets(0, 0, 6, 0);
        card.add(UI.button("Masuk", e -> doLogin()), c);
        c.gridy = 7; c.insets = new Insets(0, 0, 0, 0);
        card.add(UI.link("Belum punya akun? Daftar di sini", e -> Main.showSignUp()), c);

        txtPass.addActionListener(e -> doLogin());   // Enter = login
        add(card);
    }

    private void doLogin() {
        try {
            Akun akun = controller.login(txtUser.getText(), new String(txtPass.getPassword()));
            if (akun.role == Akun.Role.ADMIN) Main.showAdmin();
            else Main.showPelanggan();
        } catch (AppException e) {
            UI.error(this, e);
            txtPass.setText("");
        }
    }
}
