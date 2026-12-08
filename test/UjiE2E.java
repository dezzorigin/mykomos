package test;

import model.Admin;
import model.Akun;
import model.Bank;
import model.Barang;
import model.COD;
import model.Customer;
import model.DataStore;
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
 * invoice terbit dan stok berkurang, plus kasus gagal dan edge case hasil
 * audit (qty tidak valid, checkout kosong, reservasi stok pesanan pending,
 * data barang tidak valid, id duplikat, simpan/muat ulang katalog).
 * Jalankan dari folder akar proyek:</p>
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

    /** Kelas uji hanya dijalankan lewat {@link #main(String[])}. */
    private UjiE2E() {
    }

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

        // 15. Checkout keranjang kosong ditolak.
        boolean checkoutKosongDitolak = false;
        try {
            konteks.checkout(customer, new Keranjang(), new QRIS());
        } catch (IllegalArgumentException e) {
            checkoutKosongDitolak = true;
        }
        cek("checkout keranjang kosong ditolak", checkoutKosongDitolak);

        // 16. Qty nol dan negatif ditolak di keranjang.
        boolean qtyNolDitolak = false;
        try {
            new Keranjang().tambahBarang(inception, 0);
        } catch (IllegalArgumentException e) {
            qtyNolDitolak = true;
        }
        cek("qty nol ditolak", qtyNolDitolak);
        boolean qtyNegatifDitolak = false;
        try {
            Keranjang k = new Keranjang();
            k.tambahBarang(inception, 1);
            k.ubahQty("inception", -1);
        } catch (IllegalArgumentException e) {
            qtyNegatifDitolak = true;
        }
        cek("qty negatif ditolak", qtyNegatifDitolak);

        // 17. Data barang tidak valid ditolak konstruktor (harga/stok/nama).
        cek("harga negatif ditolak", ditolak(() ->
                new Barang("x1", "X", "Parfum", "Fresh", -1, 1, "")));
        cek("harga nol ditolak", ditolak(() ->
                new Barang("x2", "X", "Parfum", "Fresh", 0, 1, "")));
        cek("stok negatif ditolak", ditolak(() ->
                new Barang("x3", "X", "Parfum", "Fresh", 1000, -1, "")));
        cek("nama kosong ditolak", ditolak(() ->
                new Barang("x4", " ", "Parfum", "Fresh", 1000, 1, "")));

        // 18. ID barang duplikat ditolak katalog.
        boolean idDuplikatDitolak = false;
        try {
            konteks.getKatalog().tambah(new Barang("inception", "Inception Lagi",
                    "Parfum", "Fresh", 1000, 1, ""));
        } catch (IllegalArgumentException e) {
            idDuplikatDitolak = true;
        }
        cek("id duplikat ditolak", idDuplikatDitolak);

        // 19. Login kosong dan pembayaran total nol ditolak.
        boolean loginKosongDitolak = false;
        try {
            konteks.login("", "");
        } catch (LoginGagalException e) {
            loginKosongDitolak = true;
        }
        cek("login kosong ditolak", loginKosongDitolak);
        cek("pembayaran total nol ditolak", ditolak(() -> new QRIS().proses(0)));

        // 20. Reservasi pending mencegah oversell: Empire stok 18 dipesan
        // seluruhnya (PENDING), checkout berikutnya untuk Empire ditolak
        // walau stok fisik belum berkurang.
        Barang empire = konteks.getKatalog().cariById("empire");
        Keranjang keranjangEmpire = new Keranjang();
        keranjangEmpire.tambahBarang(empire, empire.getStok());
        Transaksi trxEmpire = konteks.checkout(customer, keranjangEmpire, new QRIS());
        cek("guard transaksi pending terdeteksi",
                konteks.adaTransaksiPendingUntuk("empire")
                        && konteks.qtyDireservasiPending("empire") == 18);
        Keranjang keranjangEmpire2 = new Keranjang();
        keranjangEmpire2.tambahBarang(empire, 1);
        boolean oversellDitolak = false;
        try {
            konteks.checkout(customer, keranjangEmpire2, new COD());
        } catch (StokTidakCukupException e) {
            oversellDitolak = true;
        }
        cek("checkout melebihi stok bebas ditolak", oversellDitolak
                && !keranjangEmpire2.isEmpty());
        konteks.terimaTransaksi(trxEmpire);
        cek("stok habis setelah diterima + guard lepas",
                empire.getStok() == 0 && !konteks.adaTransaksiPendingUntuk("empire"));

        // 21. ID transaksi selalu unik walau checkout berurutan cepat.
        Keranjang kA = new Keranjang();
        kA.tambahBarang(konteks.getKatalog().cariById("slow-living"), 1);
        Keranjang kB = new Keranjang();
        kB.tambahBarang(konteks.getKatalog().cariById("slow-living"), 1);
        Transaksi trxA = konteks.checkout(customer, kA, new QRIS());
        Transaksi trxB = konteks.checkout(customer, kB, new QRIS());
        cek("id transaksi unik", !trxA.getId().equals(trxB.getId()));

        // 22. Simpan katalog ke CSV lalu muat ulang: data utuh (roundtrip).
        java.nio.file.Path berkasUji = java.nio.file.Files.createTempFile("mykomos-uji", ".csv");
        DataStore ds = new DataStore();
        ds.simpanBarang(konteks.getKatalog(), berkasUji.toString());
        boolean roundtrip = ds.loadBarang(berkasUji.toString()).size() == 14
                && ds.loadBarang(berkasUji.toString()).cariById("reflection").getHarga() == 179000;
        java.nio.file.Files.deleteIfExists(berkasUji);
        cek("simpan dan muat ulang katalog", roundtrip);

        // 23. Invoice per transaksi untuk dua sisi (pembeli dan penjual):
        // pending belum punya invoice; setelah diterima, invoiceUntuk
        // mengembalikan invoice transaksi itu sendiri, bukan yang lain.
        cek("invoice pending belum terbit", konteks.invoiceUntuk(trxBank) == null);
        Invoice invoiceQris = konteks.invoiceUntuk(trxQris);
        cek("invoice per transaksi cocok", invoiceQris != null
                && invoiceQris.getIdTransaksi().equals(trxQris.getId())
                && invoiceQris.getId().equals("INV-" + trxQris.getId()));
        konteks.terimaTransaksi(trxBank);
        Invoice invoiceBank = konteks.invoiceUntuk(trxBank);
        cek("invoice terbit setelah diterima (sisi admin)", invoiceBank != null
                && invoiceBank.getIdTransaksi().equals(trxBank.getId())
                && !invoiceBank.getId().equals(invoiceQris.getId()));
        cek("invoice transaksi tak dikenal null", konteks.invoiceUntuk(null) == null);

        System.out.println();
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal dari "
                + (lulus + gagal) + " kasus.");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    /**
     * Mengecek apakah aksi melempar IllegalArgumentException.
     *
     * @param aksi aksi yang dijalankan
     * @return {@code true} jika aksi ditolak dengan IllegalArgumentException
     */
    private static boolean ditolak(Runnable aksi) {
        try {
            aksi.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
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
