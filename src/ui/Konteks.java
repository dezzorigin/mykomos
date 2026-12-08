package ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.Akun;
import model.Customer;
import model.DataStore;
import model.Invoice;
import model.Keranjang;
import model.KeranjangItem;
import model.ListBarang;
import model.Pembayaran;
import model.Transaksi;
import model.exception.DataTidakDitemukanException;
import model.exception.LoginGagalException;
import model.exception.StokTidakCukupException;

/**
 * Konteks aplikasi: keadaan bersama yang dipakai semua jendela Mykomos.
 *
 * <p>Kelas ini adalah lapisan penghubung (glue) antara tampilan dan model:
 * katalog barang, daftar transaksi masuk, riwayat invoice, dan akun yang
 * sedang login disimpan di sini agar jendela pelanggan dan admin melihat data
 * yang sama selama aplikasi berjalan. Kelas ini bebas Swing supaya alur
 * bisnisnya dapat diuji headless.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class Konteks {

    /** Akses data (akun bawaan dan file katalog). */
    private final DataStore dataStore;

    /** Katalog barang yang sedang aktif. */
    private final ListBarang katalog;

    /** Semua transaksi yang pernah dibuat selama aplikasi berjalan. */
    private final List<Transaksi> transaksi;

    /** Invoice dari transaksi yang sudah diterima admin. */
    private final List<Invoice> invoice;

    /** Akun yang sedang login, atau {@code null} bila belum login. */
    private Akun akunAktif;

    /** Nomor urut transaksi, penjamin ID unik walau checkout di milidetik sama. */
    private int nomorUrutTransaksi;

    /**
     * Membuat konteks dan memuat katalog dari file data barang.
     *
     * @throws IOException                  jika file katalog tidak dapat dibaca
     * @throws DataTidakDitemukanException  jika katalog kosong atau tidak valid
     */
    public Konteks() throws IOException, DataTidakDitemukanException {
        this.dataStore = new DataStore();
        this.katalog = dataStore.loadBarang();
        this.transaksi = new ArrayList<>();
        this.invoice = new ArrayList<>();
    }

    /**
     * Login dengan username dan password.
     *
     * @param username username akun
     * @param password password akun
     * @return akun yang berhasil login
     * @throws LoginGagalException jika username atau password salah
     */
    public Akun login(String username, String password) throws LoginGagalException {
        this.akunAktif = dataStore.login(username, password);
        return akunAktif;
    }

    /** Keluar dari akun aktif. */
    public void logout() {
        this.akunAktif = null;
    }

    /**
     * Mengembalikan akun yang sedang login.
     *
     * @return akun aktif, atau {@code null}
     */
    public Akun getAkunAktif() {
        return akunAktif;
    }

    /**
     * Mengembalikan katalog barang.
     *
     * @return katalog barang
     */
    public ListBarang getKatalog() {
        return katalog;
    }

    /**
     * Checkout keranjang pelanggan menjadi transaksi berstatus PENDING.
     *
     * <p>Stok belum dikurangi pada tahap ini; pengurangan stok terjadi saat
     * admin menerima transaksi, sesuai aturan pada model
     * {@link Transaksi#terima()}.</p>
     *
     * @param customer   pelanggan yang berbelanja
     * @param keranjang  keranjang belanja
     * @param pembayaran metode pembayaran pilihan pelanggan
     * @return transaksi baru berstatus PENDING
     * @throws IllegalArgumentException jika customer/keranjang/pembayaran
     *                                  tidak valid atau keranjang kosong
     * @throws StokTidakCukupException  jika qty melebihi stok bebas, yaitu
     *                                  stok dikurangi qty yang sudah
     *                                  direservasi transaksi PENDING lain
     */
    public Transaksi checkout(Customer customer, Keranjang keranjang, Pembayaran pembayaran)
            throws StokTidakCukupException {
        if (customer == null) {
            throw new IllegalArgumentException("Customer tidak boleh null.");
        }
        if (keranjang == null || keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang tidak boleh kosong saat checkout.");
        }
        if (pembayaran == null) {
            throw new IllegalArgumentException("Metode pembayaran tidak boleh null.");
        }
        // Cegah oversell: stok belum berkurang selama PENDING, jadi qty
        // transaksi pending lain dihitung sebagai reservasi.
        for (KeranjangItem item : keranjang.getItems()) {
            int direservasi = qtyDireservasiPending(item.getBarang().getId());
            int stokBebas = item.getBarang().getStok() - direservasi;
            if (item.getQty() > stokBebas) {
                throw new StokTidakCukupException(
                        "Stok bebas tidak mencukupi untuk '" + item.getBarang().getNama()
                                + "'. Diminta: " + item.getQty() + ", stok bebas: "
                                + Math.max(0, stokBebas) + " (stok " + item.getBarang().getStok()
                                + ", direservasi pesanan pending " + direservasi + ").");
            }
        }
        String id = Transaksi.buatIdTransaksi() + "-" + (++nomorUrutTransaksi);
        Transaksi baru = new Transaksi(id, customer, keranjang.getItems(), pembayaran);
        pembayaran.proses(baru.getTotal());
        transaksi.add(baru);
        keranjang.kosongkan();
        return baru;
    }

    /**
     * Menghitung qty suatu barang yang direservasi transaksi PENDING.
     *
     * @param idBarang id barang
     * @return total qty pada transaksi yang belum diterima admin
     */
    public int qtyDireservasiPending(String idBarang) {
        int total = 0;
        for (Transaksi t : transaksi) {
            if (t.isPending()) {
                for (KeranjangItem item : t.getItems()) {
                    if (item.getBarang().getId().equalsIgnoreCase(idBarang)) {
                        total += item.getQty();
                    }
                }
            }
        }
        return total;
    }

    /**
     * Mengecek apakah barang dipakai transaksi yang masih PENDING.
     *
     * <p>Dipakai panel admin untuk menolak hapus barang dan ubah harga
     * selama ada pesanan pending, agar invoice yang terbit nanti tetap
     * konsisten dengan harga saat pelanggan checkout.</p>
     *
     * @param idBarang id barang
     * @return {@code true} jika ada transaksi PENDING berisi barang ini
     */
    public boolean adaTransaksiPendingUntuk(String idBarang) {
        return qtyDireservasiPending(idBarang) > 0;
    }

    /**
     * Menyimpan katalog aktif kembali ke file data barang.
     *
     * <p>Dipanggil panel admin setelah tambah/edit/hapus barang dan setelah
     * menerima transaksi, supaya perubahan katalog dan stok bertahan saat
     * aplikasi dibuka lagi. Transaksi dan invoice sendiri masih tersimpan
     * di memori selama aplikasi berjalan (batasan yang disengaja untuk
     * lingkup proyek ini).</p>
     *
     * @throws IOException jika file katalog tidak dapat ditulis
     */
    public void simpanKatalog() throws IOException {
        dataStore.simpanBarang(katalog, DataStore.DEFAULT_BARANG_CSV);
    }

    /**
     * Menerima transaksi (aksi admin) dan menerbitkan invoice-nya.
     *
     * @param transaksiDipilih transaksi yang diterima
     * @return invoice dari transaksi tersebut
     * @throws StokTidakCukupException jika stok tidak mencukupi saat diterima
     */
    public Invoice terimaTransaksi(Transaksi transaksiDipilih) throws StokTidakCukupException {
        transaksiDipilih.terima();
        Invoice terbit = Invoice.dariTransaksi(transaksiDipilih);
        invoice.add(terbit);
        return terbit;
    }

    /**
     * Mengembalikan semua transaksi (untuk panel admin).
     *
     * @return daftar transaksi, tidak dapat dimodifikasi dari luar
     */
    public List<Transaksi> getSemuaTransaksi() {
        return Collections.unmodifiableList(transaksi);
    }

    /**
     * Mengembalikan transaksi milik seorang pelanggan.
     *
     * @param username username pelanggan
     * @return transaksi pelanggan tersebut, urut dari yang dibuat
     */
    public List<Transaksi> getTransaksiCustomer(String username) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : transaksi) {
            if (t.getCustomer().getUsername().equals(username)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    /**
     * Mengembalikan invoice yang sudah terbit untuk sebuah transaksi.
     *
     * <p>Dipakai sisi pembeli (riwayat belanja) dan sisi penjual (tab
     * transaksi admin) agar keduanya membuka invoice yang sama untuk
     * transaksi yang sama. Transaksi yang masih PENDING belum mempunyai
     * invoice, sehingga hasilnya {@code null}.</p>
     *
     * @param transaksi transaksi yang dicari invoice-nya
     * @return invoice terbit untuk transaksi itu, atau {@code null} bila
     *         transaksi masih PENDING / tidak dikenal
     */
    public Invoice invoiceUntuk(Transaksi transaksi) {
        if (transaksi == null) {
            return null;
        }
        for (Invoice inv : invoice) {
            if (inv.getIdTransaksi().equals(transaksi.getId())) {
                return inv;
            }
        }
        return null;
    }

    /**
     * Mengembalikan riwayat invoice milik seorang pelanggan.
     *
     * @param username username pelanggan
     * @return invoice pelanggan tersebut
     */
    public List<Invoice> getInvoiceCustomer(String username) {
        List<Invoice> hasil = new ArrayList<>();
        for (Invoice inv : invoice) {
            if (inv.getUsernameCustomer().equals(username)) {
                hasil.add(inv);
            }
        }
        return hasil;
    }
}
