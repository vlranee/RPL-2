package com.mycompany.starent.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Koneksi database. Default: MySQL/MariaDB lokal (XAMPP) tanpa password.
 * Bisa diganti tanpa ubah kode lewat environment variable
 * STARENT_DB_URL, STARENT_DB_USER, STARENT_DB_PASS.
 */
public final class DB {
    private static final String URL  = env("STARENT_DB_URL", "jdbc:mysql://localhost:3306/db_starent");
    private static final String USER = env("STARENT_DB_USER", "root");
    private static final String PASS = env("STARENT_DB_PASS", "");

    private DB() { }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static String env(String key, String def) {
        String v = System.getenv(key);
        return (v == null || v.isEmpty()) ? def : v;
    }
}
