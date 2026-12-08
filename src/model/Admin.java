package model;

/**
 * Akun admin Mykomos.
 * <p>
 * Admin dapat mengelola barang dan menerima transaksi pelanggan.
 * </p>
 */
public class Admin extends Akun {

    /**
     * Membuat akun admin.
     *
     * @param username username admin
     * @param password password admin
     * @param nama     nama admin
     */
    public Admin(String username, String password, String nama) {
        super(username, password, nama);
    }

    /**
     * Mengembalikan peran akun.
     *
     * @return "Admin"
     */
    @Override
    public String getRole() {
        return "Admin";
    }
}
