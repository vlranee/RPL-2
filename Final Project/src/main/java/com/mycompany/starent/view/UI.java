package com.mycompany.starent.view;

import com.mycompany.starent.util.AppException;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Pembuat komponen Swing yang seragam supaya semua halaman tampil konsisten. */
public final class UI {

    /** Halaman yang datanya perlu dimuat ulang setiap kali dibuka. */
    public interface Refreshable { void refresh(); }

    private UI() { }

    // ---------- teks ----------
    public static JLabel title(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.TITLE);
        l.setForeground(Theme.SIDEBAR);
        return l;
    }

    public static JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.BODY);
        l.setForeground(Theme.TEXT);
        return l;
    }

    public static JLabel muted(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.BODY);
        l.setForeground(Theme.MUTED);
        return l;
    }

    // ---------- tombol ----------
    public static JButton button(String text, ActionListener a) { return styled(text, Theme.ACCENT, a); }
    public static JButton dangerButton(String text, ActionListener a) { return styled(text, Theme.DANGER, a); }
    public static JButton neutralButton(String text, ActionListener a) { return styled(text, Theme.SIDEBAR, a); }

    private static JButton styled(String text, Color bg, ActionListener a) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(Theme.BOLD);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.addActionListener(a);
        return b;
    }

    /** Tombol teks biasa (tampak seperti link). */
    public static JButton link(String text, ActionListener a) {
        JButton b = new JButton(text);
        b.setFont(Theme.BODY);
        b.setForeground(Theme.ACCENT);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(a);
        return b;
    }

    // ---------- kartu & input ----------
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Theme.CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)));
        return p;
    }

    public static JTextField field(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(Theme.BODY);
        return f;
    }

    public static JSpinner dateSpinner(LocalDate init) {
        JSpinner s = new JSpinner(new SpinnerDateModel(toDate(init), null, null, java.util.Calendar.DAY_OF_MONTH));
        s.setEditor(new JSpinner.DateEditor(s, "dd-MM-yyyy"));
        s.setFont(Theme.BODY);
        return s;
    }

    public static LocalDate dateValue(JSpinner s) {
        return ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    // ---------- tabel ----------
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setFont(Theme.BODY);
        t.setRowHeight(28);
        t.getTableHeader().setFont(Theme.BOLD);
        t.setGridColor(Theme.LINE);
        t.setSelectionBackground(new Color(0xD7E6DD));
        t.setSelectionForeground(Theme.TEXT);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        return t;
    }

    public static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Mengatur lebar awal kolom (piksel); tabel tetap menyesuaikan jika ruang sempit. */
    public static void widths(JTable t, int... w) {
        for (int i = 0; i < w.length; i++) t.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
    }

    public static void alignRight(JTable t, int... columns) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : columns) t.getColumnModel().getColumn(c).setCellRenderer(r);
    }

    /** Memberi warna pada kolom status: Terlambat merah, Berjalan oranye, Selesai hijau. */
    public static void statusColumn(JTable t, int column) {
        t.getColumnModel().getColumn(column).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                String s = String.valueOf(v);
                Color col = Theme.TEXT;
                if ("Terlambat".equals(s)) col = Theme.DANGER;
                else if ("Berjalan".equals(s)) col = Theme.WARN;
                else if ("Selesai".equals(s)) col = Theme.ACCENT;
                comp.setForeground(col);
                comp.setFont(Theme.BOLD);
                return comp;
            }
        });
    }

    // ---------- pesan ----------
    public static void error(Component parent, Exception e) {
        if (!(e instanceof AppException)) e.printStackTrace();
        String msg = e instanceof AppException ? e.getMessage() : "Terjadi kesalahan: " + e.getMessage();
        JOptionPane.showMessageDialog(parent, msg, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "StaRent Camp", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
