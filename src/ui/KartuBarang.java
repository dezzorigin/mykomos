package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.BiConsumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

import model.Barang;

/**
 * Kartu satu produk pada katalog pelanggan.
 *
 * <p>Menampilkan foto (atau placeholder bila foto belum ada), nama, notes,
 * harga, dan stok, dilengkapi pemilih jumlah dan tombol tambah ke keranjang.
 * Aksi tambah diteruskan ke pemanggil lewat callback agar kartu tidak perlu
 * mengetahui isi keranjang.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class KartuBarang extends JPanel {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

    /** Lebar foto pada kartu. */
    private static final int LEBAR_FOTO = 210;

    /** Tinggi foto pada kartu. */
    private static final int TINGGI_FOTO = 150;

    /** Barang yang ditampilkan kartu ini. */
    private final Barang barang;

    /** Pemilih jumlah yang akan ditambahkan. */
    private final JSpinner spinQty;

    /**
     * Membuat kartu produk.
     *
     * @param barang       barang yang ditampilkan
     * @param saatTambah   callback saat tombol tambah ditekan (barang, jumlah)
     */
    public KartuBarang(Barang barang, BiConsumer<Barang, Integer> saatTambah) {
        this.barang = barang;
        setLayout(new BorderLayout(0, 8));
        setBackground(Tema.KARTU);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        setPreferredSize(new Dimension(LEBAR_FOTO + 24, 330));

        JLabel foto = new JLabel(Tema.fotoProduk(barang.getFoto(), barang.getNama(), LEBAR_FOTO, TINGGI_FOTO));
        foto.setHorizontalAlignment(SwingConstants.CENTER);
        add(foto, BorderLayout.NORTH);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBackground(Tema.KARTU);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(1, 0, 1, 0);

        c.gridy = 0;
        isi.add(Tema.label(barang.getKategori().toUpperCase(), Tema.FONT_KECIL, Tema.EMAS), c);
        c.gridy = 1;
        isi.add(Tema.label(barang.getNama(), Tema.FONT_SUBJUDUL, Tema.PLUM), c);
        c.gridy = 2;
        String notes = barang.getNotes() == null || barang.getNotes().trim().isEmpty()
                ? "Perlengkapan racik parfum" : barang.getNotes();
        isi.add(Tema.label(notes, Tema.FONT_KECIL, Tema.TEKS_REDUP), c);
        c.gridy = 3;
        c.insets = new Insets(8, 0, 1, 0);
        isi.add(Tema.label(Tema.rupiah(barang.getHarga()), Tema.FONT_HARGA, Tema.PLUM), c);
        c.gridy = 4;
        c.insets = new Insets(1, 0, 8, 0);
        String stokTeks = barang.getStok() > 0 ? "Stok " + barang.getStok() : "Stok habis";
        isi.add(Tema.label(stokTeks, Tema.FONT_KECIL,
                barang.getStok() > 0 ? Tema.TEKS_REDUP : Tema.MERAH), c);
        add(isi, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new BorderLayout(8, 0));
        aksi.setBackground(Tema.KARTU);
        int maks = Math.max(1, barang.getStok());
        spinQty = new JSpinner(new SpinnerNumberModel(1, 1, maks, 1));
        spinQty.setFont(Tema.FONT_BODY);
        spinQty.setPreferredSize(new Dimension(64, 36));
        JButton tombolTambah = Tema.tombolUtama("Tambah");
        tombolTambah.setEnabled(barang.getStok() > 0);
        spinQty.setEnabled(barang.getStok() > 0);
        tombolTambah.addActionListener(e -> saatTambah.accept(barang, (Integer) spinQty.getValue()));
        aksi.add(spinQty, BorderLayout.WEST);
        aksi.add(tombolTambah, BorderLayout.CENTER);
        add(aksi, BorderLayout.SOUTH);
    }

    /**
     * Mengembalikan barang pada kartu ini.
     *
     * @return barang kartu
     */
    public Barang getBarang() {
        return barang;
    }
}
