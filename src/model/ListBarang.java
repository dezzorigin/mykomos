package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.exception.DataTidakDitemukanException;

/**
 * Mengelola daftar/katalog barang Mykomos.
 * <p>
 * Menyimpan koleksi {@link Barang} menggunakan {@link ArrayList} dan menyediakan
 * operasi dasar tambah, update, hapus, cari, serta pengambilan seluruh data.
 * </p>
 */
public class ListBarang {

    /** Koleksi barang yang dikelola. */
    private final List<Barang> daftar;

    /**
     * Membuat ListBarang kosong.
     */
    public ListBarang() {
        this.daftar = new ArrayList<>();
    }

    /**
     * Membuat ListBarang dengan data awal.
     *
     * @param daftarAwal daftar barang awal
     */
    public ListBarang(List<Barang> daftarAwal) {
        this.daftar = new ArrayList<>();
        if (daftarAwal != null) {
            this.daftar.addAll(daftarAwal);
        }
    }

    /**
     * Menambahkan barang baru ke katalog.
     *
     * @param barang barang yang akan ditambahkan
     * @throws IllegalArgumentException jika barang null atau id sudah ada
     */
    public void tambah(Barang barang) {
        if (barang == null) {
            throw new IllegalArgumentException("Barang tidak boleh null.");
        }
        if (barang.getId() == null || barang.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("ID barang tidak boleh kosong.");
        }
        if (cariByIdInternal(barang.getId()) != null) {
            throw new IllegalArgumentException("Barang dengan id '" + barang.getId() + "' sudah ada.");
        }
        daftar.add(barang);
    }

    /**
     * Memperbarui data barang berdasarkan id.
     *
     * @param id          id barang yang akan diperbarui
     * @param barangBaru  data barang baru
     * @throws DataTidakDitemukanException jika barang dengan id tersebut tidak ada
     * @throws IllegalArgumentException     jika parameter tidak valid
     */
    public void update(String id, Barang barangBaru) throws DataTidakDitemukanException {
        if (barangBaru == null) {
            throw new IllegalArgumentException("Data barang baru tidak boleh null.");
        }
        Barang lama = cariById(id);
        lama.setNama(barangBaru.getNama());
        lama.setKategori(barangBaru.getKategori());
        lama.setNotes(barangBaru.getNotes());
        lama.setHarga(barangBaru.getHarga());
        lama.setStok(barangBaru.getStok());
        lama.setFoto(barangBaru.getFoto());
    }

    /**
     * Menghapus barang berdasarkan id.
     *
     * @param id id barang yang akan dihapus
     * @return barang yang dihapus
     * @throws DataTidakDitemukanException jika barang tidak ditemukan
     */
    public Barang hapus(String id) throws DataTidakDitemukanException {
        Barang barang = cariById(id);
        daftar.remove(barang);
        return barang;
    }

    /**
     * Mencari barang berdasarkan id (slug).
     *
     * @param id id barang
     * @return barang yang ditemukan
     * @throws DataTidakDitemukanException jika barang tidak ditemukan
     */
    public Barang cariById(String id) throws DataTidakDitemukanException {
        Barang found = cariByIdInternal(id);
        if (found == null) {
            throw new DataTidakDitemukanException("Barang dengan id '" + id + "' tidak ditemukan.");
        }
        return found;
    }

    /**
     * Mencari barang berdasarkan id tanpa melempar exception.
     *
     * @param id id barang
     * @return barang jika ditemukan, atau {@code null}
     */
    private Barang cariByIdInternal(String id) {
        if (id == null) {
            return null;
        }
        for (Barang b : daftar) {
            if (id.equalsIgnoreCase(b.getId())) {
                return b;
            }
        }
        return null;
    }

    /**
     * Mencari barang berdasarkan nama (case-insensitive, cocok sebagian).
     *
     * @param nama nama yang dicari
     * @return daftar barang yang namanya mengandung kata kunci
     * @throws DataTidakDitemukanException jika tidak ada barang yang cocok
     */
    public List<Barang> cariByNama(String nama) throws DataTidakDitemukanException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataTidakDitemukanException("Kata kunci nama tidak boleh kosong.");
        }
        String keyword = nama.trim().toLowerCase();
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : daftar) {
            if (b.getNama() != null && b.getNama().toLowerCase().contains(keyword)) {
                hasil.add(b);
            }
        }
        if (hasil.isEmpty()) {
            throw new DataTidakDitemukanException("Barang dengan nama '" + nama + "' tidak ditemukan.");
        }
        return hasil;
    }

    /**
     * Mengembalikan semua barang dalam katalog.
     *
     * @return list barang (tidak dapat dimodifikasi langsung)
     */
    public List<Barang> getSemua() {
        return Collections.unmodifiableList(daftar);
    }

    /**
     * Mengembalikan jumlah barang dalam katalog.
     *
     * @return jumlah barang
     */
    public int size() {
        return daftar.size();
    }

    /**
     * Mengecek apakah katalog kosong.
     *
     * @return {@code true} jika tidak ada barang
     */
    public boolean isEmpty() {
        return daftar.isEmpty();
    }
}
