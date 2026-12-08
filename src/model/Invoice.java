package model;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan invoice/bukti transaksi Mykomos.
 * <p>
 * Invoice dibuat dari transaksi yang sudah diterima admin.
 * </p>
 */
public class Invoice {

    /** ID invoice. */
    private final String id;

    /** ID transaksi sumber. */
    private final String idTransaksi;

    /** Nama customer. */
    private final String namaCustomer;

    /** Username customer. */
    private final String usernameCustomer;

    /** Daftar item yang dibeli. */
    private final List<KeranjangItem> items;

    /** Total pembayaran. */
    private final int total;

    /** Metode pembayaran. */
    private final Pembayaran pembayaran;

    /** Waktu transaksi/invoice. */
    private final String waktu;

    /**
     * Membuat invoice dari transaksi yang sudah diterima.
     *
     * @param transaksi transaksi sumber
     * @throws IllegalArgumentException jika transaksi null
     * @throws IllegalStateException    jika transaksi belum diterima
     */
    public Invoice(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh null.");
        }
        if (!transaksi.isDiterima()) {
            throw new IllegalStateException("Invoice hanya bisa dibuat dari transaksi yang sudah diterima.");
        }

        this.id = "INV-" + transaksi.getId();
        this.idTransaksi = transaksi.getId();
        this.namaCustomer = transaksi.getCustomer().getNama();
        this.usernameCustomer = transaksi.getCustomer().getUsername();
        this.total = transaksi.getTotal();
        this.pembayaran = transaksi.getPembayaran();
        this.waktu = transaksi.getWaktu().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        this.items = new ArrayList<>();
        for (KeranjangItem item : transaksi.getItems()) {
            this.items.add(new KeranjangItem(item.getBarang(), item.getQty()));
        }
    }

    /**
     * Membuat invoice dari transaksi, dengan opsi memaksa pembuatan ID.
     *
     * @param transaksi transaksi sumber
     * @return invoice baru
     */
    public static Invoice dariTransaksi(Transaksi transaksi) {
        return new Invoice(transaksi);
    }

    /**
     * Mengembalikan ID invoice.
     *
     * @return id invoice
     */
    public String getId() {
        return id;
    }

    /**
     * Mengembalikan ID transaksi sumber.
     *
     * @return id transaksi
     */
    public String getIdTransaksi() {
        return idTransaksi;
    }

    /**
     * Mengembalikan nama customer.
     *
     * @return nama customer
     */
    public String getNamaCustomer() {
        return namaCustomer;
    }

    /**
     * Mengembalikan username customer.
     *
     * @return username customer
     */
    public String getUsernameCustomer() {
        return usernameCustomer;
    }

    /**
     * Mengembalikan daftar item invoice.
     *
     * @return daftar item (tidak dapat dimodifikasi)
     */
    public List<KeranjangItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Mengembalikan total pembayaran.
     *
     * @return total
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
     * Mengembalikan waktu transaksi/invoice.
     *
     * @return waktu
     */
    public String getWaktu() {
        return waktu;
    }

    /**
     * Menghasilkan teks ringkas invoice untuk ditampilkan.
     *
     * @return teks invoice
     */
    public String toDisplayText() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== INVOICE MYKOMOS ===\n");
        sb.append("Invoice   : ").append(id).append('\n');
        sb.append("Transaksi : ").append(idTransaksi).append('\n');
        sb.append("Customer  : ").append(namaCustomer).append(" (").append(usernameCustomer).append(")\n");
        sb.append("Waktu     : ").append(waktu).append('\n');
        sb.append("Pembayaran: ").append(pembayaran.getNama()).append('\n');
        sb.append("-----------------------\n");
        for (KeranjangItem item : items) {
            sb.append("- ").append(item.getBarang().getNama())
                    .append(" x").append(item.getQty())
                    .append(" @Rp").append(item.getBarang().getHarga())
                    .append(" = Rp").append(item.getSubtotal())
                    .append('\n');
        }
        sb.append("-----------------------\n");
        sb.append("TOTAL: Rp").append(total).append('\n');
        sb.append("Status: DITERIMA\n");
        return sb.toString();
    }

    /**
     * Mengembalikan ringkasan invoice.
     *
     * @return ringkasan
     */
    @Override
    public String toString() {
        return "Invoice{" +
                "id='" + id + '\'' +
                ", idTransaksi='" + idTransaksi + '\'' +
                ", customer='" + usernameCustomer + '\'' +
                ", total=" + total +
                ", pembayaran=" + pembayaran.getNama() +
                '}';
    }
}
