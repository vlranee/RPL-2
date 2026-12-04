package com.mycompany.starent.service;

import com.mycompany.starent.dao.BarangDao;
import com.mycompany.starent.dao.PelangganDao;
import com.mycompany.starent.dao.PenyewaanDao;
import com.mycompany.starent.model.Ringkasan;
import com.mycompany.starent.util.AppException;
import java.sql.SQLException;

/** Mengumpulkan angka-angka untuk dashboard admin. */
public class DashboardService {

    private final BarangDao barangDao = new BarangDao();
    private final PelangganDao pelangganDao = new PelangganDao();
    private final PenyewaanDao penyewaanDao = new PenyewaanDao();

    public Ringkasan ringkasan() throws AppException {
        try {
            Ringkasan r = new Ringkasan();
            int[] brg = barangDao.hitung();
            r.jenisBarang = brg[0];
            r.totalStok = brg[1];
            r.totalPelanggan = pelangganDao.count();
            int[] st = penyewaanDao.hitungStatus();
            r.sewaBerjalan = st[0];
            r.sewaTerlambat = st[1];
            r.sewaSelesai = st[2];
            long[] uang = penyewaanDao.hitungPendapatan();
            r.pendapatanBulanIni = uang[0];
            r.pendapatanTotal = uang[1];
            r.terbaru = penyewaanDao.findTerbaru(6);
            r.stokMenipis = barangDao.stokMenipis(3);
            return r;
        } catch (SQLException e) {
            throw new AppException("Gagal memuat dashboard: " + e.getMessage(), e);
        }
    }
}
