package com.mycompany.starent.dao;

import com.mycompany.starent.config.DB;
import com.mycompany.starent.model.Barang;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BarangDao {

    private static final String COLS =
            "id_barang, kode_barang, nama_barang, kategori, harga_per_hari, deposit, stok, deskripsi";

    /** keyword dan kategori boleh null/kosong. */
    public List<Barang> findAll(String keyword, String kategori) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM barang WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (nama_barang LIKE ? OR kode_barang LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (kategori != null && !kategori.isEmpty()) {
            sql.append(" AND kategori = ?");
            args.add(kategori);
        }
        sql.append(" ORDER BY kategori, nama_barang");

        List<Barang> list = new ArrayList<>();
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<String> kategori() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection c = DB.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT DISTINCT kategori FROM barang ORDER BY kategori")) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    /** Dipakai di dalam transaksi: baris dikunci supaya stok tidak dobel dipakai. */
    public Barang findByIdForUpdate(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT " + COLS + " FROM barang WHERE id_barang = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void ubahStok(Connection c, int idBarang, int selisih) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE barang SET stok = stok + ? WHERE id_barang = ?")) {
            ps.setInt(1, selisih);
            ps.setInt(2, idBarang);
            ps.executeUpdate();
        }
    }

    public boolean kodeSudahAda(String kode, int kecualiId) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM barang WHERE kode_barang = ? AND id_barang <> ?")) {
            ps.setString(1, kode);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insert(Barang b) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO barang(kode_barang, nama_barang, kategori, harga_per_hari, deposit, stok, deskripsi) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            isi(ps, b);
            ps.executeUpdate();
        }
    }

    public void update(Barang b) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE barang SET kode_barang=?, nama_barang=?, kategori=?, harga_per_hari=?, deposit=?, "
                   + "stok=?, deskripsi=? WHERE id_barang=?")) {
            isi(ps, b);
            ps.setInt(8, b.id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM barang WHERE id_barang = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** @return {jumlah jenis barang, total stok}. */
    public int[] hitung() throws SQLException {
        try (Connection c = DB.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*), COALESCE(SUM(stok),0) FROM barang")) {
            rs.next();
            return new int[]{rs.getInt(1), rs.getInt(2)};
        }
    }

    public List<Barang> stokMenipis(int batas) throws SQLException {
        List<Barang> list = new ArrayList<>();
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT " + COLS + " FROM barang WHERE stok <= ? ORDER BY stok, nama_barang")) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private void isi(PreparedStatement ps, Barang b) throws SQLException {
        ps.setString(1, b.kode);
        ps.setString(2, b.nama);
        ps.setString(3, b.kategori);
        ps.setLong(4, b.hargaPerHari);
        ps.setLong(5, b.deposit);
        ps.setInt(6, b.stok);
        ps.setString(7, b.deskripsi);
    }

    private Barang map(ResultSet rs) throws SQLException {
        Barang b = new Barang();
        b.id = rs.getInt("id_barang");
        b.kode = rs.getString("kode_barang");
        b.nama = rs.getString("nama_barang");
        b.kategori = rs.getString("kategori");
        b.hargaPerHari = rs.getLong("harga_per_hari");
        b.deposit = rs.getLong("deposit");
        b.stok = rs.getInt("stok");
        b.deskripsi = rs.getString("deskripsi");
        return b;
    }
}
