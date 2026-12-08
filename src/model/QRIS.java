package model;

/**
 * Metode pembayaran menggunakan QRIS.
 */
public class QRIS extends Pembayaran {

    /** Nama merchant/penerima QRIS. */
    private final String merchantName;

    /**
     * Membuat metode pembayaran QRIS dengan merchant default.
     */
    public QRIS() {
        this("MYKOMOS");
    }

    /**
     * Membuat metode pembayaran QRIS.
     *
     * @param merchantName nama merchant/penerima
     */
    public QRIS(String merchantName) {
        this.merchantName = (merchantName == null || merchantName.trim().isEmpty()) ? "MYKOMOS" : merchantName.trim();
    }

    /**
     * Mengembalikan nama metode pembayaran.
     *
     * @return nama metode
     */
    @Override
    public String getNama() {
        return "QRIS";
    }

    /**
     * Mengembalikan nama merchant QRIS.
     *
     * @return nama merchant
     */
    public String getMerchantName() {
        return merchantName;
    }

    /**
     * Mengembalikan instruksi pembayaran QRIS.
     *
     * @param total total tagihan
     * @return instruksi pembayaran
     */
    @Override
    public String getInstruksi(int total) {
        return "Scan kode QRIS atas nama " + merchantName + " dan bayar sebesar Rp" + total + ".";
    }

    /**
     * Memproses pembayaran QRIS.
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
