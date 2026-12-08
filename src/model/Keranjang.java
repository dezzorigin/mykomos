package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.exception.DataTidakDitemukanException;
import model.exception.StokTidakCukupException;

/**
 * Merepresentasikan keranjang belanja pelanggan.
 * <p>
 * Keranjang menyimpan kumpulan {@link KeranjangItem} dan memastikan jumlah
 * barang yang diminta tidak melebihi stok yang tersedia.
 * </p>
 */
public class Keranjang {

    /** Daftar item dalam keranjang. */
    private final List<KeranjangItem> items;

    /**
     * Membuat keranjang kosong.
     */
    public Keranjang() {
        this.items = new ArrayList<>();
    }

    /**
     * Menambahkan barang ke keranjang.
     * <p>
     * Jika barang yang sama sudah ada, jumlahnya akan ditambahkan.
     * </p>
     *
     * @param barang barang yang ditambahkan
     * @param qty    jumlah yang ditambahkan
     * @throws IllegalArgumentException jika barang null atau qty tidak valid
     * @throws StokTidakCukupException  jika total qty melebihi stok
     */
    public void tambahBarang(Barang barang, int qty) throws StokTidakCukupException {
        if (barang == null) {
            throw new IllegalArgumentException("Barang tidak boleh null.");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        }

        KeranjangItem existing = cariItemInternal(barang.getId());
        int qtySekarang = (existing == null) ? 0 : existing.getQty();
        int qtyBaru = qtySekarang + qty;

        if (qtyBaru > barang.getStok()) {
            throw new StokTidakCukupException(
                    "Stok tidak mencukupi untuk '" + barang.getNama() + "'. Diminta: " + qtyBaru
                            + ", tersedia: " + barang.getStok() + ".");
        }

        if (existing == null) {
            items.add(new KeranjangItem(barang, qty));
        } else {
            existing.setQty(qtyBaru);
        }
    }

    /**
     * Mengubah jumlah barang dalam keranjang.
     *
     * @param idBarang id barang
     * @param qtyBaru  jumlah baru
     * @throws DataTidakDitemukanException jika barang tidak ada di keranjang
     * @throws StokTidakCukupException     jika qty baru melebihi stok
     * @throws IllegalArgumentException    jika qty baru tidak valid
     */
    public void ubahQty(String idBarang, int qtyBaru)
            throws DataTidakDitemukanException, StokTidakCukupException {
        if (qtyBaru <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0. Gunakan hapus() untuk menghapus item.");
        }

        KeranjangItem item = cariItem(idBarang);
        Barang barang = item.getBarang();
        if (qtyBaru > barang.getStok()) {
            throw new StokTidakCukupException(
                    "Stok tidak mencukupi untuk '" + barang.getNama() + "'. Diminta: " + qtyBaru
                            + ", tersedia: " + barang.getStok() + ".");
        }
        item.setQty(qtyBaru);
    }

    /**
     * Menghapus item dari keranjang berdasarkan id barang.
     *
     * @param idBarang id barang yang dihapus
     * @return item yang dihapus
     * @throws DataTidakDitemukanException jika item tidak ditemukan
     */
    public KeranjangItem hapus(String idBarang) throws DataTidakDitemukanException {
        KeranjangItem item = cariItem(idBarang);
        items.remove(item);
        return item;
    }

    /**
     * Mencari item keranjang berdasarkan id barang.
     *
     * @param idBarang id barang
     * @return item keranjang
     * @throws DataTidakDitemukanException jika item tidak ditemukan
     */
    public KeranjangItem cariItem(String idBarang) throws DataTidakDitemukanException {
        KeranjangItem item = cariItemInternal(idBarang);
        if (item == null) {
            throw new DataTidakDitemukanException("Barang dengan id '" + idBarang + "' tidak ada di keranjang.");
        }
        return item;
    }

    /**
     * Mencari item keranjang tanpa melempar exception.
     *
     * @param idBarang id barang
     * @return item atau null jika tidak ada
     */
    private KeranjangItem cariItemInternal(String idBarang) {
        if (idBarang == null) {
            return null;
        }
        for (KeranjangItem item : items) {
            if (idBarang.equalsIgnoreCase(item.getBarang().getId())) {
                return item;
            }
        }
        return null;
    }

    /**
     * Mengembalikan semua item dalam keranjang.
     *
     * @return daftar item (tidak dapat dimodifikasi langsung)
     */
    public List<KeranjangItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Menghitung total harga seluruh item di keranjang.
     *
     * @return total harga
     */
    public int hitungTotal() {
        int total = 0;
        for (KeranjangItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Mengosongkan seluruh isi keranjang.
     */
    public void kosongkan() {
        items.clear();
    }

    /**
     * Mengecek apakah keranjang kosong.
     *
     * @return {@code true} jika keranjang kosong
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Mengembalikan jumlah item (baris) dalam keranjang.
     *
     * @return jumlah item
     */
    public int size() {
        return items.size();
    }

    /**
     * Mengembalikan total jumlah unit barang dalam keranjang.
     *
     * @return total qty
     */
    public int getTotalQty() {
        int total = 0;
        for (KeranjangItem item : items) {
            total += item.getQty();
        }
        return total;
    }
}
