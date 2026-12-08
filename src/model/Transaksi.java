package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.exception.StokTidakCukupException;

/**
 * Merepresentasikan transaksi belanja pelanggan.
 * <p>
 * Transaksi dibuat saat checkout, berisi item belanja, total, metode pembayaran,
 * status, dan waktu transaksi.
 * </p>
 */
public class Transaksi {

    /** Status transaksi saat baru dibuat. */
    public static final String STATUS_PENDING = "PENDING";

    /** Status transaksi setelah diterima admin. */
    public static final String STATUS_DITERIMA = "DITERIMA";

    /** ID transaksi. */
    private final String id;

    /** Customer yang melakukan transaksi. */
    private final Customer customer;

    /** Daftar item yang dibeli. */
    private final List<KeranjangItem> items;

    /** Total harga transaksi. */
    private final int total;

    /** Metode pembayaran yang dipilih. */
    private final Pembayaran pembayaran;

    /** Status transaksi. */
    private String status;

    /** Waktu transaksi dibuat. */
    private final LocalDateTime waktu;

    /**
     * Membuat transaksi baru.
     *
     * @param id         id transaksi
     * @param customer   customer pemilik transaksi
     * @param items      daftar item
     * @param pembayaran metode pembayaran
     * @throws IllegalArgumentException jika data transaksi tidak valid
     */
    public Transaksi(String id, Customer customer, List<KeranjangItem> items, Pembayaran pembayaran) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID transaksi tidak boleh kosong.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer tidak boleh null.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Item transaksi tidak boleh kosong.");
        }
        if (pembayaran == null) {
            throw new IllegalArgumentException("Metode pembayaran tidak boleh null.");
        }

        this.id = id.trim();
        this.customer = customer;
        this.pembayaran = pembayaran;
        this.items = new ArrayList<>();
        int totalHitung = 0;
        for (KeranjangItem item : items) {
            if (item == null || item.getBarang() == null) {
                throw new IllegalArgumentException("Item transaksi tidak valid.");
            }
            // salin item agar transaksi tidak berubah jika keranjang diubah setelah checkout
            this.items.add(new KeranjangItem(item.getBarang(), item.getQty()));
            totalHitung += item.getSubtotal();
        }
        this.total = totalHitung;
        this.status = STATUS_PENDING;
        this.waktu = LocalDateTime.now();
    }

    /**
     * Membuat transaksi dari keranjang checkout.
     *
     * @param customer   customer
     * @param keranjang  keranjang belanja
     * @param pembayaran metode pembayaran
     * @return transaksi baru
     * @throws IllegalArgumentException jika keranjang kosong/tidak valid
     */
    public static Transaksi dariKeranjang(Customer customer, Keranjang keranjang, Pembayaran pembayaran) {
        if (keranjang == null || keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang tidak boleh kosong saat checkout.");
        }
        String id = buatIdTransaksi();
        return new Transaksi(id, customer, keranjang.getItems(), pembayaran);
    }

    /**
     * Membuat ID transaksi sederhana berbasis waktu.
     *
     * @return id transaksi
     */
    public static String buatIdTransaksi() {
        return "TRX-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    /**
     * Mengembalikan ID transaksi.
     *
     * @return id transaksi
     */
    public String getId() {
        return id;
    }

    /**
     * Mengembalikan customer pemilik transaksi.
     *
     * @return customer
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Mengembalikan daftar item transaksi.
     *
     * @return daftar item (tidak dapat dimodifikasi)
     */
    public List<KeranjangItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Mengembalikan total harga transaksi.
     *
     * @return total harga
     */
    public int getTotal() {
        return total;
    }

    /**
     * Mengembalikan metode pembayaran.
     *
     * @return pembayaran
     */
    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    /**
     * Mengembalikan status transaksi.
     *
     * @return status transaksi
     */
    public String getStatus() {
        return status;
    }

    /**
     * Mengembalikan waktu transaksi dibuat.
     *
     * @return waktu transaksi
     */
    public LocalDateTime getWaktu() {
        return waktu;
    }

    /**
     * Mengecek apakah transaksi masih pending.
     *
     * @return {@code true} jika pending
     */
    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    /**
     * Mengecek apakah transaksi sudah diterima.
     *
     * @return {@code true} jika diterima
     */
    public boolean isDiterima() {
        return STATUS_DITERIMA.equals(status);
    }

    /**
     * Menerima transaksi (aksi admin).
     * <p>
     * Saat diterima, stok barang dikurangi sesuai qty dan status menjadi DITERIMA.
     * </p>
     *
     * @throws IllegalStateException    jika transaksi sudah diterima
     * @throws StokTidakCukupException  jika stok barang tidak mencukupi saat konfirmasi
     */
    public void terima() throws StokTidakCukupException {
        if (isDiterima()) {
            throw new IllegalStateException("Transaksi sudah diterima.");
        }

        // validasi stok dulu agar tidak mengurangi sebagian stok saat gagal
        for (KeranjangItem item : items) {
            Barang barang = item.getBarang();
            if (!barang.isStokCukup(item.getQty())) {
                throw new StokTidakCukupException(
                        "Stok tidak mencukupi untuk '" + barang.getNama() + "'. Diminta: " + item.getQty()
                                + ", tersedia: " + barang.getStok() + ".");
            }
        }

        for (KeranjangItem item : items) {
            item.getBarang().kurangiStok(item.getQty());
        }

        this.status = STATUS_DITERIMA;
    }

    /**
     * Mengembalikan ringkasan transaksi.
     *
     * @return ringkasan transaksi
     */
    @Override
    public String toString() {
        return "Transaksi{" +
                "id='" + id + '\'' +
                ", customer=" + customer.getUsername() +
                ", total=" + total +
                ", pembayaran=" + pembayaran.getNama() +
                ", status='" + status + '\'' +
                '}';
    }
}
