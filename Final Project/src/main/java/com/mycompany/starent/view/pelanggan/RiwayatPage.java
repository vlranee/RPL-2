package com.mycompany.starent.view.pelanggan;

import com.mycompany.starent.controller.InvoiceController;
import com.mycompany.starent.controller.PelangganController;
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

/** Riwayat penyewaan milik pelanggan yang sedang login + cetak invoice. */
public class RiwayatPage extends JPanel implements UI.Refreshable {

    private final PelangganController controller;
    private final InvoiceController invoice = new InvoiceController();
    private final DefaultTableModel model = UI.model("Kode", "Tanggal Sewa", "Kembali (Rencana)",
            "Total Sewa", "Deposit", "Status");
    private final JTable table = UI.table(model);
    private List<PenyewaanRow> rows = new ArrayList<>();

    public RiwayatPage(PelangganController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        add(UI.title("Riwayat Sewa"), BorderLayout.NORTH);
        UI.alignRight(table, 3, 4);
        UI.widths(table, 160, 140, 150, 110, 110, 80);
        UI.statusColumn(table, 5);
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
            rows = controller.riwayat();
            model.setRowCount(0);
            for (PenyewaanRow r : rows) {
                model.addRow(new Object[]{r.kode, Format.tanggal(r.tanggalSewa),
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
