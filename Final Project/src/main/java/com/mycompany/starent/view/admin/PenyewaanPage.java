package com.mycompany.starent.view.admin;

import com.mycompany.starent.controller.AdminController;
import com.mycompany.starent.controller.InvoiceController;
import com.mycompany.starent.model.PenyewaanRow;
import com.mycompany.starent.util.Format;
import com.mycompany.starent.view.Theme;
import com.mycompany.starent.view.UI;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Daftar semua transaksi penyewaan + cetak invoice (JasperReports). */
public class PenyewaanPage extends JPanel implements UI.Refreshable {

    private final AdminController controller;
    private final InvoiceController invoice = new InvoiceController();
    private final DefaultTableModel model = UI.model("Kode", "Pelanggan", "Tanggal Sewa",
            "Kembali (Rencana)", "Total Sewa", "Deposit", "Status");
    private final JTable table = UI.table(model);
    private List<PenyewaanRow> rows = new ArrayList<>();

    public PenyewaanPage(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        add(UI.title("Penyewaan"), BorderLayout.NORTH);
        UI.alignRight(table, 4, 5);
        UI.widths(table, 150, 140, 120, 130, 100, 100, 80);
        UI.statusColumn(table, 6);
        add(UI.scroll(table), BorderLayout.CENTER);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(UI.button("Preview Invoice", e -> cetak(false)));
        bar.add(UI.button("Simpan PDF", e -> cetak(true)));
        bar.add(UI.neutralButton("Refresh", e -> refresh()));
        add(bar, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            rows = controller.semuaPenyewaan();
            model.setRowCount(0);
            for (PenyewaanRow r : rows) {
                model.addRow(new Object[]{r.kode, r.namaPelanggan, Format.tanggal(r.tanggalSewa),
                        Format.tanggal(r.tanggalKembaliRencana), Format.rupiah(r.totalSewa),
                        Format.rupiah(r.totalDeposit), r.statusTampil()});
            }
        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void cetak(boolean simpanPdf) {
        int row = table.getSelectedRow();
        if (row < 0) {
            UI.info(this, "Pilih satu transaksi dulu.");
            return;
        }
        PenyewaanRow p = rows.get(table.convertRowIndexToModel(row));
        try {
            if (!simpanPdf) {
                invoice.preview(p.id);
                return;
            }
            File f = invoice.simpanPdf(this, p.id);
            if (f != null) UI.info(this, "Invoice disimpan:\n" + f);
        } catch (Exception e) {
            UI.error(this, e);
        }
    }
}
