package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import model.Invoice;
import model.KeranjangItem;
import model.Transaksi;

/**
 * Dialog invoice satu transaksi, dipakai sisi pembeli dan sisi penjual.
 *
 * <p>Untuk transaksi yang sudah diterima admin, invoice resmi yang terbit
 * ditampilkan. Untuk transaksi yang masih PENDING, rincian pesanan yang
 * sama ditampilkan dengan status PENDING yang jelas dan catatan bahwa
 * invoice resmi terbit setelah admin menerima pesanan — jadi pembeli dan
 * admin selalu melihat rincian yang identik untuk transaksi yang sama.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.1
 */
public class InvoiceDialog extends JDialog {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

    /** Format waktu transaksi pada invoice. */
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    /**
     * Membuat dialog invoice dari invoice yang sudah terbit.
     *
     * @param pemilik jendela pemilik dialog
     * @param invoice invoice yang ditampilkan
     */
    public InvoiceDialog(Frame pemilik, Invoice invoice) {
        this(pemilik, null, invoice);
    }

    /**
     * Membuat dialog invoice untuk sebuah transaksi.
     *
     * @param pemilik   jendela pemilik dialog
     * @param transaksi transaksi yang ditampilkan rincian/invoice-nya
     * @param invoice   invoice terbit untuk transaksi itu, atau {@code null}
     *                  bila transaksi masih PENDING
     */
    public InvoiceDialog(Frame pemilik, Transaksi transaksi, Invoice invoice) {
        super(pemilik, judul(transaksi, invoice), true);
        setSize(520, 640);
        setLocationRelativeTo(pemilik);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.IVORY);
        add(panelKepala(transaksi, invoice), BorderLayout.NORTH);
        add(panelIsi(transaksi, invoice), BorderLayout.CENTER);
        add(panelTombol(), BorderLayout.SOUTH);
    }

    /**
     * Judul dialog mengikuti ketersediaan invoice resmi.
     *
     * @param transaksi transaksi (boleh {@code null})
     * @param invoice   invoice terbit (boleh {@code null})
     * @return judul dialog
     */
    private static String judul(Transaksi transaksi, Invoice invoice) {
        if (invoice != null) {
            return "Invoice " + invoice.getId() + " — Mykomos";
        }
        return "Pesanan " + (transaksi == null ? "" : transaksi.getId()) + " — Mykomos";
    }

    /**
     * Kepala plum berisi merek, judul invoice, dan lencana status.
     *
     * @param transaksi transaksi (boleh {@code null})
     * @param invoice   invoice terbit (boleh {@code null})
     * @return panel kepala
     */
    private JPanel panelKepala(Transaksi transaksi, Invoice invoice) {
        boolean diterima = invoice != null || (transaksi != null && transaksi.isDiterima());
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(Tema.PLUM);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JPanel kiri = new JPanel(new GridBagLayout());
        kiri.setBackground(Tema.PLUM);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        kiri.add(Tema.label("M Y K O M O S", Tema.FONT_KECIL, Tema.EMAS_TERANG), c);
        c.gridy = 1;
        c.insets = new Insets(2, 0, 0, 0);
        kiri.add(Tema.label(invoice != null ? "Invoice" : "Rincian pesanan",
                Tema.FONT_JUDUL, Tema.IVORY), c);
        panel.add(kiri, BorderLayout.WEST);

        JLabel lencana = Tema.label(diterima ? "  DITERIMA  " : "  PENDING  ",
                Tema.FONT_BODY_TEBAL, Tema.IVORY);
        lencana.setOpaque(true);
        lencana.setBackground(diterima ? Tema.HIJAU : Tema.EMAS);
        lencana.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        lencana.setVerticalAlignment(SwingConstants.CENTER);
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Tema.PLUM);
        kanan.add(lencana);
        panel.add(kanan, BorderLayout.EAST);
        return panel;
    }

    /**
     * Isi invoice: meta transaksi, daftar item, total, dan catatan status.
     *
     * @param transaksi transaksi (boleh {@code null})
     * @param invoice   invoice terbit (boleh {@code null})
     * @return panel isi yang dapat digulir
     */
    private JScrollPane panelIsi(Transaksi transaksi, Invoice invoice) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tema.KARTU);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 0, 3, 0);
        int baris = 0;

        String idInvoice = invoice != null ? invoice.getId() : "— (belum terbit)";
        String idTransaksi = invoice != null ? invoice.getIdTransaksi()
                : transaksi != null ? transaksi.getId() : "-";
        String customer = invoice != null
                ? invoice.getNamaCustomer() + " (" + invoice.getUsernameCustomer() + ")"
                : transaksi.getCustomer().getNama() + " (" + transaksi.getCustomer().getUsername() + ")";
        String waktu = transaksi != null
                ? transaksi.getWaktu().format(FORMAT_WAKTU) + " WIB"
                : invoice.getWaktu();
        String pembayaran = invoice != null ? invoice.getPembayaran().getNama()
                : transaksi.getPembayaran().getNama();

        baris = barisMeta(panel, c, baris, "Invoice", idInvoice);
        baris = barisMeta(panel, c, baris, "Transaksi", idTransaksi);
        baris = barisMeta(panel, c, baris, "Customer", customer);
        baris = barisMeta(panel, c, baris, "Waktu", waktu);
        baris = barisMeta(panel, c, baris, "Pembayaran", pembayaran);

        c.gridy = baris++;
        c.insets = new Insets(14, 0, 10, 0);
        panel.add(new JSeparator(), c);
        c.insets = new Insets(3, 0, 3, 0);

        c.gridy = baris++;
        panel.add(barisItem("Barang", "Qty", "Subtotal", true), c);
        java.util.List<KeranjangItem> items = invoice != null ? invoice.getItems() : transaksi.getItems();
        for (KeranjangItem item : items) {
            c.gridy = baris++;
            panel.add(barisItem(
                    item.getBarang().getNama() + "  ·  " + Tema.rupiah(item.getBarang().getHarga()),
                    "x" + item.getQty(),
                    Tema.rupiah(item.getSubtotal()), false), c);
        }

        c.gridy = baris++;
        c.insets = new Insets(10, 0, 10, 0);
        panel.add(new JSeparator(), c);
        c.insets = new Insets(3, 0, 3, 0);

        int total = invoice != null ? invoice.getTotal() : transaksi.getTotal();
        c.gridy = baris++;
        JPanel barisTotal = new JPanel(new BorderLayout());
        barisTotal.setBackground(Tema.KARTU);
        barisTotal.add(Tema.label("TOTAL", Tema.FONT_SUBJUDUL, Tema.PLUM), BorderLayout.WEST);
        JLabel lblTotal = Tema.label(Tema.rupiah(total), Tema.FONT_SUBJUDUL, Tema.PLUM);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        barisTotal.add(lblTotal, BorderLayout.EAST);
        panel.add(barisTotal, c);

        if (invoice == null) {
            c.gridy = baris++;
            c.insets = new Insets(16, 0, 0, 0);
            JLabel catatan = Tema.label(
                    "<html><body style='width:380px'>Pesanan masih <b>PENDING</b>. "
                            + "Invoice resmi terbit setelah admin menerima pesanan ini.</body></html>",
                    Tema.FONT_BODY, Tema.TEKS_REDUP);
            // Lebar eksplisit: preferred width label HTML Swing bisa
            // selebar teks tanpa wrap dan menggeser isi invoice keluar.
            catatan.setPreferredSize(new Dimension(420, 54));
            catatan.setMaximumSize(new Dimension(420, 54));
            catatan.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Tema.EMAS, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)));
            panel.add(catatan, c);
        }

        JScrollPane gulir = new JScrollPane(panel);
        gulir.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        gulir.getViewport().setBackground(Tema.IVORY);
        gulir.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.getVerticalScrollBar().setUnitIncrement(20);
        return gulir;
    }

    /**
     * Menambah satu baris meta (label kiri, nilai kanan) ke panel.
     *
     * @param panel panel tujuan
     * @param c     constraint grid yang dipakai
     * @param baris indeks baris saat ini
     * @param label label meta
     * @param nilai nilai meta
     * @return indeks baris berikutnya
     */
    private int barisMeta(JPanel panel, GridBagConstraints c, int baris, String label, String nilai) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setBackground(Tema.KARTU);
        p.add(Tema.label(label, Tema.FONT_BODY, Tema.TEKS_REDUP), BorderLayout.WEST);
        JLabel lblNilai = Tema.label(nilai, Tema.FONT_BODY_TEBAL, Tema.TEKS);
        lblNilai.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(lblNilai, BorderLayout.EAST);
        c.gridy = baris;
        panel.add(p, c);
        return baris + 1;
    }

    /**
     * Membuat satu baris item invoice (nama+harga satuan, qty, subtotal).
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
        p.setPreferredSize(new Dimension(0, kepala ? 24 : 28));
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
     * Panel tombol tutup.
     *
     * @return panel tombol
     */
    private JPanel panelTombol() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.IVORY);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));
        JButton tombolTutup = Tema.tombolUtama("Tutup");
        tombolTutup.addActionListener(e -> dispose());
        panel.add(tombolTutup, BorderLayout.CENTER);
        return panel;
    }
}
