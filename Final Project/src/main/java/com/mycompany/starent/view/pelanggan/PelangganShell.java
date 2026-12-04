package com.mycompany.starent.view.pelanggan;

import com.mycompany.starent.Main;
import com.mycompany.starent.controller.PelangganController;
import com.mycompany.starent.util.Session;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

/** Kerangka halaman pelanggan: bar navigasi di atas, isi halaman di bawahnya. */
public class PelangganShell extends JPanel {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, UI.Refreshable> pages = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final PelangganController controller = new PelangganController();

    public PelangganShell() {
        setLayout(new BorderLayout());

        pages.put("Katalog", new KatalogPage(controller, this::perbaruiBadge));
        pages.put("Keranjang", new KeranjangPage(controller, this::perbaruiBadge, () -> { perbaruiBadge(); tampil("Riwayat Sewa"); }));
        pages.put("Riwayat Sewa", new RiwayatPage(controller));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SIDEBAR);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        kiri.setOpaque(false);
        JLabel brand = new JLabel("StaRent Camp   ");
        brand.setFont(Theme.TITLE.deriveFont(18f));
        brand.setForeground(Color.WHITE);
        kiri.add(brand);
        for (String name : pages.keySet()) {
            content.add((Component) pages.get(name), name);
            JButton b = nav(name);
            navButtons.put(name, b);
            kiri.add(b);
        }
        bar.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        JLabel who = new JLabel("Halo, " + Session.nama());
        who.setFont(Theme.BODY);
        who.setForeground(Color.WHITE);
        kanan.add(who);
        kanan.add(UI.button("Logout", e -> {
            if (UI.confirm(this, "Yakin ingin logout?")) Main.showLogin();
        }));
        bar.add(kanan, BorderLayout.EAST);

        content.setBackground(Theme.BG);
        add(bar, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        perbaruiBadge();
        tampil("Katalog");
    }

    private void tampil(String name) {
        pages.get(name).refresh();
        cards.show(content, name);
    }

    private JButton nav(String name) {
        JButton b = new JButton(name);
        b.setFont(Theme.BODY);
        b.setForeground(Color.WHITE);
        b.setBackground(Theme.SIDEBAR);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> tampil(name));
        return b;
    }

    /** Menampilkan jumlah item di keranjang pada tombol navigasi. */
    private void perbaruiBadge() {
        int n = controller.keranjang().size();
        navButtons.get("Keranjang").setText(n == 0 ? "Keranjang" : "Keranjang (" + n + ")");
    }
}
