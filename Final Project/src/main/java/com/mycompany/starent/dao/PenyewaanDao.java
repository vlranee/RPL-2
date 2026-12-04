package com.mycompany.starent.dao;

import com.mycompany.starent.config.DB;
import com.mycompany.starent.model.PenyewaanRow;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PenyewaanDao {

    private static final String SELECT_HEADER =
        "SELECT p.id_penyewaan, p.id_pelanggan, p.kode_penyewaan, p.tanggal_sewa, p.tanggal_kembali_rencana, "
      + "p.lama_hari, p.total_sewa, p.total_deposit, p.status, "
      + "c.nama, c.no_identitas, c.no_telepon, c.alamat "
      + "FROM penyewaan p JOIN pelanggan c ON c.id_pelanggan = p.id_pelanggan ";

    public List<PenyewaanRow> findAll() throws SQLException {
        return query(SELECT_HEADER + "ORDER BY p.id_penyewaan DESC", null);
    }

    public List<PenyewaanRow> findTerbaru(int limit) throws SQLException {
        return query(SELECT_HEADER + "ORDER BY p.id_penyewaan DESC LIMIT " + limit, null);
    }

    public List<PenyewaanRow> findByPelanggan(int idPelanggan) throws SQLException {
        return query(SELECT_HEADER + "WHERE p.id_pelanggan = ? ORDER BY p.id_penyewaan DESC", idPelanggan);
    }

    public List<PenyewaanRow> findBerjalan() throws SQLException {
        return query(SELECT_HEADER + "WHERE p.status = 'Berjalan' ORDER BY p.tanggal_kembali_rencana", null);
    }

    public PenyewaanRow findById(int id) throws SQLException {
        List<PenyewaanRow> l = query(SELECT_HEADER + "WHERE p.id_penyewaan = ?", id);
        return l.isEmpty() ? null : l.get(0);
    }

    /** Versi dalam transaksi (baris dikunci). */
    public PenyewaanRow findByIdForUpdate(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_HEADER + "WHERE p.id_penyewaan = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Baris detail: {kode_barang, nama_barang, jumlah, harga_per_hari, subtotal}. */
    public List<Object[]> findDetail(int idPenyewaan) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        try (Connection conn = DB.get();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT b.kode_barang, b.nama_barang, d.jumlah, d.harga_per_hari, d.subtotal "
               + "FROM detail_sewa d JOIN barang b ON b.id_barang = d.id_barang "
               + "WHERE d.id_penyewaan = ? ORDER BY d.id_detail")) {
            ps.setInt(1, idPenyewaan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("kode_barang"), rs.getString("nama_barang"),
                        rs.getInt("jumlah"), rs.getLong("harga_per_hari"),
                        rs.getLong("subtotal")});
                }
            }
        }
        return list;
    }

    /** {id_barang, jumlah} untuk mengembalikan stok. */
    public List<int[]> findDetailStok(Connection c, int idPenyewaan) throws SQLException {
        List<int[]> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id_barang, jumlah FROM detail_sewa WHERE id_penyewaan = ?")) {
            ps.setInt(1, idPenyewaan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new int[]{rs.getInt(1), rs.getInt(2)});
            }
        }
        return list;
    }

    /** Kode berikutnya, mis. SWA-20261203-0001 (urut per hari). */
    public String kodeBerikutnya(Connection c, LocalDate hari) throws SQLException {
        String prefix = "SWA-" + hari.toString().replace("-", "") + "-";
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM penyewaan WHERE kode_penyewaan LIKE ?")) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return prefix + String.format("%04d", rs.getInt(1) + 1);
            }
        }
    }

    public int insert(Connection c, String kode, int idPelanggan, LocalDate sewa, LocalDate kembali,
                      int lamaHari, long totalSewa, long totalDeposit) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO penyewaan(kode_penyewaan, id_pelanggan, tanggal_sewa, tanggal_kembali_rencana, "
              + "lama_hari, total_sewa, total_deposit, status) VALUES (?,?,?,?,?,?,?, 'Berjalan')",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kode);
            ps.setInt(2, idPelanggan);
            ps.setDate(3, Date.valueOf(sewa));
            ps.setDate(4, Date.valueOf(kembali));
            ps.setInt(5, lamaHari);
            ps.setLong(6, totalSewa);
            ps.setLong(7, totalDeposit);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void insertDetail(Connection c, int idPenyewaan, int idBarang, int jumlah,
                             long hargaPerHari, long subtotal) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO detail_sewa(id_penyewaan, id_barang, jumlah, harga_per_hari, subtotal) "
              + "VALUES (?,?,?,?,?)")) {
            ps.setInt(1, idPenyewaan);
            ps.setInt(2, idBarang);
            ps.setInt(3, jumlah);
            ps.setLong(4, hargaPerHari);
            ps.setLong(5, subtotal);
            ps.executeUpdate();
        }
    }

    public void ubahStatus(Connection c, int id, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE penyewaan SET status = ? WHERE id_penyewaan = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void insertPengembalian(Connection c, int idPenyewaan, LocalDate aktual, int hariTerlambat,
                                   long denda, String catatan) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO pengembalian(id_penyewaan, tanggal_kembali_aktual, hari_terlambat, denda, catatan) "
              + "VALUES (?,?,?,?,?)")) {
            ps.setInt(1, idPenyewaan);
            ps.setDate(2, Date.valueOf(aktual));
            ps.setInt(3, hariTerlambat);
            ps.setLong(4, denda);
            ps.setString(5, catatan);
            ps.executeUpdate();
        }
    }

    /** {Berjalan, Terlambat, Selesai}. */
    public int[] hitungStatus() throws SQLException {
        try (Connection c = DB.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT COALESCE(SUM(status='Berjalan'),0), "
               + "COALESCE(SUM(status='Berjalan' AND tanggal_kembali_rencana < CURDATE()),0), "
               + "COALESCE(SUM(status='Selesai'),0) FROM penyewaan")) {
            rs.next();
            return new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(3)};
        }
    }

    /** {pendapatan bulan ini, pendapatan total}: sewa + denda. */
    public long[] hitungPendapatan() throws SQLException {
        try (Connection c = DB.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT "
               + "(SELECT COALESCE(SUM(total_sewa),0) FROM penyewaan "
               + "  WHERE YEAR(tanggal_sewa)=YEAR(CURDATE()) AND MONTH(tanggal_sewa)=MONTH(CURDATE())) "
               + "+ (SELECT COALESCE(SUM(denda),0) FROM pengembalian "
               + "  WHERE YEAR(tanggal_kembali_aktual)=YEAR(CURDATE()) AND MONTH(tanggal_kembali_aktual)=MONTH(CURDATE())), "
               + "(SELECT COALESCE(SUM(total_sewa),0) FROM penyewaan) "
               + "+ (SELECT COALESCE(SUM(denda),0) FROM pengembalian)")) {
            rs.next();
            return new long[]{rs.getLong(1), rs.getLong(2)};
        }
    }

    private List<PenyewaanRow> query(String sql, Integer param) throws SQLException {
        List<PenyewaanRow> list = new ArrayList<>();
        try (Connection conn = DB.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private PenyewaanRow map(ResultSet rs) throws SQLException {
        PenyewaanRow r = new PenyewaanRow();
        r.id = rs.getInt("id_penyewaan");
        r.idPelanggan = rs.getInt("id_pelanggan");
        r.kode = rs.getString("kode_penyewaan");
        r.tanggalSewa = rs.getDate("tanggal_sewa").toLocalDate();
        r.tanggalKembaliRencana = rs.getDate("tanggal_kembali_rencana").toLocalDate();
        r.lamaHari = rs.getInt("lama_hari");
        r.totalSewa = rs.getLong("total_sewa");
        r.totalDeposit = rs.getLong("total_deposit");
        r.status = rs.getString("status");
        r.namaPelanggan = rs.getString("nama");
        r.noIdentitas = rs.getString("no_identitas");
        r.noTelepon = rs.getString("no_telepon");
        r.alamat = rs.getString("alamat");
        return r;
    }
}
