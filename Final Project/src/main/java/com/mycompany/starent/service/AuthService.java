package com.mycompany.starent.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.mycompany.starent.dao.AdminDao;
import com.mycompany.starent.dao.PelangganDao;
import com.mycompany.starent.model.Akun;
import com.mycompany.starent.model.Pelanggan;
import com.mycompany.starent.util.AppException;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** Aturan login dan pendaftaran (validasi + hash password). */
public class AuthService {

    /** Kode rahasia untuk mendaftar sebagai admin. Ganti lewat env STARENT_ADMIN_CODE. */
    public static final String KODE_ADMIN = envOrDefault("STARENT_ADMIN_CODE", "STARENT-ADMIN");

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern ANGKA = Pattern.compile("^\\d+$");

    private final AdminDao adminDao = new AdminDao();
    private final PelangganDao pelangganDao = new PelangganDao();

    /** Cari di tabel admin dulu, lalu pelanggan. Username unik di kedua tabel. */
    public Akun login(String username, String password) throws AppException {
        if (username.isEmpty() || password.isEmpty()) {
            throw new AppException("Username dan password wajib diisi!");
        }
        try {
            Akun akun = adminDao.findByUsername(username);
            if (akun == null) akun = pelangganDao.findByUsername(username);
            if (akun == null || !BCrypt.verifyer().verify(password.toCharArray(), akun.passwordHash).verified) {
                throw new AppException("Username atau password salah!");
            }
            return akun;
        } catch (SQLException e) {
            throw new AppException("Koneksi database gagal: " + e.getMessage(), e);
        }
    }

    public void daftarPelanggan(Pelanggan p, String password, String konfirmasi) throws AppException {
        p.username = p.username.trim();
        if (p.nama.isBlank() || p.noIdentitas.isBlank() || p.noTelepon.isBlank() || p.alamat.isBlank()) {
            throw new AppException("Semua data diri wajib diisi!");
        }
        cekAkun(p.username, password, konfirmasi);
        if (!p.noIdentitas.matches("\\d{16}")) {
            throw new AppException("No. KTP harus 16 digit angka.");
        }
        if (!ANGKA.matcher(p.noTelepon).matches() || p.noTelepon.length() < 8 || p.noTelepon.length() > 15) {
            throw new AppException("No. telepon harus angka (8-15 digit).");
        }
        try {
            pelangganDao.insert(p, hash(password));
        } catch (SQLException e) {
            throw new AppException("Pendaftaran gagal: " + e.getMessage(), e);
        }
    }

    public void daftarAdmin(String username, String password, String konfirmasi, String kode) throws AppException {
        username = username.trim();
        cekAkun(username, password, konfirmasi);
        if (!KODE_ADMIN.equals(kode)) {
            throw new AppException("Kode admin salah!");
        }
        try {
            adminDao.insert(username, hash(password));
        } catch (SQLException e) {
            throw new AppException("Pendaftaran gagal: " + e.getMessage(), e);
        }
    }

    // ---- aturan yang sama untuk semua jenis akun ----
    private void cekAkun(String username, String password, String konfirmasi) throws AppException {
        if (username.isEmpty() || password.isEmpty() || konfirmasi.isEmpty()) {
            throw new AppException("Username dan password wajib diisi!");
        }
        if (!USERNAME.matcher(username).matches()) {
            throw new AppException("Username 4-20 karakter: huruf, angka, atau underscore.");
        }
        if (password.length() < 6) {
            throw new AppException("Password minimal 6 karakter.");
        }
        if (!password.equals(konfirmasi)) {
            throw new AppException("Konfirmasi password tidak sama!");
        }
        try {
            if (adminDao.findByUsername(username) != null || pelangganDao.findByUsername(username) != null) {
                throw new AppException("Username sudah dipakai!");
            }
        } catch (SQLException e) {
            throw new AppException("Koneksi database gagal: " + e.getMessage(), e);
        }
    }

    private static String hash(String password) {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray());
    }

    private static String envOrDefault(String key, String def) {
        String v = System.getenv(key);
        return (v == null || v.isEmpty()) ? def : v;
    }
}
