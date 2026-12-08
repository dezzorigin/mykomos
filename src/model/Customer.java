package model;

/**
 * Akun customer/pelanggan Mykomos.
 * <p>
 * Customer dapat melihat katalog, mengelola keranjang, checkout, dan melihat riwayat/invoice.
 * </p>
 */
public class Customer extends Akun {

    /**
     * Membuat akun customer.
     *
     * @param username username customer
     * @param password password customer
     * @param nama     nama customer
     */
    public Customer(String username, String password, String nama) {
        super(username, password, nama);
    }

    /**
     * Mengembalikan peran akun.
     *
     * @return "Customer"
     */
    @Override
    public String getRole() {
        return "Customer";
    }
}
