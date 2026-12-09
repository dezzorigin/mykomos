# Mykomos

# Mykomos

Aplikasi desktop katalog dan transaksi untuk brand parfum racik, dibangun dengan Java GUI (Swing).
Proyek UAS Praktikum Pemrograman Berorientasi Objek (PBO), Kelas A, Universitas Syiah Kuala.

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

Konsep OOP yang dipakai: abstraction (`Akun`, `Pembayaran` abstract class,
dan interface `ui/AksiKeranjang`), inheritance (`Admin`/`Customer`,
`QRIS`/`Bank`/`COD`), polymorphism (instruksi pembayaran per metode),
encapsulation, collection (`ArrayList`/`List`), dan exception handling
(`LoginGagalException`, `StokTidakCukupException`,
`DataTidakDitemukanException`). Peta lengkap konsep ke file dan panduan
demonstrasi ada di `DEMO.md`.

## Cara menjalankan

Butuh JDK 17 atau lebih baru. Jalankan dari folder akar proyek (yang berisi
folder `data/` dan `assets/`):

```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```

Windows (Command Prompt):

```bat
javac -d out src\Main.java src\model\*.java src\model\exception\*.java src\ui\*.java
java -cp out Main
```

Perubahan katalog dan stok oleh admin disimpan kembali ke
`data/barang.csv`; transaksi dan invoice tersimpan di memori selama
aplikasi berjalan.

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
transaksi, invoice, stok, kasus gagal, dan edge case hasil audit (qty
tidak valid, checkout kosong, reservasi stok pesanan pending, data barang
tidak valid, id duplikat, simpan/muat ulang katalog) — 37 kasus.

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
    AksiKeranjang.java interface kontrak aksi tambah ke keranjang
    CheckoutDialog.java pilihan pembayaran QRIS/Bank/COD
    InvoiceDialog.java tampilan invoice
    AdminFrame.java    kelola barang + terima transaksi
data/barang.csv        data 14 produk (sinkron dengan file.txt)
assets/produk/         foto produk (Hermanda)
test/UjiE2E.java       uji end-to-end headless
file.txt               daftar barang untuk pengumpulan
```

## Foto produk

Foto dibaca dari `assets/produk/<slug>.jpeg` sesuai slug di `PRODUK.md`:
`inception.jpeg`, `reflection.jpeg`, `sorrento.jpeg`, `empire.jpeg`,
`glitch.jpeg`, `slow-living.jpeg`, `california-signature.jpeg`,
`bonfire-vanilla.jpeg`, `alkohol-500ml.jpeg`, `alkohol-1l.jpeg`,
`botol-spray-30ml.jpeg`, `botol-spray-50ml.jpeg`, `botol-spray-100ml.jpeg`,
`pipet-gelas-ukur.jpeg`. Pemuat foto menerima ekstensi `.jpeg`, `.jpg`,
dan `.png`; bila foto tidak ada, katalog menampilkan placeholder inisial
produk. Logo merek ada di `assets/logo-mykomos.png` dan tampil di layar
login, header katalog/admin, dan ikon jendela.

Dokumen arah produk: `PRD.md`, daftar produk: `PRODUK.md`, pembagian
kerja: `JOBDESK.md`, panduan demo dan antisipasi pertanyaan penguji:
`DEMO.md`.
