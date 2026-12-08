package model.exception;

/**
 * Exception yang dilempar ketika proses login gagal.
 * <p>
 * Contoh kasus: username tidak terdaftar atau password salah.
 * </p>
 */
public class LoginGagalException extends Exception {

    /** Serial version UID untuk serialisasi. */
    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception dengan pesan default.
     */
    public LoginGagalException() {
        super("Login gagal. Username atau password salah.");
    }

    /**
     * Membuat exception dengan pesan spesifik.
     *
     * @param message detail penyebab login gagal
     */
    public LoginGagalException(String message) {
        super(message);
    }

    /**
     * Membuat exception dengan pesan dan penyebab.
     *
     * @param message detail penyebab login gagal
     * @param cause   penyebab asli exception
     */
    public LoginGagalException(String message, Throwable cause) {
        super(message, cause);
    }
}
