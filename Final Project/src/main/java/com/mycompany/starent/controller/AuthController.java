package com.mycompany.starent.controller;

import com.mycompany.starent.model.Akun;
import com.mycompany.starent.model.Pelanggan;
import com.mycompany.starent.service.AuthService;
import com.mycompany.starent.util.AppException;
import com.mycompany.starent.util.Session;

/** Penghubung LoginPanel / SignUpPanel dengan AuthService. */
public class AuthController {

    private final AuthService service = new AuthService();

    /** Login lalu simpan ke Session. */
    public Akun login(String username, String password) throws AppException {
        Akun akun = service.login(username.trim(), password);
        Session.login(akun);
        return akun;
    }

    public void daftarPelanggan(Pelanggan p, String password, String konfirmasi) throws AppException {
        service.daftarPelanggan(p, password, konfirmasi);
    }

    public void daftarAdmin(String username, String password, String konfirmasi, String kode)
            throws AppException {
        service.daftarAdmin(username, password, konfirmasi, kode);
    }
}
