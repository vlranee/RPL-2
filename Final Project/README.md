# StaRent Camp (versi utuh)

Aplikasi desktop Java Swing untuk penyewaan perlengkapan camping. Gabungan dari semua pertemuan: desain (P1), OOP (P2), MVC (P3), JDBC + database, dan JasperReports (P6).

## Fitur
**Semua pengguna:** sign up (pelanggan dengan data diri, admin dengan kode admin) dan login. Peran dikenali otomatis.

**Pelanggan:** katalog barang (cari + filter kategori), keranjang, atur tanggal dan lama sewa, sewa sekarang (stok berkurang otomatis), riwayat sewa, preview invoice dan simpan PDF.

**Admin:** dashboard (ringkasan angka, transaksi terbaru, stok menipis), penyewaan (semua transaksi + invoice), pengembalian (denda otomatis, stok pulih), inventaris (tambah/ubah/hapus barang), daftar pelanggan.

## Cara menjalankan
1. Nyalakan MySQL/MariaDB (mis. XAMPP).
2. Import `database/db_starent.sql` (lewat phpMyAdmin atau `mysql -u root < database/db_starent.sql`).
   **Skrip ini menghapus dan membuat ulang tabel `db_starent`.**
3. Buka folder ini di NetBeans (proyek Maven, Java 17+), **Clean and Build**, lalu Run `com.mycompany.starent.Main`.
   Atau: `mvn compile exec:java`.

Akun contoh:
| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Pelanggan | `budi` | `budi123` |
| Pelanggan | `sari` | `sari123` |

Kode untuk sign up admin: `STARENT-ADMIN` (ganti lewat environment variable `STARENT_ADMIN_CODE`).

Koneksi database default `localhost:3306`, user `root`, tanpa password. Ubah tanpa edit kode lewat `STARENT_DB_URL`, `STARENT_DB_USER`, `STARENT_DB_PASS`.

## Struktur
```
com.mycompany.starent
 ├─ Main                  pindah layar
 ├─ config/DB             koneksi
 ├─ model/                data
 ├─ dao/                  semua SQL
 ├─ service/              aturan bisnis + transaksi
 ├─ controller/           penghubung view dan service
 ├─ report/InvoicePrinter JasperReports
 └─ view/                 login, sign up, admin/, pelanggan/
```

## Aturan
Total sewa = harga/hari x jumlah x lama. Deposit per unit dikembalikan saat barang kembali. Denda = hari terlambat x tarif sewa harian seluruh barang. Barang yang pernah disewa tidak bisa dihapus (set stok 0).

## Logo invoice
Opsional: letakkan `logo.png` atau `logo.jpg` di `src/main/resources/reports/`.
