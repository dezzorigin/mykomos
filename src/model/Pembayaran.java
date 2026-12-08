package model;

/**
 * Kontrak dasar untuk metode pembayaran di Mykomos.
 * <p>
 * Kelas ini menerapkan abstraction: detail tiap metode pembayaran
 * diimplementasikan oleh subclass ({@link QRIS}, {@link Bank}, {@link COD}).
 * </p>
 */
public abstract class Pembayaran {

    /** Konstruktor dasar untuk subclass metode pembayaran. */
    protected Pembayaran() {
    }

    /**
     * Mengembalikan nama metode pembayaran.
     *
     * @return nama metode pembayaran
     */
    public abstract String getNama();

    /**
     * Mengembalikan instruksi pembayaran untuk total tertentu.
     *
     * @param total total tagihan yang harus dibayar
     * @return instruksi pembayaran
     */
    public abstract String getInstruksi(int total);

    /**
     * Memproses/menandai pembayaran untuk total tertentu.
     * <p>
     * Implementasi dasar memvalidasi total. Subclass dapat menambahkan perilaku spesifik.
     * </p>
     *
     * @param total total tagihan
     * @return {@code true} jika pembayaran diproses/valid
     * @throws IllegalArgumentException jika total tidak valid
     */
    public boolean proses(int total) {
        if (total <= 0) {
            throw new IllegalArgumentException("Total pembayaran harus lebih dari 0.");
        }
        return true;
    }

    /**
     * Mengembalikan ringkasan metode pembayaran.
     *
     * @param total total tagihan
     * @return ringkasan pembayaran
     */
    public String ringkasan(int total) {
        return getNama() + " - Total: Rp" + total;
    }

    /**
     * Mengembalikan nama metode pembayaran sebagai representasi string.
     *
     * @return nama metode
     */
    @Override
    public String toString() {
        return getNama();
    }
}
