package com.mycompany.starent.service;

import com.mycompany.starent.config.DB;
import com.mycompany.starent.dao.BarangDao;
import com.mycompany.starent.dao.PenyewaanDao;
import com.mycompany.starent.model.Barang;
import com.mycompany.starent.model.CartItem;
import com.mycompany.starent.model.PenyewaanRow;
import com.mycompany.starent.util.AppException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Proses inti: pelanggan menyewa (checkout) dan admin memproses pengembalian. */
public class SewaService {

    public static final int MAKS_HARI = 30;

    private final BarangDao barangDao = new BarangDao();
    private final PenyewaanDao penyewaanDao = new PenyewaanDao();

    /**
     * Checkout keranjang. Semua langkah (cek stok, kurangi stok, simpan transaksi) dalam
     * SATU transaksi database: kalau satu gagal, semuanya dibatalkan.
     * @return kode penyewaan baru
     */
    public String checkout(int idPelanggan, List<CartItem> cart, LocalDate tglSewa, int lamaHari)
            throws AppException {
        if (cart.isEmpty()) throw new AppException("Keranjang masih kosong.");
        if (lamaHari < 1 || lamaHari > MAKS_HARI) {
            throw new AppException("Lama sewa harus 1-" + MAKS_HARI + " hari.");
        }
        if (tglSewa.isBefore(LocalDate.now())) {
            throw new AppException("Tanggal sewa tidak boleh sebelum hari ini.");
        }

        try (Connection c = DB.get()) {
            c.setAutoCommit(false);
            try {
                long totalSewa = 0, totalDeposit = 0;
                // 1) kunci baris barang, cek stok, hitung ulang memakai harga TERBARU dari database
                Barang[] terkini = new Barang[cart.size()];
                for (int i = 0; i < cart.size(); i++) {
                    CartItem item = cart.get(i);
                    Barang b = barangDao.findByIdForUpdate(c, item.barang.id);
                    if (b == null) throw new AppException("Barang \"" + item.barang.nama + "\" sudah tidak tersedia.");
                    if (b.stok < item.jumlah) {
                        throw new AppException("Stok \"" + b.nama + "\" tidak cukup (tersisa " + b.stok + ").");
                    }
                    terkini[i] = b;
                    totalSewa += b.hargaPerHari * item.jumlah * lamaHari;
                    totalDeposit += b.deposit * item.jumlah;
                }
                // 2) simpan header + detail, kurangi stok
                String kode = penyewaanDao.kodeBerikutnya(c, tglSewa);
                int idPenyewaan = penyewaanDao.insert(c, kode, idPelanggan, tglSewa,
                        tglSewa.plusDays(lamaHari), lamaHari, totalSewa, totalDeposit);
                for (int i = 0; i < cart.size(); i++) {
                    Barang b = terkini[i];
                    int jml = cart.get(i).jumlah;
                    penyewaanDao.insertDetail(c, idPenyewaan, b.id, jml, b.hargaPerHari,
                            b.hargaPerHari * jml * lamaHari);
                    barangDao.ubahStok(c, b.id, -jml);
                }
                c.commit();
                return kode;
            } catch (AppException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AppException("Gagal menyimpan penyewaan: " + e.getMessage(), e);
        }
    }

    /** Denda = hari terlambat x tarif sewa per hari seluruh barang. */
    public static long hitungDenda(PenyewaanRow p, LocalDate tglAktual) {
        long hari = Math.max(0, ChronoUnit.DAYS.between(p.tanggalKembaliRencana, tglAktual));
        return hari * (p.totalSewa / p.lamaHari);
    }

    public static int hariTerlambat(PenyewaanRow p, LocalDate tglAktual) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(p.tanggalKembaliRencana, tglAktual));
    }

    /** Admin menandai barang sudah kembali: stok dipulihkan, status jadi Selesai. */
    public void kembalikan(int idPenyewaan, LocalDate tglAktual, String catatan) throws AppException {
        try (Connection c = DB.get()) {
            c.setAutoCommit(false);
            try {
                PenyewaanRow p = penyewaanDao.findByIdForUpdate(c, idPenyewaan);
                if (p == null) throw new AppException("Transaksi tidak ditemukan.");
                if (!"Berjalan".equals(p.status)) throw new AppException("Transaksi ini sudah selesai.");
                if (tglAktual.isBefore(p.tanggalSewa)) {
                    throw new AppException("Tanggal kembali tidak boleh sebelum tanggal sewa.");
                }
                for (int[] d : penyewaanDao.findDetailStok(c, idPenyewaan)) {
                    barangDao.ubahStok(c, d[0], d[1]);
                }
                penyewaanDao.insertPengembalian(c, idPenyewaan, tglAktual, hariTerlambat(p, tglAktual),
                        hitungDenda(p, tglAktual), catatan == null || catatan.isBlank() ? null : catatan.trim());
                penyewaanDao.ubahStatus(c, idPenyewaan, "Selesai");
                c.commit();
            } catch (AppException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AppException("Gagal memproses pengembalian: " + e.getMessage(), e);
        }
    }
}
