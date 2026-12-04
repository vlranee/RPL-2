package com.mycompany.starent.view.admin;

import com.mycompany.starent.controller.AdminController;
import com.mycompany.starent.model.Barang;
import com.mycompany.starent.model.PenyewaanRow;
import com.mycompany.starent.model.Ringkasan;
import com.mycompany.starent.util.Format;
import com.mycompany.starent.util.Session;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Dashboard admin: ringkasan angka, transaksi terbaru, dan stok yang menipis. */
public class DashboardPage extends JPanel implements UI.Refreshable {

    private final AdminController controller;
    private final JPanel cardsRow = new JPanel(new GridLayout(2, 3, 14, 14));
    private final JLabel lblSapa = UI.muted(" ");
    private final DefaultTableModel modelTerbaru = UI.model("Kode", "Pelanggan", "Tanggal Sewa", "Total", "Status");
    private final DefaultTableModel modelMenipis = UI.model("Barang", "Stok");

    public DashboardPage(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel head = new JPanel(new GridLayout(2, 1));
        head.setOpaque(false);
        head.add(UI.title("Dashboard"));
        head.add(lblSapa);
        add(head, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        cardsRow.setOpaque(false);
        cardsRow.setPreferredSize(new Dimension(0, 170));
        body.add(cardsRow, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridBagLayout());
        lower.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridy = 0;

        JTable t1 = UI.table(modelTerbaru);
        UI.alignRight(t1, 3);
        UI.widths(t1, 165, 115, 90, 85, 70);
        UI.statusColumn(t1, 4);
        c.gridx = 0; c.weightx = 0.72; c.insets = new Insets(0, 0, 0, 14);
        lower.add(panelTabel("Transaksi Terbaru", t1), c);

        JTable t2 = UI.table(modelMenipis);
        UI.alignRight(t2, 1);
        c.gridx = 1; c.weightx = 0.28; c.insets = new Insets(0, 0, 0, 0);
        lower.add(panelTabel("Stok Menipis (3 atau kurang)", t2), c);

        body.add(lower, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel panelTabel(String judul, JTable table) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        JLabel l = UI.label(judul);
        l.setFont(Theme.BOLD);
        p.add(l, BorderLayout.NORTH);
        p.add(UI.scroll(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel summaryCard(String label, String value, Color accent) {
        JPanel p = UI.card();
        p.setLayout(new BorderLayout(0, 6));
        JLabel l = UI.muted(label);
        JLabel v = new JLabel(value);
        v.setFont(Theme.BIG);
        v.setForeground(accent);
        p.add(l, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
        try {
            Ringkasan r = controller.ringkasan();
            lblSapa.setText("Halo, " + Session.nama() + ". Berikut kondisi usaha hari ini.");

            cardsRow.removeAll();
            cardsRow.add(summaryCard("Jenis Barang", String.valueOf(r.jenisBarang), Theme.SIDEBAR));
            cardsRow.add(summaryCard("Total Stok Tersedia", String.valueOf(r.totalStok), Theme.SIDEBAR));
            cardsRow.add(summaryCard("Pelanggan Terdaftar", String.valueOf(r.totalPelanggan), Theme.SIDEBAR));
            cardsRow.add(summaryCard("Sewa Berjalan", String.valueOf(r.sewaBerjalan), Theme.WARN));
            cardsRow.add(summaryCard("Sewa Terlambat", String.valueOf(r.sewaTerlambat),
                    r.sewaTerlambat > 0 ? Theme.DANGER : Theme.SIDEBAR));
            cardsRow.add(summaryCard("Pendapatan Bulan Ini", Format.rupiah(r.pendapatanBulanIni), Theme.ACCENT));
            cardsRow.revalidate();
            cardsRow.repaint();

            modelTerbaru.setRowCount(0);
            for (PenyewaanRow p : r.terbaru) {
                modelTerbaru.addRow(new Object[]{p.kode, p.namaPelanggan, Format.tanggalPendek(p.tanggalSewa),
                        Format.rupiah(p.totalSewa), p.statusTampil()});
            }
            modelMenipis.setRowCount(0);
            for (Barang b : r.stokMenipis) modelMenipis.addRow(new Object[]{b.nama, b.stok});
        } catch (Exception e) {
            UI.error(this, e);
        }
    }
}
