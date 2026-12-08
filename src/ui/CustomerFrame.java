package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import model.Barang;
import model.Customer;
import model.Keranjang;
import model.KeranjangItem;
import model.Transaksi;
import model.exception.DataTidakDitemukanException;
import model.exception.StokTidakCukupException;

/**
 * Jendela utama pelanggan: katalog, keranjang, checkout, dan riwayat.
 *
 * <p>Pelanggan melihat katalog 14 produk, memasukkan barang ke keranjang,
 * mengubah jumlah atau menghapus item, lalu checkout dengan QRIS, Bank, atau
 * COD. Pesanan masuk sebagai transaksi PENDING; setelah admin menerimanya,
 * invoice muncul di riwayat belanja.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class CustomerFrame extends JFrame {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

    /** Keadaan bersama aplikasi. */
    private final Konteks konteks;

    /** Pelanggan yang sedang login. */
    private final Customer customer;

    /** Keranjang belanja pelanggan ini. */
    private final Keranjang keranjang = new Keranjang();

    /** Panel grid katalog (dibangun ulang saat stok berubah). */
    private final JPanel panelKatalog = new JPanel(new GridLayout(0, 3, 16, 16));

    /** Model tabel keranjang. */
    private final DefaultTableModel modelKeranjang = new DefaultTableModel(
            new String[]{"Barang", "Qty", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    /** Tabel keranjang. */
    private final JTable tabelKeranjang = new JTable(modelKeranjang);

    /** Judul panel keranjang (memuat jumlah barang). */
    private final JLabel lblJudulKeranjang = Tema.label("Keranjang", Tema.FONT_JUDUL_KECIL, Tema.PLUM);

    /** Label total keranjang. */
    private final JLabel lblTotal = Tema.label("Rp0", Tema.FONT_SUBJUDUL, Tema.PLUM);

    /** Label status di bawah keranjang. */
    private final JLabel lblStatus = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_REDUP);

    /**
     * Membuat jendela pelanggan.
     *
     * @param konteks  keadaan bersama aplikasi
     * @param customer pelanggan yang login
     */
    public CustomerFrame(Konteks konteks, Customer customer) {
        super("Mykomos — Katalog");
        if (Tema.gambarLogo() != null) {
            setIconImage(Tema.gambarLogo());
        }
        this.konteks = konteks;
        this.customer = customer;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.IVORY);
        add(panelHeader(), BorderLayout.NORTH);
        add(panelKatalogGulir(), BorderLayout.CENTER);
        add(panelKeranjang(), BorderLayout.EAST);
        segarkanKatalog();
        segarkanKeranjang();
    }

    /**
     * Header merek, sapaan pelanggan, riwayat, dan logout.
     *
     * @return panel header
     */
    private JPanel panelHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.PLUM);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        kiri.setBackground(Tema.PLUM);
        if (Tema.logo(52) != null) {
            kiri.add(new JLabel(Tema.logo(52)));
        }
        kiri.add(Tema.label("Mykomos", Tema.FONT_JUDUL, Tema.IVORY));
        kiri.add(Tema.label("Katalog parfum", Tema.FONT_BODY, Tema.EMAS_TERANG));
        panel.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        kanan.setBackground(Tema.PLUM);
        kanan.add(Tema.label("Halo, " + customer.getNama(), Tema.FONT_BODY, Tema.IVORY));
        JButton tombolRiwayat = Tema.tombolSekunder("Riwayat belanja");
        tombolRiwayat.addActionListener(e -> tampilkanRiwayat());
        JButton tombolLogout = Tema.tombolSekunder("Logout");
        tombolLogout.addActionListener(e -> {
            if (!keranjang.isEmpty()) {
                int jawab = JOptionPane.showConfirmDialog(this,
                        "Keranjang masih berisi " + keranjang.getTotalQty()
                                + " barang dan akan dikosongkan. Logout tetap?",
                        "Logout", JOptionPane.YES_NO_OPTION);
                if (jawab != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            konteks.logout();
            dispose();
            new LoginFrame(konteks).setVisible(true);
        });
        kanan.add(tombolRiwayat);
        kanan.add(tombolLogout);
        panel.add(kanan, BorderLayout.EAST);
        return panel;
    }

    /**
     * Area katalog: judul bagian dan grid kartu yang dapat digulir.
     *
     * @return panel katalog
     */
    private JPanel panelKatalogGulir() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Tema.IVORY);
        JPanel kepala = new JPanel(new BorderLayout(0, 2));
        kepala.setBackground(Tema.IVORY);
        kepala.setBorder(BorderFactory.createEmptyBorder(18, 20, 4, 20));
        kepala.add(Tema.label("Katalog", Tema.FONT_JUDUL, Tema.PLUM), BorderLayout.NORTH);
        kepala.add(Tema.label("Parfum dan printilan racik Mykomos — pilih, atur jumlah, lalu Tambah.",
                Tema.FONT_BODY, Tema.TEKS_REDUP), BorderLayout.CENTER);
        panel.add(kepala, BorderLayout.NORTH);

        panelKatalog.setBackground(Tema.IVORY);
        panelKatalog.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 8));
        JScrollPane gulir = new JScrollPane(panelKatalog);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(Tema.IVORY);
        gulir.getVerticalScrollBar().setUnitIncrement(24);
        panel.add(gulir, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Panel keranjang di sisi kanan.
     *
     * @return panel keranjang
     */
    private JPanel panelKeranjang() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Tema.KARTU);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(20, 18, 20, 18)));
        panel.setPreferredSize(new Dimension(352, 0));

        JPanel kepala = new JPanel(new BorderLayout(0, 2));
        kepala.setBackground(Tema.KARTU);
        kepala.add(lblJudulKeranjang, BorderLayout.NORTH);
        kepala.add(Tema.label("Pilih baris untuk ubah qty atau hapus.",
                Tema.FONT_KECIL, Tema.TEKS_REDUP), BorderLayout.CENTER);
        panel.add(kepala, BorderLayout.NORTH);

        Tema.gayaTabel(tabelKeranjang);
        tabelKeranjang.getColumnModel().getColumn(1)
                .setCellRenderer(Tema.rendererRata(SwingConstants.CENTER));
        tabelKeranjang.getColumnModel().getColumn(2)
                .setCellRenderer(Tema.rendererRata(SwingConstants.RIGHT));
        tabelKeranjang.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabelKeranjang.getColumnModel().getColumn(1).setPreferredWidth(52);
        tabelKeranjang.getColumnModel().getColumn(2).setPreferredWidth(104);
        JScrollPane gulir = new JScrollPane(tabelKeranjang);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS, 1));
        gulir.getViewport().setBackground(Tema.KARTU);
        panel.add(gulir, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(0, 10));
        bawah.setBackground(Tema.KARTU);

        JPanel tombolItem = new JPanel(new GridLayout(1, 3, 8, 0));
        tombolItem.setBackground(Tema.KARTU);
        JButton tombolKurang = Tema.tombolSekunder("- Qty");
        tombolKurang.addActionListener(e -> ubahQtyTerpilih(-1));
        JButton tombolTambahQty = Tema.tombolSekunder("+ Qty");
        tombolTambahQty.addActionListener(e -> ubahQtyTerpilih(1));
        JButton tombolHapus = Tema.tombolSekunder("Hapus");
        tombolHapus.addActionListener(e -> hapusTerpilih());
        tombolItem.add(tombolKurang);
        tombolItem.add(tombolTambahQty);
        tombolItem.add(tombolHapus);
        bawah.add(tombolItem, BorderLayout.NORTH);

        JPanel ringkas = new JPanel(new BorderLayout(0, 8));
        ringkas.setBackground(Tema.KARTU);
        ringkas.add(new JSeparator(), BorderLayout.NORTH);
        JPanel barisTotal = new JPanel(new BorderLayout());
        barisTotal.setBackground(Tema.KARTU);
        barisTotal.add(Tema.label("Total", Tema.FONT_SUBJUDUL, Tema.PLUM), BorderLayout.WEST);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        barisTotal.add(lblTotal, BorderLayout.EAST);
        ringkas.add(barisTotal, BorderLayout.CENTER);
        JPanel aksiCheckout = new JPanel(new BorderLayout(0, 8));
        aksiCheckout.setBackground(Tema.KARTU);
        JButton tombolCheckout = Tema.tombolUtama("Checkout");
        tombolCheckout.addActionListener(e -> mulaiCheckout());
        aksiCheckout.add(tombolCheckout, BorderLayout.CENTER);
        aksiCheckout.add(lblStatus, BorderLayout.SOUTH);
        ringkas.add(aksiCheckout, BorderLayout.SOUTH);
        bawah.add(ringkas, BorderLayout.SOUTH);

        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    /** Membangun ulang kartu katalog dari data terbaru (stok terkini). */
    private void segarkanKatalog() {
        panelKatalog.removeAll();
        for (Barang barang : konteks.getKatalog().getSemua()) {
            panelKatalog.add(new KartuBarang(barang, this::tambahKeKeranjang));
        }
        panelKatalog.revalidate();
        panelKatalog.repaint();
    }

    /**
     * Menambahkan barang ke keranjang.
     *
     * @param barang barang yang ditambahkan
     * @param qty    jumlah
     */
    private void tambahKeKeranjang(Barang barang, int qty) {
        try {
            keranjang.tambahBarang(barang, qty);
            lblStatus.setForeground(Tema.HIJAU);
            lblStatus.setText(barang.getNama() + " masuk keranjang.");
            segarkanKeranjang();
        } catch (StokTidakCukupException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Stok tidak cukup", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Menyegarkan isi tabel dan total keranjang. */
    private void segarkanKeranjang() {
        modelKeranjang.setRowCount(0);
        for (KeranjangItem item : keranjang.getItems()) {
            modelKeranjang.addRow(new Object[]{
                    item.getBarang().getNama(), item.getQty(), Tema.rupiah(item.getSubtotal())});
        }
        lblTotal.setText(Tema.rupiah(keranjang.hitungTotal()));
        lblJudulKeranjang.setText(keranjang.isEmpty()
                ? "Keranjang"
                : "Keranjang (" + keranjang.getTotalQty() + ")");
        if (keranjang.isEmpty()) {
            lblStatus.setForeground(Tema.TEKS_REDUP);
            lblStatus.setText("Keranjang kosong — pilih produk dari katalog.");
        }
    }

    /**
     * Mengubah jumlah item terpilih pada tabel keranjang.
     *
     * @param delta perubahan jumlah (+1 atau -1)
     */
    private void ubahQtyTerpilih(int delta) {
        KeranjangItem item = itemTerpilih();
        if (item == null) {
            return;
        }
        int qtyBaru = item.getQty() + delta;
        try {
            if (qtyBaru <= 0) {
                keranjang.hapus(item.getBarang().getId());
            } else {
                keranjang.ubahQty(item.getBarang().getId(), qtyBaru);
            }
            segarkanKeranjang();
        } catch (DataTidakDitemukanException | StokTidakCukupException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Keranjang", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Menghapus item terpilih dari keranjang. */
    private void hapusTerpilih() {
        KeranjangItem item = itemTerpilih();
        if (item == null) {
            return;
        }
        try {
            keranjang.hapus(item.getBarang().getId());
            segarkanKeranjang();
        } catch (DataTidakDitemukanException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Keranjang", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Mengambil item keranjang yang sedang dipilih pada tabel.
     *
     * @return item terpilih, atau {@code null} bila tidak ada pilihan
     */
    private KeranjangItem itemTerpilih() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0 || baris >= keranjang.getItems().size()) {
            lblStatus.setForeground(Tema.TEKS_REDUP);
            lblStatus.setText("Pilih item di keranjang dulu.");
            return null;
        }
        return keranjang.getItems().get(baris);
    }

    /** Membuka dialog checkout bila keranjang tidak kosong. */
    private void mulaiCheckout() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong.",
                    "Checkout", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        CheckoutDialog dialog = new CheckoutDialog(this, keranjang, pembayaran -> {
            try {
                Transaksi transaksi = konteks.checkout(customer, keranjang, pembayaran);
                segarkanKeranjang();
                lblStatus.setForeground(Tema.HIJAU);
                lblStatus.setText("Pesanan " + transaksi.getId() + " dibuat.");
                JOptionPane.showMessageDialog(this,
                        "Pesanan " + transaksi.getId() + " berhasil dibuat dengan "
                                + pembayaran.getNama() + ".\n"
                                + "Status: PENDING — invoice terbit setelah admin menerima pesanan.",
                        "Pesanan dibuat", JOptionPane.INFORMATION_MESSAGE);
            } catch (StokTidakCukupException | IllegalArgumentException ex) {
                // Keranjang tidak dikosongkan agar pelanggan bisa menyesuaikan.
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Checkout gagal", JOptionPane.WARNING_MESSAGE);
            }
        });
        dialog.setVisible(true);
    }

    /** Menampilkan riwayat transaksi pelanggan; tiap baris bisa dibuka invoice-nya. */
    private void tampilkanRiwayat() {
        if (konteks.getTransaksiCustomer(customer.getUsername()).isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada riwayat belanja.",
                    "Riwayat belanja", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new RiwayatDialog(this, konteks, customer).setVisible(true);
    }
}
