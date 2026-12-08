package model.exception;

/**
 * Exception yang dilempar ketika data yang dicari tidak ditemukan.
 * <p>
 * Contoh kasus: barang dengan id/nama tertentu tidak ada di katalog,
 * atau data transaksi tidak ditemukan.
 * </p>
 */
public class DataTidakDitemukanException extends Exception {

    /** Serial version UID untuk serialisasi. */
    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception dengan pesan default.
     */
    public DataTidakDitemukanException() {
        super("Data tidak ditemukan.");
    }

    /**
     * Membuat exception dengan pesan spesifik.
     *
     * @param message detail data yang tidak ditemukan
     */
    public DataTidakDitemukanException(String message) {
        super(message);
    }

    /**
     * Membuat exception dengan pesan dan penyebab.
     *
     * @param message detail data yang tidak ditemukan
     * @param cause   penyebab asli exception
     */
    public DataTidakDitemukanException(String message, Throwable cause) {
        super(message, cause);
    }
}
