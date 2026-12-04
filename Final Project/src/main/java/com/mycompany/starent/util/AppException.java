package com.mycompany.starent.util;

/** Kesalahan yang pesannya boleh langsung ditampilkan ke pengguna (validasi, stok habis, dll.). */
public class AppException extends Exception {
    public AppException(String message) { super(message); }
    public AppException(String message, Throwable cause) { super(message, cause); }
}
