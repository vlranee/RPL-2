package com.mycompany.starent.model;

/** Hasil pencarian akun saat login (admin atau pelanggan). */
public class Akun {
    public enum Role { ADMIN, PELANGGAN }

    public Role role;
    public int id;
    public String username;
    public String nama;
    public String passwordHash;
}
