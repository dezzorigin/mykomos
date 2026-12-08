package model;

/**
 * Kelas dasar (abstrak) untuk akun pengguna Mykomos.
 * <p>
 * Menerapkan encapsulation dengan menyimpan kredensial sebagai field private.
 * Kelas turunan ({@link Admin} dan {@link Customer}) mendefinisikan peran masing-masing.
 * </p>
 */
public abstract class Akun {

    /** Username akun. */
    private String username;

    /** Password akun. */
    private String password;

    /** Nama pemilik akun. */
    private String nama;

    /**
     * Membuat akun baru.
     *
     * @param username username akun
     * @param password password akun
     * @param nama     nama pemilik akun
     * @throws IllegalArgumentException jika username, password, atau nama kosong
     */
    protected Akun(String username, String password, String nama) {
        this.username = validasiWajib(username, "Username tidak boleh kosong.").trim();
        this.password = validasiPassword(password);
        this.nama = validasiWajib(nama, "Nama tidak boleh kosong.").trim();
    }

    /**
     * Memvalidasi nilai string wajib.
     *
     * @param value   nilai
     * @param message pesan error
     * @return nilai asli jika valid
     */
    private static String validasiWajib(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    /**
     * Memvalidasi password.
     *
     * @param password password
     * @return password jika valid
     */
    private static String validasiPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        return password;
    }

    /**
     * Mengembalikan username akun.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Mengatur username akun.
     *
     * @param username username baru
     * @throws IllegalArgumentException jika username kosong
     */
    public final void setUsername(String username) {
        this.username = validasiWajib(username, "Username tidak boleh kosong.").trim();
    }

    /**
     * Mengatur password akun.
     *
     * @param password password baru
     * @throws IllegalArgumentException jika password kosong
     */
    public final void setPassword(String password) {
        this.password = validasiPassword(password);
    }

    /**
     * Mengecek apakah password yang diberikan cocok.
     *
     * @param inputPassword password yang diinput
     * @return {@code true} jika password cocok
     */
    public boolean cekPassword(String inputPassword) {
        return password != null && password.equals(inputPassword);
    }

    /**
     * Mengembalikan nama pemilik akun.
     *
     * @return nama
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengatur nama pemilik akun.
     *
     * @param nama nama baru
     * @throws IllegalArgumentException jika nama kosong
     */
    public final void setNama(String nama) {
        this.nama = validasiWajib(nama, "Nama tidak boleh kosong.").trim();
    }

    /**
     * Mengembalikan peran akun.
     *
     * @return nama peran (mis. Admin/Customer)
     */
    public abstract String getRole();

    /**
     * Mengembalikan representasi string akun (tanpa password).
     *
     * @return ringkasan akun
     */
    @Override
    public String toString() {
        return getRole() + "{username='" + username + "', nama='" + nama + "'}";
    }
}
