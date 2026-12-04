package com.mycompany.starent.controller;

import com.mycompany.starent.dao.BarangDao;
import com.mycompany.starent.dao.PelangganDao;
import com.mycompany.starent.dao.PenyewaanDao;
import com.mycompany.starent.model.Barang;
import com.mycompany.starent.model.Pelanggan;
import com.mycompany.starent.model.PenyewaanRow;
import com.mycompany.starent.model.Ringkasan;
import com.mycompany.starent.service.DashboardService;
import com.mycompany.starent.service.SewaService;
import com.mycompany.starent.util.AppException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Semua yang dilakukan admin: dashboard, penyewaan, pengembalian, inventaris, pelanggan. */
public class AdminController {

    private final DashboardService dashboardService = new DashboardService();
    private final SewaService sewaService = new SewaService();
    private final BarangDao barangDao = new BarangDao();
    private final PelangganDao pelangganDao = new PelangganDao();
    private final PenyewaanDao penyewaanDao = new PenyewaanDao();

    public Ringkasan ringkasan() throws AppException { return dashboardService.ringkasan(); }

    // ---------- penyewaan & pengembalian ----------
    public List<PenyewaanRow> semuaPenyewaan() throws AppException {
        try {
            return penyewaanDao.findAll();
        } catch (SQLException e) {
            throw new AppException("Gagal memuat penyewaan: " + e.getMessage(), e);
        }
    }

    public List<PenyewaanRow> penyewaanBerjalan() throws AppException {
        try {
            return penyewaanDao.findBerjalan();
        } catch (SQLException e) {
            throw new AppException("Gagal memuat penyewaan: " + e.getMessage(), e);
        }
    }

    public void kembalikan(int idPenyewaan, LocalDate tanggal, String catatan) throws AppException {
        sewaService.kembalikan(idPenyewaan, tanggal, catatan);
    }

    // ---------- inventaris ----------
    public List<Barang> barang(String keyword, String kategori) throws AppException {
        try {
            return barangDao.findAll(keyword, kategori);
        } catch (SQLException e) {
            throw new AppException("Gagal memuat barang: " + e.getMessage(), e);
        }
    }

    public List<String> kategori() throws AppException {
        try {
            return barangDao.kategori();
        } catch (SQLException e) {
            throw new AppException("Gagal memuat kategori: " + e.getMessage(), e);
        }
    }

    /** Simpan barang baru (b.id == 0) atau perubahan barang lama. */
    public void simpanBarang(Barang b) throws AppException {
        b.kode = b.kode.trim().toUpperCase();
        b.nama = b.nama.trim();
        b.kategori = b.kategori.trim();
        if (b.kode.isEmpty() || b.nama.isEmpty() || b.kategori.isEmpty()) {
            throw new AppException("Kode, nama, dan kategori wajib diisi.");
        }
        if (b.hargaPerHari < 0 || b.deposit < 0 || b.stok < 0) {
            throw new AppException("Harga, deposit, dan stok tidak boleh negatif.");
        }
        try {
            if (barangDao.kodeSudahAda(b.kode, b.id)) throw new AppException("Kode barang sudah dipakai.");
            if (b.id == 0) barangDao.insert(b); else barangDao.update(b);
        } catch (SQLException e) {
            throw new AppException("Gagal menyimpan barang: " + e.getMessage(), e);
        }
    }

    public void hapusBarang(int id) throws AppException {
        try {
            barangDao.delete(id);
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new AppException("Barang ini sudah pernah disewa, jadi tidak bisa dihapus. "
                        + "Ubah stoknya menjadi 0 jika tidak ingin disewakan lagi.", e);
            }
            throw new AppException("Gagal menghapus barang: " + e.getMessage(), e);
        }
    }

    // ---------- pelanggan ----------
    public List<Pelanggan> pelanggan(String keyword) throws AppException {
        try {
            return pelangganDao.findAll(keyword);
        } catch (SQLException e) {
            throw new AppException("Gagal memuat pelanggan: " + e.getMessage(), e);
        }
    }
}
