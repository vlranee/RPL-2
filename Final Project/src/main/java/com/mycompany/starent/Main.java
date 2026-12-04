package com.mycompany.starent;

import com.mycompany.starent.util.Session;
import com.mycompany.starent.view.LoginPanel;
import com.mycompany.starent.view.SignUpPanel;
import com.mycompany.starent.view.admin.AdminShell;
import com.mycompany.starent.view.pelanggan.PelangganShell;
import javax.swing.*;

/** Pintu masuk aplikasi + pengatur perpindahan layar. */
public class Main {
    private static JFrame frame;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("StaRent Camp");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            showLogin();
            frame.setVisible(true);
        });
    }

    public static void showLogin()     { Session.clear(); switchTo(new LoginPanel(), 520, 520); }
    public static void showSignUp()    { switchTo(new SignUpPanel(), 560, 720); }
    public static void showAdmin()     { switchTo(new AdminShell(), 1180, 720); }
    public static void showPelanggan() { switchTo(new PelangganShell(), 1100, 700); }

    private static void switchTo(JPanel panel, int w, int h) {
        frame.setContentPane(panel);
        frame.setSize(w, h);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }
}
