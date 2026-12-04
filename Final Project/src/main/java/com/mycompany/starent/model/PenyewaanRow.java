package com.mycompany.starent.model;

import java.time.LocalDate;

/** Data penyewaan + pelanggan (untuk daftar dan header invoice). */
public class PenyewaanRow {
    public int id;
    public int idPelanggan;
    public String kode;
    public String namaPelanggan;
    public String noIdentitas;
    public String noTelepon;
    public String alamat;
    public LocalDate tanggalSewa;
    public LocalDate tanggalKembaliRencana;
    public int lamaHari;
    public long totalSewa;
    public long totalDeposit;
    public String status;

    public boolean terlambat() {
        return "Berjalan".equals(status) && LocalDate.now().isAfter(tanggalKembaliRencana);
    }

    /** Status untuk ditampilkan: "Terlambat" jika lewat jatuh tempo. */
    public String statusTampil() {
        return terlambat() ? "Terlambat" : status;
    }
}
