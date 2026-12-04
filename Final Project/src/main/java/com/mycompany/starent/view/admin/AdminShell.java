package com.mycompany.starent.view.admin;

import com.mycompany.starent.Main;
import com.mycompany.starent.controller.AdminController;
import com.mycompany.starent.util.Session;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

/** Kerangka halaman admin: sidebar menu di kiri, isi halaman di kanan. */
public class AdminShell extends JPanel {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, UI.Refreshable> pages = new LinkedHashMap<>();

    public AdminShell() {
        setLayout(new BorderLayout());
        AdminController controller = new AdminController();

        pages.put("Dashboard", new DashboardPage(controller));
        pages.put("Penyewaan", new PenyewaanPage(controller));
        pages.put("Pengembalian", new PengembalianPage(controller));
        pages.put("Inventaris", new InventarisPage(controller));
        pages.put("Pelanggan", new PelangganPage(controller));

        // ===== Sidebar =====
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(210, 0));
        side.setBorder(BorderFactory.createEmptyBorder(24, 0, 16, 0));

        JLabel brand = new JLabel("StaRent Camp");
        brand.setFont(Theme.TITLE.deriveFont(18f));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 24, 4, 0));
        side.add(brand);

        JLabel who = new JLabel("Admin: " + Session.nama());
        who.setFont(Theme.BODY.deriveFont(12f));
        who.setForeground(new Color(0xB9C4BE));
        who.setAlignmentX(LEFT_ALIGNMENT);
        who.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 0));
        side.add(who);

        for (String name : pages.keySet()) {
            content.add((Component) pages.get(name), name);
            side.add(menuButton(name, () -> tampil(name)));
        }

        side.add(Box.createVerticalGlue());
        side.add(menuButton("Logout", () -> {
            if (UI.confirm(this, "Yakin ingin logout?")) Main.showLogin();
        }));

        content.setBackground(Theme.BG);
        add(side, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        tampil("Dashboard");
    }

    private void tampil(String name) {
        pages.get(name).refresh();
        cards.show(content, name);
    }

    private JButton menuButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(Theme.BODY);
        b.setForeground(Color.WHITE);
        b.setBackground(Theme.SIDEBAR);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setPreferredSize(new Dimension(210, 42));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(Theme.SIDE_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(Theme.SIDEBAR); }
        });
        b.addActionListener(e -> action.run());
        return b;
    }
}
