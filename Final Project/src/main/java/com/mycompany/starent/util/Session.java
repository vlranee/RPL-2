package com.mycompany.starent.util;

import com.mycompany.starent.model.Akun;

/** Menyimpan siapa yang sedang login (admin atau pelanggan). */
public final class Session {
    private static Akun akun;

    private Session() { }

    public static void login(Akun a) { akun = a; }
    public static void clear() { akun = null; }
    public static Akun get() { return akun; }
    public static boolean isAdmin() { return akun != null && akun.role == Akun.Role.ADMIN; }
    public static int userId() { return akun == null ? 0 : akun.id; }
    public static String nama() { return akun == null ? "-" : akun.nama; }
}
