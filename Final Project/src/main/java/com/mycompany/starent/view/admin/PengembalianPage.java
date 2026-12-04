package com.mycompany.starent.view.admin;

import com.mycompany.starent.controller.AdminController;
import com.mycompany.starent.model.PenyewaanRow;
import com.mycompany.starent.service.SewaService;
import com.mycompany.starent.util.Format;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Admin memproses barang yang dikembalikan: stok pulih, denda dihitung otomatis. */
public class PengembalianPage extends JPanel implements UI.Refreshable {

    private final AdminController controller;
    private final DefaultTableModel model = UI.model("Kode", "Pelanggan", "Tanggal Sewa",
            "Jatuh Tempo", "Total Sewa", "Status");
    private final JTable table = UI.table(model);
    private final JSpinner spnTanggal = UI.dateSpinner(LocalDate.now());
    private final JTextField txtCatatan = UI.field(24);
    private List<PenyewaanRow> rows = new ArrayList<>();

    public PengembalianPage(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel head = new JPanel(new GridLayout(2, 1));
        head.setOpaque(false);
        head.add(UI.title("Pengembalian"));
        head.add(UI.muted("Pilih transaksi yang masih berjalan, lalu proses saat barang dikembalikan."));
        add(head, BorderLayout.NORTH);

        UI.alignRight(table, 4);
        UI.widths(table, 150, 150, 130, 130, 110, 80);
        UI.statusColumn(table, 5);
        add(UI.scroll(table), BorderLayout.CENTER);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(UI.label("Tanggal kembali:"));
        bar.add(spnTanggal);
        bar.add(UI.label("Catatan:"));
        bar.add(txtCatatan);
        bar.add(UI.button("Proses Pengembalian", e -> proses()));
        add(bar, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            rows = controller.penyewaanBerjalan();
            model.setRowCount(0);
            for (PenyewaanRow r : rows) {
                model.addRow(new Object[]{r.kode, r.namaPelanggan, Format.tanggal(r.tanggalSewa),
                        Format.tanggal(r.tanggalKembaliRencana), Format.rupiah(r.totalSewa), r.statusTampil()});
            }
            spnTanggal.setValue(new java.util.Date());
            txtCatatan.setText("");
        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void proses() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UI.info(this, "Pilih satu transaksi dulu.");
            return;
        }
        PenyewaanRow p = rows.get(table.convertRowIndexToModel(row));
        LocalDate tgl = UI.dateValue(spnTanggal);
        long denda = SewaService.hitungDenda(p, tgl);
        int telat = SewaService.hariTerlambat(p, tgl);

        String pesan = "Proses pengembalian " + p.kode + " (" + p.namaPelanggan + ")?\n\n"
                + "Terlambat: " + telat + " hari\n"
                + "Denda: " + Format.rupiah(denda) + "\n"
                + "Deposit yang dikembalikan: " + Format.rupiah(p.totalDeposit);
        if (!UI.confirm(this, pesan)) return;
        try {
            controller.kembalikan(p.id, tgl, txtCatatan.getText());
            UI.info(this, "Pengembalian diproses. Stok barang sudah dipulihkan.");
            refresh();
        } catch (Exception e) {
            UI.error(this, e);
        }
    }
}
