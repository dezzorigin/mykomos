# PRD — Mykomos

Sistem perbelanjaan online parfum berbasis Java GUI (Swing), proyek UAS
Praktikum PBO Kelas A. Presentasi online. Tenggat kumpul Classroom
**10 Desember 2026 pukul 10.00 WIB**.

## Tim

| Nama | NIM | GitHub | Peran |
|------|-----|--------|-------|
| Nabil Aulia Dika | 250810701100090 | dezzorigin | PM, tampilan + app shell, dokumentasi, tes, ZIP, submit |
| Mellani Sofie | 250810701100069 | livingdesease | Data + model |
| Hermanda Saputra | 250810701100099 | manda-022 | Foto produk, logo, desain |
| Zahra Febi Maharani | 250810701100006 | febiwys | Slide presentasi |

## Produk

Toko parfum **Mykomos**: 8 varian parfum + 6 printilan parfum, total
14 produk. Daftar lengkap, harga, dan stok ada di `PRODUK.md`. Foto tiap
produk dibuat Hermanda dan disimpan di `assets/produk/` dengan nama file
sesuai slug produk di PRODUK.md.

## Pengguna dan alur

Dua akun: **Pelanggan** dan **Admin**, login dulu sebelum masuk.

Pelanggan:
1. Login.
2. Lihat katalog 14 produk (foto, nama, notes, harga, stok).
3. Masukkan barang ke keranjang, ubah jumlah, hapus dari keranjang.
4. Checkout, pilih metode pembayaran: QRIS, Bank, atau COD.
5. Setelah admin menerima transaksi, invoice tampil dan masuk riwayat belanja.

Admin:
1. Login.
2. Tambah, edit, hapus barang.
3. Lihat transaksi masuk dan terima transaksi pelanggan.

## Kebutuhan teknis (dari soal)

- Java GUI, class diagram PDF adalah syarat minimum, boleh menambah.
- Konsep OOP wajib kelihatan: abstraction/interface, inheritance,
  polymorphism, encapsulation.
- Collection dipakai (ArrayList/List).
- Exception handling dipakai (login gagal, stok tidak cukup, data tidak
  ditemukan).
- Javadoc + kerapian source code dinilai.
- Semua source code di GitHub, tiap anggota berkontribusi atas nama sendiri.
- Yang dikumpul: ZIP source code + file.txt daftar barang + link GitHub.

## Arsitektur

Basis kode dari proyek dezkop! yang sudah terverifikasi jalan, di-rebrand
jadi Mykomos. Pembagian modul mengikuti jobdesk di `JOBDESK.md`:

- `model` (Mellani): Barang, ListBarang, Keranjang, Transaksi, Invoice,
  Pembayaran (QRIS/Bank/COD), Akun (Admin/Customer), DataStore, exception.
- `ui` + `Main` (Nabil): LoginFrame, CustomerFrame, AdminFrame,
  KartuBarang, CheckoutDialog, InvoiceDialog, Tema.
- `assets/produk` (Hermanda): foto 14 produk + logo.
- `slide` (Febi): slide presentasi, dibuat terakhir setelah aplikasi dan
  foto produk jelas.

Data produk dibaca dari file data (barang.csv) yang isinya sama dengan
file.txt pengumpulan, supaya katalog aplikasi dan file.txt selalu sinkron.

## Jadwal

- 8 Des: Mellani data + model selesai. Hermanda mulai generate foto produk.
- 9 Des pagi: foto produk + logo selesai, integrasi tampilan + data.
- 9 Des siang: tes end-to-end, perbaiki bug.
- 9 Des malam: ZIP dibekukan, slide Febi final dari screenshot aplikasi asli.
- 10 Des sebelum 10.00: submit Classroom. Presentasi online sesuai jadwal aslab.

## Penilaian

Tepat waktu 10, presentasi 50, source code 30 (OOP 10, abstraction/interface
10, collection 5, exception 5), Javadoc + kerapian 10.
