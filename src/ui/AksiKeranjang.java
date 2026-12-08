package ui;

import model.Barang;

/**
 * Kontrak aksi "tambah ke keranjang" dari kartu produk.
 *
 * <p>Interface ini adalah contoh abstraction di lapisan tampilan:
 * {@link KartuBarang} hanya tahu kontrak ini, sedangkan perilaku
 * sebenarnya (validasi stok, memperbarui tabel keranjang, pesan status)
 * diimplementasikan {@link CustomerFrame}. Dengan begitu kartu produk
 * tidak terikat pada jendela tertentu dan dapat dipakai ulang.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
@FunctionalInterface
public interface AksiKeranjang {

    /**
     * Menambahkan barang ke keranjang.
     *
     * @param barang barang yang ditambahkan
     * @param qty    jumlah yang ditambahkan
     */
    void tambah(Barang barang, int qty);
}
