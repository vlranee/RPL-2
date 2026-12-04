package com.mycompany.starent.model;

import java.util.List;

/** Angka-angka untuk dashboard admin. */
public class Ringkasan {
    public int jenisBarang;
    public int totalStok;
    public int totalPelanggan;
    public int sewaBerjalan;
    public int sewaTerlambat;
    public int sewaSelesai;
    public long pendapatanBulanIni;
    public long pendapatanTotal;
    public List<PenyewaanRow> terbaru;
    public List<Barang> stokMenipis;
}
