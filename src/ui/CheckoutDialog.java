package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import model.Bank;
import model.COD;
import model.Keranjang;
import model.KeranjangItem;
import model.Pembayaran;
import model.QRIS;

/**
 * Dialog checkout: ringkasan belanja dan pilihan metode pembayaran.
 *
 * <p>Daftar item ditampilkan baris per baris (nama, harga satuan, qty,
 * subtotal) di dalam kartu yang dapat digulir vertikal bila itemnya banyak,
 * sehingga ringkasan selalu terlihat penuh. Tiga metode pembayaran dari
 * model ditawarkan sebagai pilihan radio — {@link QRIS}, {@link Bank}, dan
 * {@link COD} — dan instruksi pembayarannya diambil langsung dari objek
 * pembayaran terpilih (polymorphism). Konfirmasi meneruskan pembayaran
 * terpilih ke pemanggil untuk dibuatkan transaksi.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.1
 */
public class CheckoutDialog extends JDialog {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

    /** Tinggi satu baris item ringkasan. */
    private static final int TINGGI_BARIS_ITEM = 30;

    /** Jumlah baris item maksimum yang tampil tanpa gulir. */
    private static final int MAKS_BARIS_TAMPIL = 6;

    /** Keranjang yang akan di-checkout. */
    private final Keranjang keranjang;

    /** Callback saat pelanggan mengonfirmasi pembayaran. */
    private final Consumer<Pembayaran> saatKonfirmasi;

    /** Pilihan metode pembayaran. */
    private final JRadioButton radioQris = new JRadioButton("QRIS", true);

    /** Pilihan pembayaran transfer bank. */
    private final JRadioButton radioBank = new JRadioButton("Transfer Bank");

    /** Pilihan pembayaran COD. */
    private final JRadioButton radioCod = new JRadioButton("COD (bayar di tempat)");

    /** Area instruksi pembayaran. */
    private final JTextArea txtInstruksi = new JTextArea(3, 36);

    /**
     * Membuat dialog checkout.
     *
     * @param pemilik        jendela pemilik dialog
     * @param keranjang      keranjang belanja pelanggan
     * @param saatKonfirmasi callback pembayaran terpilih saat dikonfirmasi
     */
    public CheckoutDialog(Frame pemilik, Keranjang keranjang, Consumer<Pembayaran> saatKonfirmasi) {
        super(pemilik, "Checkout — Mykomos", true);
        this.keranjang = keranjang;
        this.saatKonfirmasi = saatKonfirmasi;
        setSize(560, 690);
        setLocationRelativeTo(pemilik);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.IVORY);
        add(panelIsi(), BorderLayout.CENTER);
        add(panelTombol(), BorderLayout.SOUTH);
        perbaruiInstruksi();
    }

    /**
     * Panel isi: ringkasan item, total, pilihan pembayaran, instruksi.
     *
     * @return panel isi dialog
     */
    private JPanel panelIsi() {
        // BorderLayout, bukan GridBag: kartu ringkasan di CENTER selalu
        // mendapat seluruh ruang sisa sehingga daftar item tidak pernah
        // tertekan sampai hilang (bug ringkasan kosong pada tes langsung).
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Tema.IVORY);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));

        JPanel kepala = new JPanel(new BorderLayout(0, 2));
        kepala.setBackground(Tema.IVORY);
        kepala.add(Tema.label("Ringkasan belanja", Tema.FONT_JUDUL, Tema.PLUM), BorderLayout.NORTH);
        kepala.add(Tema.label(keranjang.getTotalQty() + " barang dari keranjangmu",
                Tema.FONT_BODY, Tema.TEKS_REDUP), BorderLayout.CENTER);
        panel.add(kepala, BorderLayout.NORTH);

        panel.add(kartuRingkasan(), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(0, 10));
        bawah.setBackground(Tema.IVORY);
        bawah.add(Tema.label("Metode pembayaran", Tema.FONT_SUBJUDUL, Tema.PLUM), BorderLayout.NORTH);
        bawah.add(kartuPembayaran(), BorderLayout.CENTER);
        txtInstruksi.setFont(Tema.FONT_BODY);
        txtInstruksi.setForeground(Tema.TEKS);
        txtInstruksi.setEditable(false);
        txtInstruksi.setLineWrap(true);
        txtInstruksi.setWrapStyleWord(true);
        txtInstruksi.setBackground(Tema.KARTU);
        txtInstruksi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.EMAS, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        bawah.add(txtInstruksi, BorderLayout.SOUTH);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Kartu ringkasan: kepala kolom, daftar item bergulir vertikal, total.
     *
     * @return kartu ringkasan belanja
     */
    private JPanel kartuRingkasan() {
        JPanel kartu = new JPanel(new BorderLayout(0, 8));
        kartu.setBackground(Tema.KARTU);
        kartu.setBorder(Tema.borderKartu(14));
        kartu.add(barisItem("Barang", "Qty", "Subtotal", true), BorderLayout.NORTH);

        JPanel daftar = new JPanel(new GridBagLayout());
        daftar.setBackground(Tema.KARTU);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        int baris = 0;
        for (KeranjangItem item : keranjang.getItems()) {
            c.gridy = baris++;
            daftar.add(barisItem(
                    item.getBarang().getNama() + "  ·  " + Tema.rupiah(item.getBarang().getHarga()),
                    "x" + item.getQty(),
                    Tema.rupiah(item.getSubtotal()), false), c);
        }
        // Pengisi agar baris item tetap rapat di atas saat daftar pendek.
        c.gridy = baris;
        c.weighty = 1;
        daftar.add(new JPanel() {
            /** Versi serialisasi panel pengisi. */
            private static final long serialVersionUID = 1L;

            {
                setBackground(Tema.KARTU);
            }
        }, c);

        JScrollPane gulir = new JScrollPane(daftar);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(Tema.KARTU);
        gulir.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.getVerticalScrollBar().setUnitIncrement(TINGGI_BARIS_ITEM);
        int barisTampil = Math.min(keranjang.getItems().size(), MAKS_BARIS_TAMPIL);
        gulir.setPreferredSize(new Dimension(0, barisTampil * TINGGI_BARIS_ITEM + 4));
        kartu.add(gulir, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setBackground(Tema.KARTU);
        bawah.add(new JSeparator(), BorderLayout.NORTH);
        JPanel barisTotal = new JPanel(new BorderLayout());
        barisTotal.setBackground(Tema.KARTU);
        barisTotal.add(Tema.label("Total", Tema.FONT_SUBJUDUL, Tema.PLUM), BorderLayout.WEST);
        JLabel lblTotal = Tema.label(Tema.rupiah(keranjang.hitungTotal()),
                Tema.FONT_SUBJUDUL, Tema.PLUM);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        barisTotal.add(lblTotal, BorderLayout.EAST);
        bawah.add(barisTotal, BorderLayout.CENTER);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    /**
     * Membuat satu baris item ringkasan (nama+harga satuan, qty, subtotal).
     *
     * @param nama     nama barang dan harga satuan
     * @param qty      jumlah
     * @param subtotal subtotal terformat
     * @param kepala   {@code true} untuk baris kepala kolom
     * @return panel baris item
     */
    private JPanel barisItem(String nama, String qty, String subtotal, boolean kepala) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setBackground(Tema.KARTU);
        p.setPreferredSize(new Dimension(0, kepala ? 22 : TINGGI_BARIS_ITEM));
        p.add(Tema.label(nama, kepala ? Tema.FONT_KECIL : Tema.FONT_BODY,
                kepala ? Tema.EMAS : Tema.TEKS), BorderLayout.CENTER);
        JLabel lblQty = Tema.label(qty, kepala ? Tema.FONT_KECIL : Tema.FONT_BODY,
                kepala ? Tema.EMAS : Tema.TEKS_REDUP);
        lblQty.setPreferredSize(new Dimension(44, 0));
        lblQty.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel lblSubtotal = Tema.label(subtotal,
                kepala ? Tema.FONT_KECIL : Tema.FONT_BODY_TEBAL,
                kepala ? Tema.EMAS : Tema.PLUM);
        lblSubtotal.setPreferredSize(new Dimension(110, 0));
        lblSubtotal.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel timur = new JPanel(new BorderLayout(12, 0));
        timur.setBackground(Tema.KARTU);
        timur.add(lblQty, BorderLayout.WEST);
        timur.add(lblSubtotal, BorderLayout.EAST);
        p.add(timur, BorderLayout.EAST);
        return p;
    }

    /**
     * Kartu pilihan metode pembayaran.
     *
     * @return kartu pembayaran
     */
    private JPanel kartuPembayaran() {
        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(Tema.KARTU);
        kartu.setBorder(Tema.borderKartu(12));
        ButtonGroup grup = new ButtonGroup();
        grup.add(radioQris);
        grup.add(radioBank);
        grup.add(radioCod);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 4, 3, 4);
        int baris = 0;
        for (JRadioButton radio : new JRadioButton[]{radioQris, radioBank, radioCod}) {
            radio.setFont(Tema.FONT_BODY);
            radio.setBackground(Tema.KARTU);
            radio.setForeground(Tema.TEKS);
            radio.setFocusPainted(false);
            radio.addActionListener(e -> perbaruiInstruksi());
            c.gridy = baris++;
            kartu.add(radio, c);
        }
        return kartu;
    }

    /**
     * Panel tombol batal dan konfirmasi.
     *
     * @return panel tombol
     */
    private JPanel panelTombol() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(Tema.IVORY);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));
        JButton tombolBatal = Tema.tombolSekunder("Batal");
        tombolBatal.addActionListener(e -> dispose());
        JButton tombolKonfirmasi = Tema.tombolUtama("Buat pesanan");
        tombolKonfirmasi.addActionListener(e -> {
            // Matikan tombol lebih dulu agar klik ganda tidak membuat
            // dua pesanan dari keranjang yang sama.
            tombolKonfirmasi.setEnabled(false);
            tombolBatal.setEnabled(false);
            saatKonfirmasi.accept(pembayaranTerpilih());
            dispose();
        });
        panel.add(tombolBatal, BorderLayout.WEST);
        panel.add(tombolKonfirmasi, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Membuat objek pembayaran sesuai radio yang dipilih.
     *
     * @return pembayaran terpilih
     */
    private Pembayaran pembayaranTerpilih() {
        if (radioBank.isSelected()) {
            return new Bank();
        }
        if (radioCod.isSelected()) {
            return new COD();
        }
        return new QRIS();
    }

    /** Memperbarui teks instruksi mengikuti metode terpilih. */
    private void perbaruiInstruksi() {
        Pembayaran pembayaran = pembayaranTerpilih();
        txtInstruksi.setText(pembayaran.getInstruksi(keranjang.hitungTotal()));
    }
}
