# Mykomos

Toko parfum online berbasis Java GUI (Swing) — proyek UAS Praktikum PBO
Kelas A, Universitas Syiah Kuala. Presentasi online, tenggat kumpul
10 Desember 2026 pukul 10.00 WIB.

![Katalog Mykomos](screenshot-katalog.png)

## Tim

| Nama | NIM | Peran |
|------|-----|-------|
| Nabil Aulia Dika | 250810701100090 | PM, tampilan + app shell, dokumentasi, tes, ZIP, submit |
| Mellani Sofie | 250810701100069 | Data + model |
| Hermanda Saputra | 250810701100099 | Foto produk, logo, desain |
| Zahra Febi Maharani | 250810701100006 | Slide presentasi |

## Fitur

- Login dua peran: **Pelanggan** dan **Admin**.
- Katalog 14 produk (8 parfum + 6 printilan) dengan foto, notes, harga, stok.
- Keranjang belanja: tambah, ubah jumlah, hapus item.
- Checkout dengan **QRIS**, **Transfer Bank**, atau **COD**, lengkap dengan
  instruksi pembayaran tiap metode.
- Pesanan masuk sebagai transaksi PENDING; admin menerimanya, stok berkurang,
  dan **invoice** terbit masuk riwayat belanja pelanggan.
- Panel admin: tambah, edit, hapus barang dan terima transaksi masuk.

Konsep OOP yang dipakai: abstraction (`Akun`, `Pembayaran` abstract class),
inheritance (`Admin`/`Customer`, `QRIS`/`Bank`/`COD`), polymorphism
(instruksi pembayaran per metode), encapsulation, collection
(`ArrayList`/`List`), dan exception handling (`LoginGagalException`,
`StokTidakCukupException`, `DataTidakDitemukanException`).

## Cara menjalankan

Butuh JDK 17 atau lebih baru. Jalankan dari folder akar proyek (yang berisi
folder `data/` dan `assets/`):

```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```

Akun demo:

| Peran | Username | Password |
|-------|----------|----------|
| Pelanggan | `customer` | `customer123` |
| Admin | `admin` | `admin123` |

## Uji end-to-end

```bash
javac -d out $(find src test -name "*.java")
java -cp out test.UjiE2E
```

Menguji alur login, keranjang, checkout QRIS/Bank/COD, admin menerima
transaksi, invoice, stok, dan kasus gagal — 18 kasus.

## Struktur

```
src/
  Main.java            titik masuk aplikasi
  model/               model + data (Mellani)
  ui/                  tampilan + app shell (Nabil)
    Tema.java          token warna/font, format rupiah, pemuat foto
    Konteks.java       keadaan bersama (katalog, transaksi, invoice)
    LoginFrame.java    jendela login
    CustomerFrame.java katalog + keranjang pelanggan
    KartuBarang.java   kartu satu produk
    CheckoutDialog.java pilihan pembayaran QRIS/Bank/COD
    InvoiceDialog.java tampilan invoice
    AdminFrame.java    kelola barang + terima transaksi
data/barang.csv        data 14 produk (sinkron dengan file.txt)
assets/produk/         foto produk (Hermanda)
test/UjiE2E.java       uji end-to-end headless
file.txt               daftar barang untuk pengumpulan
```

## Foto produk

Foto dibaca dari `assets/produk/<slug>.png` sesuai slug di `PRODUK.md`:
`inception.png`, `reflection.png`, `sorrento.png`, `empire.png`,
`glitch.png`, `slow-living.png`, `california-signature.png`,
`bonfire-vanilla.png`, `alkohol-500ml.png`, `alkohol-1l.png`,
`botol-spray-30ml.png`, `botol-spray-50ml.png`, `botol-spray-100ml.png`,
`pipet-gelas-ukur.png`. Selama foto belum ada, katalog menampilkan
placeholder inisial produk; foto asli tinggal diletakkan di folder itu
tanpa mengubah kode.

Dokumen arah produk: `PRD.md`, daftar produk: `PRODUK.md`, pembagian
kerja: `JOBDESK.md`.
