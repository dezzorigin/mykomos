package model;

/**
 * Merepresentasikan satu item di dalam keranjang belanja.
 * <p>
 * Menghubungkan sebuah {@link Barang} dengan jumlah (qty) yang dipesan.
 * </p>
 */
public class KeranjangItem {

    /** Barang yang dipesan. */
    private final Barang barang;

    /** Jumlah barang yang dipesan. */
    private int qty;

    /**
     * Membuat item keranjang baru.
     *
     * @param barang barang yang dipesan
     * @param qty    jumlah barang
     * @throws IllegalArgumentException jika barang null atau qty tidak valid
     */
    public KeranjangItem(Barang barang, int qty) {
        if (barang == null) {
            throw new IllegalArgumentException("Barang pada item keranjang tidak boleh null.");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        }
        this.barang = barang;
        this.qty = qty;
    }

    /**
     * Mengembalikan barang pada item ini.
     *
     * @return barang
     */
    public Barang getBarang() {
        return barang;
    }

    /**
     * Mengembalikan jumlah barang.
     *
     * @return qty
     */
    public int getQty() {
        return qty;
    }

    /**
     * Mengatur jumlah barang.
     *
     * @param qty jumlah baru
     * @throws IllegalArgumentException jika qty tidak valid
     */
    public void setQty(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        }
        this.qty = qty;
    }

    /**
     * Menghitung subtotal untuk item ini.
     *
     * @return harga barang dikali jumlah
     */
    public int getSubtotal() {
        return barang.getHarga() * qty;
    }

    /**
     * Mengembalikan representasi string item keranjang.
     *
     * @return ringkasan item
     */
    @Override
    public String toString() {
        return "KeranjangItem{" +
                "barang=" + (barang != null ? barang.getNama() : "null") +
                ", qty=" + qty +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}
