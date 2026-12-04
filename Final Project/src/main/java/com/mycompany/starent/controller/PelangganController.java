package com.mycompany.starent.controller;

import com.mycompany.starent.dao.BarangDao;
import com.mycompany.starent.dao.PenyewaanDao;
import com.mycompany.starent.model.Barang;
import com.mycompany.starent.model.CartItem;
import com.mycompany.starent.model.PenyewaanRow;
import com.mycompany.starent.service.SewaService;
import com.mycompany.starent.util.AppException;
import com.mycompany.starent.util.Session;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Semua yang dilakukan pelanggan: lihat katalog, isi keranjang, sewa, lihat riwayat. */
public class PelangganController {

    private final BarangDao barangDao = new BarangDao();
    private final PenyewaanDao penyewaanDao = new PenyewaanDao();
    private final SewaService sewaService = new SewaService();
    private final List<CartItem> cart = new ArrayList<>();

    // ---------- katalog ----------
    public List<Barang> katalog(String keyword, String kategori) throws AppException {
        try {
            return barangDao.findAll(keyword, kategori);
        } catch (SQLException e) {
            throw new AppException("Gagal memuat katalog: " + e.getMessage(), e);
        }
    }

    public List<String> kategori() throws AppException {
        try {
            return barangDao.kategori();
        } catch (SQLException e) {
            throw new AppException("Gagal memuat kategori: " + e.getMessage(), e);
        }
    }

    // ---------- keranjang ----------
    public List<CartItem> keranjang() { return Collections.unmodifiableList(cart); }

    public void tambahKeKeranjang(Barang b, int jumlah) throws AppException {
        if (jumlah < 1) throw new AppException("Jumlah minimal 1.");
        CartItem ada = null;
        for (CartItem i : cart) if (i.barang.id == b.id) ada = i;
        int sudah = ada == null ? 0 : ada.jumlah;
        if (sudah + jumlah > b.stok) {
            throw new AppException("Stok " + b.nama + " hanya " + b.stok
                    + (sudah > 0 ? " (sudah " + sudah + " di keranjang)." : "."));
        }
        if (ada == null) cart.add(new CartItem(b, jumlah));
        else ada.jumlah += jumlah;
    }

    public void ubahJumlah(int index, int jumlah) throws AppException {
        CartItem i = cart.get(index);
        if (jumlah < 1) throw new AppException("Jumlah minimal 1.");
        if (jumlah > i.barang.stok) throw new AppException("Stok " + i.barang.nama + " hanya " + i.barang.stok + ".");
        i.jumlah = jumlah;
    }

    public void hapus(int index) { cart.remove(index); }

    public long totalSewa(int lamaHari) {
        long t = 0;
        for (CartItem i : cart) t += i.subtotal(lamaHari);
        return t;
    }

    public long totalDeposit() {
        long t = 0;
        for (CartItem i : cart) t += i.deposit();
        return t;
    }

    /** @return kode penyewaan; keranjang dikosongkan jika berhasil. */
    public String checkout(LocalDate tglSewa, int lamaHari) throws AppException {
        String kode = sewaService.checkout(Session.userId(), cart, tglSewa, lamaHari);
        cart.clear();
        return kode;
    }

    // ---------- riwayat ----------
    public List<PenyewaanRow> riwayat() throws AppException {
        try {
            return penyewaanDao.findByPelanggan(Session.userId());
        } catch (SQLException e) {
            throw new AppException("Gagal memuat riwayat: " + e.getMessage(), e);
        }
    }
}
