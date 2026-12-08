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
        setUsername(username);
        setPassword(password);
        setNama(nama);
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
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    /**
     * Mengatur password akun.
     *
     * @param password password baru
     * @throws IllegalArgumentException jika password kosong
     */
    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        this.password = password;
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
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nama = nama.trim();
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
