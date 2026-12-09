package model;

/**
 * Metode pembayaran Cash On Delivery (COD).
 */
public class COD extends Pembayaran {

    /** Alamat atau catatan pengantaran. */
    private final String catatan;

    /**
     * Membuat metode pembayaran COD default.
     */
    public COD() {
        this("Bayar tunai saat barang diterima.");
    }

    /**
     * Membuat metode pembayaran COD dengan catatan.
     *
     * @param catatan catatan pengantaran/pembayaran
     */
    public COD(String catatan) {
        this.catatan = (catatan == null || catatan.trim().isEmpty())
                ? "Bayar tunai saat barang diterima."
                : catatan.trim();
    }

    
    /**
     * Mengembalikan nama metode pembayaran.
     *
     * @return nama metode
     */
    @Override
    public String getNama() {
        return "COD";
    }

    /**
     * Mengembalikan catatan COD.
     *
     * @return catatan
     */
    public String getCatatan() {
        return catatan;
    }

    /**
     * Mengembalikan instruksi pembayaran COD.
     *
     * @param total total tagihan
     * @return instruksi pembayaran
     */
    @Override
    public String getInstruksi(int total) {
        return "Siapkan uang tunai sebesar Rp" + total + " saat barang diterima. " + catatan;
    }

    /**
     * Memproses pembayaran COD.
     *
     * @param total total tagihan
     * @return {@code true} jika valid untuk diproses
     * @throws IllegalArgumentException jika total tidak valid
     */
    @Override
    public boolean proses(int total) {
        super.proses(total);
        return true;
    }
}
