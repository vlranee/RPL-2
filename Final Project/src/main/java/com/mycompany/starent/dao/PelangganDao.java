package com.mycompany.starent.dao;

import com.mycompany.starent.config.DB;
import com.mycompany.starent.model.Akun;
import com.mycompany.starent.model.Pelanggan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PelangganDao {

    public Akun findByUsername(String username) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id_pelanggan, username, nama, password FROM pelanggan WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Akun a = new Akun();
                a.role = Akun.Role.PELANGGAN;
                a.id = rs.getInt("id_pelanggan");
                a.username = rs.getString("username");
                a.nama = rs.getString("nama");
                a.passwordHash = rs.getString("password");
                return a;
            }
        }
    }

    public void insert(Pelanggan p, String passwordHash) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO pelanggan(username, password, nama, no_identitas, no_telepon, alamat) "
                   + "VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, p.username);
            ps.setString(2, passwordHash);
            ps.setString(3, p.nama);
            ps.setString(4, p.noIdentitas);
            ps.setString(5, p.noTelepon);
            ps.setString(6, p.alamat);
            ps.executeUpdate();
        }
    }

    public List<Pelanggan> findAll(String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Pelanggan> list = new ArrayList<>();
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id_pelanggan, username, nama, no_identitas, no_telepon, alamat FROM pelanggan "
                   + "WHERE nama LIKE ? OR username LIKE ? OR no_telepon LIKE ? ORDER BY nama")) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pelanggan p = new Pelanggan();
                    p.id = rs.getInt("id_pelanggan");
                    p.username = rs.getString("username");
                    p.nama = rs.getString("nama");
                    p.noIdentitas = rs.getString("no_identitas");
                    p.noTelepon = rs.getString("no_telepon");
                    p.alamat = rs.getString("alamat");
                    list.add(p);
                }
            }
        }
        return list;
    }

    public int count() throws SQLException {
        try (Connection c = DB.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM pelanggan")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
