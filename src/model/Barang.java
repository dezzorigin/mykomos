package model;

import model.exception.StokTidakCukupException;

/**
 * Merepresentasikan satu produk/barang yang dijual di Mykomos.
 * <p>
 * Mencakup parfum dan printilan. Field dibuat private (encapsulation) dan
 * perubahan stok divalidasi melalui method agar stok tidak menjadi negatif.
 * </p>
 */
public class Barang {

    /** ID unik barang (menggunakan slug dari PRODUK.md). */
    private String id;

    /** Nama barang yang ditampilkan ke pengguna. */
    private String nama;

    /** Kategori barang, misalnya "Parfum" atau "Printilan". */
    private String kategori;

    /** Catatan aroma/notes produk. Bisa kosong untuk printilan. */
    private String notes;

    /** Harga barang dalam rupiah (bilangan bulat). */
    private int harga;

    /** Jumlah stok yang tersedia. */
    private int stok;

    /** Path relatif file foto produk. */
    private String foto;

    /**
     * Membuat objek Barang baru.
     *
     * @param id       id unik/slug barang
     * @param nama     nama barang
     * @param kategori kategori barang
     * @param notes    notes/aroma barang
     * @param harga    harga dalam rupiah
     * @param stok     jumlah stok tersedia
     * @param foto     path foto produk
     */
    public Barang(String id, String nama, String kategori, String notes, int harga, int stok, String foto) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.notes = notes;
        this.harga = harga;
        this.stok = stok;
        this.foto = foto;
    }

    /**
     * Mengembalikan id/slug barang.
     *
     * @return id barang
     */
    public String getId() {
        return id;
    }

    /**
     * Mengatur id/slug barang.
     *
     * @param id id barang
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Mengembalikan nama barang.
     *
     * @return nama barang
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengatur nama barang.
     *
     * @param nama nama barang
     */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /**
     * Mengembalikan kategori barang.
     *
     * @return kategori barang
     */
    public String getKategori() {
        return kategori;
    }

    /**
     * Mengatur kategori barang.
     *
     * @param kategori kategori barang
     */
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /**
     * Mengembalikan notes/aroma barang.
     *
     * @return notes barang
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Mengatur notes/aroma barang.
     *
     * @param notes notes barang
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Mengembalikan harga barang.
     *
     * @return harga dalam rupiah
     */
    public int getHarga() {
        return harga;
    }

    /**
     * Mengatur harga barang.
     *
     * @param harga harga dalam rupiah
     * @throws IllegalArgumentException jika harga bernilai negatif
     */
    public void setHarga(int harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        }
        this.harga = harga;
    }

    /**
     * Mengembalikan jumlah stok tersedia.
     *
     * @return stok barang
     */
    public int getStok() {
        return stok;
    }

    /**
     * Mengatur jumlah stok barang.
     *
     * @param stok jumlah stok baru
     * @throws IllegalArgumentException jika stok bernilai negatif
     */
    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /**
     * Mengembalikan path foto barang.
     *
     * @return path foto
     */
    public String getFoto() {
        return foto;
    }

    /**
     * Mengatur path foto barang.
     *
     * @param foto path foto
     */
    public void setFoto(String foto) {
        this.foto = foto;
    }

    /**
     * Mengurangi stok barang sebanyak jumlah yang diminta.
     *
     * @param qty jumlah yang akan dikurangi
     * @throws IllegalArgumentException  jika qty kurang dari atau sama dengan 0
     * @throws StokTidakCukupException   jika qty melebihi stok yang tersedia
     */
    public void kurangiStok(int qty) throws StokTidakCukupException {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (qty > this.stok) {
            throw new StokTidakCukupException(
                    "Stok tidak mencukupi untuk '" + nama + "'. Diminta: " + qty + ", tersedia: " + this.stok + ".");
        }
        this.stok -= qty;
    }

    /**
     * Menambah stok barang sebanyak jumlah yang diberikan.
     *
     * @param qty jumlah yang akan ditambahkan
     * @throws IllegalArgumentException jika qty kurang dari atau sama dengan 0
     */
    public void tambahStok(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0.");
        }
        this.stok += qty;
    }

    /**
     * Mengecek apakah stok tersedia untuk jumlah yang diminta.
     *
     * @param qty jumlah yang diminta
     * @return {@code true} jika stok mencukupi, {@code false} jika tidak
     */
    public boolean isStokCukup(int qty) {
        return qty > 0 && this.stok >= qty;
    }

    /**
     * Mengembalikan representasi string dari barang untuk keperluan debug/tampilan sederhana.
     *
     * @return ringkasan data barang
     */
    @Override
    public String toString() {
        return "Barang{" +
                "id='" + id + '\'' +
                ", nama='" + nama + '\'' +
                ", kategori='" + kategori + '\'' +
                ", harga=" + harga +
                ", stok=" + stok +
                '}';
    }
}
