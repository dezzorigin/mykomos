# Panduan Demo Mykomos

Dokumen ini pegangan presentasi/demonstrasi UAS Praktikum PBO Kelas A
(aslab: Muhammad Hafidz). Isinya: akun demo, perintah compile dan jalan,
urutan demo langkah demi langkah, peta konsep OOP ke file persisnya, dan
antisipasi pertanyaan kritis beserta jawaban singkatnya.

## Akun demo

| Peran | Username | Password | Nama tampil |
|-------|----------|----------|-------------|
| Pelanggan | `customer` | `customer123` | Pelanggan Mykomos |
| Pelanggan (kedua) | `mellani` | `mellani123` | Mellani Sofie |
| Admin | `admin` | `admin123` | Administrator Mykomos |

Akun-akun ini akun demo yang sengaja ditampilkan di layar login dan README
supaya penguji bisa langsung masuk. Ini bukan akun produksi.

## Compile dan jalan

Butuh JDK 17 atau lebih baru. **Jalankan dari folder akar proyek** (folder
yang berisi `data/` dan `assets/`), karena path data dan foto relatif
terhadap folder itu. Kalau salah folder, aplikasi menampilkan pesan error
yang jelas, bukan crash diam-diam.

Linux/macOS (bash):

```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```

Windows (Command Prompt):

```bat
javac -d out src\Main.java src\model\*.java src\model\exception\*.java src\ui\*.java
java -cp out Main
```

Uji end-to-end headless (37 kasus, tanpa membuka GUI):

```bash
javac -d out $(find src test -name "*.java")
java -cp out test.UjiE2E
```

Hasil yang diharapkan: `Hasil: 37 lulus, 0 gagal dari 37 kasus.`

## Urutan demo (sekitar 5–7 menit)

1. **Login pelanggan.** Jalankan aplikasi, tunjukkan layar login berlogo.
   Coba sekali password salah (muncul pesan "Login gagal..."), lalu masuk
   sebagai `customer` / `customer123`. Sebutkan exception
   `LoginGagalException` yang ditangani di `LoginFrame`.
2. **Katalog.** Tunjukkan 14 produk (8 parfum + 6 printilan) dengan foto,
   notes, harga terformat rupiah, dan stok. Sebutkan data dibaca dari
   `data/barang.csv` oleh `DataStore`, isinya sinkron dengan `file.txt`.
3. **Keranjang.** Tambah Reflection x2 dan Botol Spray 30ml x1 dari kartu
   produk. Tunjukkan tabel keranjang dan total. Ubah qty dengan tombol
   `+ Qty` / `- Qty`, hapus satu item, lalu tambahkan lagi. Coba tambah
   melebihi stok (spinner dibatasi stok; model juga menolak dengan
   `StokTidakCukupException`).
4. **Checkout QRIS.** Klik Checkout, tunjukkan ringkasan dan instruksi QRIS.
   Ganti radio ke Transfer Bank dan COD untuk menunjukkan instruksi berubah
   mengikuti objek pembayaran (polymorphism `Pembayaran.getInstruksi`).
   Pilih QRIS, klik "Buat pesanan". Muncul nomor pesanan status PENDING.
   Jelaskan: stok **belum** berkurang dan qty pesanan pending dihitung
   sebagai reservasi supaya tidak oversell.
5. **Riwayat pelanggan.** Klik "Riwayat belanja": transaksi tampil sebagai
   tabel. Klik ganda baris pesanan tadi — rincian pesanan terbuka dengan
   status PENDING (invoice resmi belum terbit).
6. **Logout, login admin** (`admin` / `admin123`). Tab "Transaksi masuk"
   menampilkan pesanan tadi; klik ganda barisnya untuk melihat rincian
   yang sama dari sisi penjual. Klik "Terima transaksi terpilih": invoice
   terbit dan tampil, stok berkurang, dan katalog tersimpan kembali ke
   `data/barang.csv`. Coba terima transaksi yang sama sekali lagi —
   ditolak ("Transaksi ini sudah diterima").
7. **Kelola barang.** Tab "Barang": tambah produk baru (tunjukkan validasi:
   ID harus slug, harga dan stok harus angka valid, ID duplikat ditolak),
   edit harga produk lain, hapus produk uji. Sebutkan barang yang masih
   ada di pesanan PENDING tidak bisa dihapus/diganti harganya.
8. **Kembali sebagai pelanggan.** Logout, login `customer` lagi, buka
   riwayat: status DITERIMA; klik ganda barisnya, invoice resmi yang sama
   dengan sisi admin tampil. Tutup dengan menunjukkan
   struktur repo GitHub dan pembagian kontribusi tiap anggota.

Cadangan bila demo live bermasalah: `screenshot-login.png`,
`screenshot-katalog.png`, `screenshot-checkout.png`, `screenshot-riwayat.png`,
`screenshot-invoice.png`, `screenshot-admin.png`, dan
`screenshot-invoice-admin.png` di akar repo adalah tangkapan aplikasi asli.

## Peta konsep OOP ke kode

| Konsep | Bukti di kode |
|--------|---------------|
| Abstraction (abstract class) | `model/Akun.java` (`getRole()` abstrak), `model/Pembayaran.java` (`getNama()`, `getInstruksi(int)` abstrak) |
| Abstraction (interface) | `ui/AksiKeranjang.java` — kontrak aksi tambah ke keranjang; `KartuBarang` bergantung pada interface, `CustomerFrame` implementasinya |
| Inheritance | `Admin`/`Customer` extends `Akun`; `QRIS`/`Bank`/`COD` extends `Pembayaran` |
| Polymorphism | `CheckoutDialog` memanggil `pembayaran.getInstruksi(total)` dan `Konteks.checkout` memanggil `pembayaran.proses(total)` tanpa tahu metode konkretnya; `DataStore.login` mengembalikan `Akun`, `LoginFrame` membuka jendela mengikuti peran |
| Encapsulation | Field model `private` + getter/setter tervalidasi, mis. `Barang.setHarga/setStok`, `Akun.cekPassword` (password tidak pernah diekspos), koleksi dikembalikan sebagai `Collections.unmodifiableList` di `ListBarang`, `Keranjang`, `Transaksi`, `Invoice` |
| Collections | `ArrayList`/`List` di `ListBarang`, `Keranjang`, `Transaksi`, `DataStore`, `Konteks` |
| Exception handling | Exception buatan sendiri di `model/exception/`: `LoginGagalException`, `StokTidakCukupException`, `DataTidakDitemukanException` (checked exception, extends `Exception`); ditangkap dan ditampilkan di UI, bukan ditelan |
| File I/O | `DataStore.loadBarang` membaca CSV (parser mendukung field berkutip), `DataStore.simpanBarang` menulis kembali katalog setelah admin mengubah barang/menerima transaksi |
| Composition | `Transaksi` berisi `Customer`, `List<KeranjangItem>`, `Pembayaran`; `KeranjangItem` menghubungkan `Barang` + qty; `Invoice` dibuat dari `Transaksi` |
| Defensive copy | Konstruktor `Transaksi` dan `Invoice` menyalin item agar tidak berubah bila keranjang diubah setelah checkout |

## Antisipasi pertanyaan kritis aslab

**"Kenapa stok tidak langsung berkurang saat checkout?"**
Karena alur bisnisnya pesanan harus diterima admin dulu (`Transaksi.terima()`
di model). Supaya tidak oversell selama menunggu, `Konteks.checkout`
menghitung qty pesanan PENDING lain sebagai reservasi dan menolak checkout
yang melebihi stok bebas. Ini diuji di `test/UjiE2E.java`.

**"Kalau admin menerima transaksi yang stoknya sudah tidak cukup?"**
`Transaksi.terima()` memvalidasi semua item dulu sebelum mengurangi stok
apa pun, jadi tidak ada pengurangan sebagian. Kalau gagal,
`StokTidakCukupException` ditampilkan ke admin dan status tetap PENDING.

**"Invoice bisa dibuat dari transaksi pending?"**
Tidak. Konstruktor `Invoice` melempar `IllegalStateException` bila transaksi
belum DITERIMA. Invoice hanya diterbitkan `Konteks.terimaTransaksi` setelah
`terima()` berhasil.

**"Nomor transaksi/invoice bisa bentrok?"**
ID transaksi dari `Transaksi.buatIdTransaksi()` berbasis timestamp milidetik,
ditambah nomor urut di `Konteks.checkout`, jadi unik walau dua checkout di
milidetik yang sama. ID invoice diturunkan dari ID transaksi (`INV-` + ID).

**"Harga di invoice bisa berubah kalau admin edit harga?"**
Total transaksi dibekukan saat checkout (field `final` di `Transaksi`), dan
panel admin menolak mengubah harga atau menghapus barang yang masih ada di
pesanan PENDING (`Konteks.adaTransaksiPendingUntuk`), jadi baris invoice
tetap konsisten dengan totalnya.

**"Data hilang kalau aplikasi ditutup?"**
Katalog tidak: perubahan barang dan stok disimpan kembali ke
`data/barang.csv` oleh panel admin lewat `DataStore.simpanBarang`.
Transaksi dan invoice masih di memori selama aplikasi berjalan — itu
batasan yang kami sadari dan sengaja untuk lingkup proyek ini; soal tidak
mewajibkan database. Pengembangan berikutnya: simpan transaksi ke file
atau database.

**"Password-nya plaintext, akun demo ditampilkan pula?"**
Iya, dan itu disengaja untuk akun demo presentasi supaya penguji bisa
masuk tanpa bertanya. Password tidak pernah ditampilkan dari objek `Akun`
(hanya `cekPassword`). Untuk produksi, password harus di-hash (mis.
BCrypt) dan akun demo dihapus — kami tahu bedanya.

**"Kenapa status transaksi String, bukan enum?"**
Di model status berupa konstanta `STATUS_PENDING`/`STATUS_DITERIMA` di
`Transaksi`, jadi tidak ada string bebas yang berkeliaran. Enum akan lebih
ketat secara tipe dan itu perbaikan yang masuk akal berikutnya; kami
mempertahankan konstanta agar sesuai class diagram minimum dari soal.

**"Di mana interface-nya? Abstract class saja tidak cukup?"**
Ada dua-duanya. Abstract class untuk hierarki yang berbagi state/perilaku
(`Akun`, `Pembayaran`), interface `ui/AksiKeranjang` untuk kontrak aksi
tanpa state antara kartu produk dan jendela pelanggan.

**"Input jahat bagaimana? Qty negatif, harga huruf, keranjang kosong?"**
Semua ditolak berlapis: UI memvalidasi formulir admin (slug, rentang harga
dan stok, angka), model memvalidasi di konstruktor dan setter `Barang`,
`Keranjang` menolak qty ≤ 0 dan melebihi stok, checkout keranjang kosong
ditolak, pembayaran total ≤ 0 ditolak. Kasus-kasusnya ada di uji e2e
37 kasus.

**"Siapa mengerjakan apa? Buktinya?"**
Mellani data + model (`src/model`, `data/barang.csv`, `file.txt`), Hermanda
foto 14 produk + logo (`assets/`), Nabil tampilan + shell + tes + dokumen
(`src/ui`, `src/Main.java`, `test/`), Febi slide presentasi. Semua masuk
GitHub atas nama masing-masing; riwayat commit dan tiket #1–#4 adalah
buktinya.

**"Kenapa harus jalan dari folder akar proyek?"**
Path data (`data/barang.csv`) dan foto (`assets/produk/...`) relatif.
Kalau dijalankan dari folder lain, `Main` menampilkan pesan error yang
menjelaskan cara menjalankannya dengan benar.

## Checklist submit

- [ ] ZIP source code (`Mykomos-UAS-PBO.zip`) — isi folder `Mykomos/`
      berisi source, data, assets, dokumen, dan `file.txt`.
- [ ] `file.txt` daftar 14 barang (juga ada di dalam ZIP dan akar repo).
- [ ] Link GitHub: https://github.com/dezzorigin/mykomos
- [ ] Slide presentasi (Febi) memakai screenshot aplikasi asli.
