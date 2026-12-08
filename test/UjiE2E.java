package test;

import model.Admin;
import model.Akun;
import model.Bank;
import model.Barang;
import model.COD;
import model.Customer;
import model.Invoice;
import model.Keranjang;
import model.QRIS;
import model.Transaksi;
import model.exception.DataTidakDitemukanException;
import model.exception.LoginGagalException;
import model.exception.StokTidakCukupException;
import ui.Konteks;

/**
 * Uji end-to-end alur bisnis Mykomos tanpa tampilan (headless).
 *
 * <p>Menjalankan alur yang sama dengan yang dipakai GUI: login pelanggan dan
 * admin, isi keranjang, checkout QRIS/Bank/COD, admin menerima transaksi,
 * invoice terbit dan stok berkurang, plus kasus gagal (login salah, stok
 * tidak cukup, data tidak ditemukan). Jalankan dari folder akar proyek:</p>
 *
 * <pre>
 * javac -d out $(find src test -name "*.java")
 * java -cp out test.UjiE2E
 * </pre>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class UjiE2E {

    /** Jumlah kasus yang lulus. */
    private static int lulus = 0;

    /** Jumlah kasus yang gagal. */
    private static int gagal = 0;

    /**
     * Menjalankan seluruh kasus uji.
     *
     * @param args argumen baris perintah (tidak dipakai)
     * @throws Exception jika katalog gagal dimuat
     */
    public static void main(String[] args) throws Exception {
        Konteks konteks = new Konteks();

        // 1. Katalog termuat 14 produk.
        cek("katalog 14 produk", konteks.getKatalog().size() == 14);

        // 2. Login pelanggan benar.
        Akun akun = konteks.login("customer", "customer123");
        cek("login pelanggan", akun instanceof Customer && "Customer".equals(akun.getRole()));
        Customer customer = (Customer) akun;

        // 3. Login salah ditolak.
        boolean loginSalahDitolak = false;
        try {
            konteks.login("customer", "salah");
        } catch (LoginGagalException e) {
            loginSalahDitolak = true;
        }
        cek("login salah ditolak", loginSalahDitolak);
        konteks.login("customer", "customer123");

        // 4. Isi keranjang: 2 Inception + 1 Botol Spray 30ml.
        Barang inception = konteks.getKatalog().cariById("inception");
        Barang botol = konteks.getKatalog().cariById("botol-spray-30ml");
        int stokInceptionAwal = inception.getStok();
        Keranjang keranjang = new Keranjang();
        keranjang.tambahBarang(inception, 2);
        keranjang.tambahBarang(botol, 1);
        cek("total keranjang", keranjang.hitungTotal() == 2 * 189000 + 15000);

        // 5. Ubah qty dan hapus item.
        keranjang.ubahQty("botol-spray-30ml", 3);
        cek("ubah qty", keranjang.hitungTotal() == 2 * 189000 + 3 * 15000);
        keranjang.hapus("botol-spray-30ml");
        cek("hapus item", keranjang.size() == 1 && keranjang.hitungTotal() == 2 * 189000);

        // 6. Checkout QRIS -> transaksi PENDING, keranjang kosong, stok belum berkurang.
        Transaksi trxQris = konteks.checkout(customer, keranjang, new QRIS());
        cek("checkout QRIS pending", trxQris.isPending() && keranjang.isEmpty());
        cek("stok belum berkurang saat pending", inception.getStok() == stokInceptionAwal);

        // 7. Checkout Bank dan COD.
        Keranjang keranjang2 = new Keranjang();
        keranjang2.tambahBarang(konteks.getKatalog().cariById("glitch"), 1);
        Transaksi trxBank = konteks.checkout(customer, keranjang2, new Bank());
        Keranjang keranjang3 = new Keranjang();
        keranjang3.tambahBarang(konteks.getKatalog().cariById("pipet-gelas-ukur"), 1);
        Transaksi trxCod = konteks.checkout(customer, keranjang3, new COD());
        cek("checkout Bank + COD", trxBank.isPending() && trxCod.isPending()
                && "Bank".equals(trxBank.getPembayaran().getNama())
                && "COD".equals(trxCod.getPembayaran().getNama()));

        // 8. Login admin.
        Akun akunAdmin = konteks.login("admin", "admin123");
        cek("login admin", akunAdmin instanceof Admin && "Admin".equals(akunAdmin.getRole()));

        // 9. Admin menerima transaksi QRIS -> invoice terbit, stok berkurang 2.
        Invoice invoice = konteks.terimaTransaksi(trxQris);
        cek("transaksi diterima", trxQris.isDiterima());
        cek("invoice terbit", invoice.getIdTransaksi().equals(trxQris.getId())
                && invoice.getTotal() == 2 * 189000
                && invoice.toDisplayText().contains("Inception"));
        cek("stok berkurang setelah diterima", inception.getStok() == stokInceptionAwal - 2);

        // 10. Menerima dua kali ditolak.
        boolean terimaDuaKaliDitolak = false;
        try {
            konteks.terimaTransaksi(trxQris);
        } catch (IllegalStateException e) {
            terimaDuaKaliDitolak = true;
        }
        cek("terima dua kali ditolak", terimaDuaKaliDitolak);

        // 11. Riwayat pelanggan berisi 3 transaksi dan 1 invoice.
        cek("riwayat pelanggan", konteks.getTransaksiCustomer("customer").size() == 3
                && konteks.getInvoiceCustomer("customer").size() == 1);

        // 12. Stok tidak cukup saat tambah ke keranjang.
        boolean stokDitolak = false;
        try {
            new Keranjang().tambahBarang(inception, inception.getStok() + 1);
        } catch (StokTidakCukupException e) {
            stokDitolak = true;
        }
        cek("stok tidak cukup ditolak", stokDitolak);

        // 13. Barang tidak ditemukan.
        boolean tidakDitemukan = false;
        try {
            konteks.getKatalog().cariById("tidak-ada");
        } catch (DataTidakDitemukanException e) {
            tidakDitemukan = true;
        }
        cek("data tidak ditemukan", tidakDitemukan);

        // 14. Admin kelola barang: tambah, edit, hapus.
        konteks.getKatalog().tambah(new Barang("uji-baru", "Uji Baru", "Parfum",
                "Fresh", 100000, 5, "assets/produk/uji-baru.png"));
        konteks.getKatalog().update("uji-baru", new Barang("uji-baru", "Uji Baru V2",
                "Parfum", "Woody", 110000, 7, "assets/produk/uji-baru.png"));
        boolean kelolaOk = konteks.getKatalog().size() == 15
                && konteks.getKatalog().cariById("uji-baru").getHarga() == 110000;
        konteks.getKatalog().hapus("uji-baru");
        cek("admin tambah/edit/hapus barang", kelolaOk && konteks.getKatalog().size() == 14);

        System.out.println();
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal dari "
                + (lulus + gagal) + " kasus.");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    /**
     * Mencatat hasil satu kasus uji.
     *
     * @param nama  nama kasus
     * @param benar hasil pemeriksaan
     */
    private static void cek(String nama, boolean benar) {
        if (benar) {
            lulus++;
            System.out.println("[LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("[GAGAL] " + nama);
        }
    }
}
