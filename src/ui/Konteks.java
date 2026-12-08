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
     */
    public Transaksi checkout(Customer customer, Keranjang keranjang, Pembayaran pembayaran) {
        Transaksi baru = Transaksi.dariKeranjang(customer, keranjang, pembayaran);
        pembayaran.proses(baru.getTotal());
        transaksi.add(baru);
        keranjang.kosongkan();
        return baru;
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
