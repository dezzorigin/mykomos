package ui;

import java.awt.BorderLayout;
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
import javax.swing.JTextArea;

import model.Bank;
import model.COD;
import model.Keranjang;
import model.KeranjangItem;
import model.Pembayaran;
import model.QRIS;

/**
 * Dialog checkout: ringkasan belanja dan pilihan metode pembayaran.
 *
 * <p>Tiga metode pembayaran dari model ditawarkan sebagai pilihan radio —
 * {@link QRIS}, {@link Bank}, dan {@link COD} — dan instruksi pembayarannya
 * diambil langsung dari objek pembayaran terpilih (polymorphism). Konfirmasi
 * meneruskan pembayaran terpilih ke pemanggil untuk dibuatkan transaksi.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class CheckoutDialog extends JDialog {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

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
    private final JTextArea txtInstruksi = new JTextArea(4, 36);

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
        setSize(520, 560);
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
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tema.IVORY);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);

        c.gridy = 0;
        panel.add(Tema.label("Ringkasan belanja", Tema.FONT_JUDUL, Tema.PLUM), c);

        c.gridy = 1;
        JTextArea txtRingkasan = new JTextArea(ringkasanItem());
        txtRingkasan.setFont(Tema.FONT_MONO);
        txtRingkasan.setEditable(false);
        txtRingkasan.setBackground(Tema.KARTU);
        txtRingkasan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        panel.add(new JScrollPane(txtRingkasan), c);

        c.gridy = 2;
        JLabel lblTotal = Tema.label("Total: " + Tema.rupiah(keranjang.hitungTotal()),
                Tema.FONT_SUBJUDUL, Tema.PLUM);
        panel.add(lblTotal, c);

        c.gridy = 3;
        c.insets = new Insets(16, 0, 4, 0);
        panel.add(Tema.label("Metode pembayaran", Tema.FONT_BODY_TEBAL, Tema.TEKS), c);

        ButtonGroup grup = new ButtonGroup();
        grup.add(radioQris);
        grup.add(radioBank);
        grup.add(radioCod);
        for (JRadioButton radio : new JRadioButton[]{radioQris, radioBank, radioCod}) {
            radio.setFont(Tema.FONT_BODY);
            radio.setBackground(Tema.IVORY);
            radio.setForeground(Tema.TEKS);
            radio.addActionListener(e -> perbaruiInstruksi());
        }
        c.gridy = 4;
        c.insets = new Insets(2, 0, 2, 0);
        panel.add(radioQris, c);
        c.gridy = 5;
        panel.add(radioBank, c);
        c.gridy = 6;
        panel.add(radioCod, c);

        c.gridy = 7;
        c.insets = new Insets(12, 0, 4, 0);
        txtInstruksi.setFont(Tema.FONT_BODY);
        txtInstruksi.setEditable(false);
        txtInstruksi.setLineWrap(true);
        txtInstruksi.setWrapStyleWord(true);
        txtInstruksi.setBackground(Tema.KARTU);
        txtInstruksi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.EMAS, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        panel.add(txtInstruksi, c);
        return panel;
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

    /**
     * Menyusun ringkasan item keranjang sebagai teks monospace.
     *
     * @return teks ringkasan item
     */
    private String ringkasanItem() {
        StringBuilder sb = new StringBuilder();
        for (KeranjangItem item : keranjang.getItems()) {
            sb.append(String.format("%-26s x%-3d %s%n",
                    item.getBarang().getNama(), item.getQty(), Tema.rupiah(item.getSubtotal())));
        }
        return sb.toString().trim();
    }
}
