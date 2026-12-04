package com.mycompany.starent.model;

/** Satu baris di keranjang pelanggan. */
public class CartItem {
    public final Barang barang;
    public int jumlah;

    public CartItem(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = jumlah;
    }

    public long subtotal(int lamaHari) { return barang.hargaPerHari * jumlah * lamaHari; }
    public long deposit() { return barang.deposit * jumlah; }
}
