package com.mycompany.starent.controller;

import com.mycompany.starent.report.InvoicePrinter;
import com.mycompany.starent.service.InvoiceService;
import com.mycompany.starent.util.AppException;
import java.awt.Component;
import java.io.File;
import javax.swing.JFileChooser;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;

/** Mencetak invoice (JasperReports) dari satu transaksi: pratinjau atau simpan PDF. */
public class InvoiceController {

    private final InvoiceService service = new InvoiceService();

    public void preview(int idPenyewaan) throws AppException {
        InvoiceService.InvoiceData d = service.buatInvoice(idPenyewaan);
        InvoicePrinter.preview(isi(d));
    }

    /** @return file PDF yang tersimpan, atau null jika pengguna membatalkan. */
    public File simpanPdf(Component parent, int idPenyewaan) throws AppException {
        InvoiceService.InvoiceData d = service.buatInvoice(idPenyewaan);
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Invoice-" + d.kode + ".pdf"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null;
        try {
            InvoicePrinter.exportPdf(isi(d), fc.getSelectedFile().getAbsolutePath());
        } catch (JRException e) {
            throw new AppException("Gagal membuat PDF: " + e.getMessage(), e);
        }
        return fc.getSelectedFile();
    }

    private JasperPrint isi(InvoiceService.InvoiceData d) throws AppException {
        try {
            return InvoicePrinter.fill(d.params, d.items);
        } catch (JRException e) {
            throw new AppException("Gagal membuat invoice: " + e.getMessage(), e);
        }
    }
}
