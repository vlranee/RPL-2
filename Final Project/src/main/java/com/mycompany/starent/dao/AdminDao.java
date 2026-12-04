package com.mycompany.starent.dao;

import com.mycompany.starent.config.DB;
import com.mycompany.starent.model.Akun;
import java.sql.*;

public class AdminDao {

    public Akun findByUsername(String username) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id_admin, username, password FROM admin WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Akun a = new Akun();
                a.role = Akun.Role.ADMIN;
                a.id = rs.getInt("id_admin");
                a.username = rs.getString("username");
                a.nama = a.username;
                a.passwordHash = rs.getString("password");
                return a;
            }
        }
    }

    public void insert(String username, String passwordHash) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO admin(username, password) VALUES (?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.executeUpdate();
        }
    }
}
