package model.exception;

/**
 * Exception yang dilempar ketika jumlah yang diminta melebihi stok yang tersedia.
 * <p>
 * Contoh kasus: menambah barang ke keranjang, mengubah jumlah item,
 * atau melakukan checkout saat stok tidak mencukupi.
 * </p>
 */
public class StokTidakCukupException extends Exception {

    /** Serial version UID untuk serialisasi. */
    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception dengan pesan default.
     */
    public StokTidakCukupException() {
        super("Stok tidak mencukupi.");
    }

    /**
     * Membuat exception dengan pesan spesifik.
     *
     * @param message detail kondisi stok yang tidak mencukupi
     */
    public StokTidakCukupException(String message) {
        super(message);
    }

    /**
     * Membuat exception dengan pesan dan penyebab.
     *
     * @param message detail kondisi stok yang tidak mencukupi
     * @param cause   penyebab asli exception
     */
    public StokTidakCukupException(String message, Throwable cause) {
        super(message, cause);
    }
}
