package com.mycompany.starent.service;

import com.mycompany.starent.dao.PenyewaanDao;
import com.mycompany.starent.model.InvoiceItem;
import com.mycompany.starent.model.PenyewaanRow;
import com.mycompany.starent.util.AppException;
import com.mycompany.starent.util.Format;
import com.mycompany.starent.util.Session;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Menyusun parameter + daftar barang invoice (JasperReports) dari data penyewaan. */
public class InvoiceService {

    /** Hasil siap pakai untuk JasperReports. */
    public static class InvoiceData {
        public final Map<String, Object> params;
        public final List<InvoiceItem> items;
        public final String kode;

        InvoiceData(Map<String, Object> params, List<InvoiceItem> items, String kode) {
            this.params = params;
            this.items = items;
            this.kode = kode;
        }
    }

    private final PenyewaanDao dao = new PenyewaanDao();

    public InvoiceData buatInvoice(int idPenyewaan) throws AppException {
        try {
            PenyewaanRow p = dao.findById(idPenyewaan);
            if (p == null) throw new AppException("Penyewaan id " + idPenyewaan + " tidak ditemukan");
            // pelanggan hanya boleh mencetak invoice miliknya sendiri
            if (!Session.isAdmin() && p.idPelanggan != Session.userId()) {
                throw new AppException("Anda tidak berhak mencetak invoice ini.");
            }

            String durasi = p.lamaHari + " hari";
            List<InvoiceItem> items = new ArrayList<>();
            for (Object[] d : dao.findDetail(idPenyewaan)) {
                items.add(new InvoiceItem(
                    (String) d[0], (String) d[1], (Integer) d[2],
                    Format.rupiah((Long) d[3]), durasi, Format.rupiah((Long) d[4])));
            }

            Map<String, Object> m = new HashMap<>();
            m.put("KODE_TRANSAKSI", p.kode);
            m.put("NAMA_PELANGGAN", p.namaPelanggan);
            m.put("NO_HP", p.noTelepon);
            m.put("ALAMAT_PELANGGAN", p.alamat);
            m.put("JENIS_IDENTITAS", "KTP - " + p.noIdentitas);
            m.put("PERIODE_SEWA", Format.tanggal(p.tanggalSewa) + " s/d "
                    + Format.tanggal(p.tanggalKembaliRencana));
            m.put("NAMA_ADMIN", Session.isAdmin() ? Session.nama() : "Pemesanan mandiri");
            m.put("TOTAL_SEWA", Format.rupiah(p.totalSewa));
            m.put("TOTAL_DEPOSIT", Format.rupiah(p.totalDeposit));
            m.put("GRAND_TOTAL", Format.rupiah(p.totalSewa + p.totalDeposit));
            return new InvoiceData(m, items, p.kode);
        } catch (SQLException e) {
            throw new AppException("Gagal membuat invoice: " + e.getMessage(), e);
        }
    }
}
