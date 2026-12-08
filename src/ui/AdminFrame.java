package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import model.Admin;
import model.Barang;
import model.Invoice;
import model.Transaksi;
import model.exception.DataTidakDitemukanException;
import model.exception.StokTidakCukupException;

/**
 * Jendela utama admin: kelola barang dan terima transaksi pelanggan.
 *
 * <p>Tab Barang menyediakan tambah, edit, dan hapus produk. Tab Transaksi
 * menampilkan pesanan masuk; menerima transaksi mengurangi stok dan
 * menerbitkan invoice melalui {@link Konteks#terimaTransaksi(Transaksi)}.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class AdminFrame extends JFrame {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

    /** Keadaan bersama aplikasi. */
    private final Konteks konteks;

    /** Model tabel barang. */
    private final DefaultTableModel modelBarang = new DefaultTableModel(
            new String[]{"ID", "Nama", "Kategori", "Notes", "Harga", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    /** Tabel barang. */
    private final JTable tabelBarang = new JTable(modelBarang);

    /** Model tabel transaksi. */
    private final DefaultTableModel modelTransaksi = new DefaultTableModel(
            new String[]{"ID Transaksi", "Pelanggan", "Pembayaran", "Total", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    /** Tabel transaksi. */
    private final JTable tabelTransaksi = new JTable(modelTransaksi);

    /**
     * Membuat jendela admin.
     *
     * @param konteks keadaan bersama aplikasi
     * @param admin   admin yang login
     */
    public AdminFrame(Konteks konteks, Admin admin) {
        super("Mykomos — Admin");
        if (Tema.gambarLogo() != null) {
            setIconImage(Tema.gambarLogo());
        }
        this.konteks = konteks;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.IVORY);
        add(panelHeader(admin), BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(Tema.FONT_BODY_TEBAL);
        tab.setBackground(Tema.IVORY);
        tab.setForeground(Tema.PLUM);
        tab.addTab("Barang", panelBarang());
        tab.addTab("Transaksi masuk", panelTransaksi());
        add(tab, BorderLayout.CENTER);

        segarkanBarang();
        segarkanTransaksi();
    }

    /**
     * Header merek dan logout.
     *
     * @param admin admin yang login
     * @return panel header
     */
    private JPanel panelHeader(Admin admin) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.PLUM);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        kiri.setBackground(Tema.PLUM);
        if (Tema.logo(40) != null) {
            kiri.add(new JLabel(Tema.logo(40)));
        }
        kiri.add(Tema.label("Mykomos", Tema.FONT_JUDUL, Tema.IVORY));
        kiri.add(Tema.label("Panel admin", Tema.FONT_BODY, Tema.EMAS_TERANG));
        panel.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        kanan.setBackground(Tema.PLUM);
        kanan.add(Tema.label(admin.getNama(), Tema.FONT_BODY, Tema.IVORY));
        JButton tombolLogout = Tema.tombolSekunder("Logout");
        tombolLogout.addActionListener(e -> {
            konteks.logout();
            dispose();
            new LoginFrame(konteks).setVisible(true);
        });
        kanan.add(tombolLogout);
        panel.add(kanan, BorderLayout.EAST);
        return panel;
    }

    /**
     * Tab kelola barang.
     *
     * @return panel tab barang
     */
    private JPanel panelBarang() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Tema.IVORY);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JPanel kepala = new JPanel(new BorderLayout(0, 2));
        kepala.setBackground(Tema.IVORY);
        kepala.add(Tema.label("Kelola barang", Tema.FONT_JUDUL_KECIL, Tema.PLUM), BorderLayout.NORTH);
        kepala.add(Tema.label("Tambah, edit, atau hapus produk katalog. Perubahan tersimpan ke file data.",
                Tema.FONT_BODY, Tema.TEKS_REDUP), BorderLayout.CENTER);
        panel.add(kepala, BorderLayout.NORTH);
        Tema.gayaTabel(tabelBarang);
        tabelBarang.getColumnModel().getColumn(4)
                .setCellRenderer(Tema.rendererRata(SwingConstants.RIGHT));
        tabelBarang.getColumnModel().getColumn(5)
                .setCellRenderer(Tema.rendererRata(SwingConstants.CENTER));
        JScrollPane gulir = new JScrollPane(tabelBarang);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS, 1));
        gulir.getViewport().setBackground(Tema.KARTU);
        panel.add(gulir, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.setBackground(Tema.IVORY);
        JButton tombolTambah = Tema.tombolUtama("Tambah barang");
        tombolTambah.addActionListener(e -> formulirBarang(null));
        JButton tombolEdit = Tema.tombolSekunder("Edit terpilih");
        tombolEdit.addActionListener(e -> {
            Barang b = barangTerpilih();
            if (b != null) {
                formulirBarang(b);
            }
        });
        JButton tombolHapus = Tema.tombolSekunder("Hapus terpilih");
        tombolHapus.addActionListener(e -> hapusBarangTerpilih());
        tombol.add(tombolTambah);
        tombol.add(tombolEdit);
        tombol.add(tombolHapus);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Tab transaksi masuk.
     *
     * @return panel tab transaksi
     */
    private JPanel panelTransaksi() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Tema.IVORY);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JPanel kepala = new JPanel(new BorderLayout(0, 2));
        kepala.setBackground(Tema.IVORY);
        kepala.add(Tema.label("Transaksi masuk", Tema.FONT_JUDUL_KECIL, Tema.PLUM), BorderLayout.NORTH);
        kepala.add(Tema.label("Terima pesanan PENDING untuk mengurangi stok dan menerbitkan invoice. "
                + "Klik ganda baris untuk melihat invoice-nya.",
                Tema.FONT_BODY, Tema.TEKS_REDUP), BorderLayout.CENTER);
        panel.add(kepala, BorderLayout.NORTH);
        Tema.gayaTabel(tabelTransaksi);
        tabelTransaksi.getColumnModel().getColumn(3)
                .setCellRenderer(Tema.rendererRata(SwingConstants.RIGHT));
        tabelTransaksi.getColumnModel().getColumn(4)
                .setCellRenderer(Tema.rendererStatus());
        tabelTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    lihatInvoiceTerpilih();
                }
            }
        });
        JScrollPane gulir = new JScrollPane(tabelTransaksi);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS, 1));
        gulir.getViewport().setBackground(Tema.KARTU);
        panel.add(gulir, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.setBackground(Tema.IVORY);
        JButton tombolTerima = Tema.tombolUtama("Terima transaksi terpilih");
        tombolTerima.addActionListener(e -> terimaTerpilih());
        JButton tombolInvoice = Tema.tombolSekunder("Lihat invoice");
        tombolInvoice.addActionListener(e -> lihatInvoiceTerpilih());
        JButton tombolSegarkan = Tema.tombolSekunder("Segarkan");
        tombolSegarkan.addActionListener(e -> {
            segarkanTransaksi();
            segarkanBarang();
        });
        tombol.add(tombolTerima);
        tombol.add(tombolInvoice);
        tombol.add(tombolSegarkan);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Menyimpan katalog ke file data; kegagalan hanya diperingatkan karena
     * perubahan tetap berlaku selama aplikasi berjalan.
     */
    private void simpanKatalogDenganPeringatan() {
        try {
            konteks.simpanKatalog();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Perubahan berlaku untuk sesi ini, tetapi gagal disimpan ke file data:\n"
                            + e.getMessage(),
                    "Simpan katalog", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Menyegarkan tabel barang dari katalog. */
    private void segarkanBarang() {
        modelBarang.setRowCount(0);
        for (Barang b : konteks.getKatalog().getSemua()) {
            modelBarang.addRow(new Object[]{b.getId(), b.getNama(), b.getKategori(),
                    b.getNotes(), Tema.rupiah(b.getHarga()), b.getStok()});
        }
    }

    /** Menyegarkan tabel transaksi. */
    private void segarkanTransaksi() {
        modelTransaksi.setRowCount(0);
        for (Transaksi t : konteks.getSemuaTransaksi()) {
            modelTransaksi.addRow(new Object[]{t.getId(), t.getCustomer().getNama(),
                    t.getPembayaran().getNama(), Tema.rupiah(t.getTotal()), t.getStatus()});
        }
    }

    /**
     * Mengambil barang yang dipilih pada tabel.
     *
     * @return barang terpilih, atau {@code null}
     */
    private Barang barangTerpilih() {
        int baris = tabelBarang.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel dulu.",
                    "Barang", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        String id = (String) modelBarang.getValueAt(baris, 0);
        try {
            return konteks.getKatalog().cariById(id);
        } catch (DataTidakDitemukanException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Barang", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    /** Menghapus barang terpilih setelah konfirmasi. */
    private void hapusBarangTerpilih() {
        Barang b = barangTerpilih();
        if (b == null) {
            return;
        }
        if (konteks.adaTransaksiPendingUntuk(b.getId())) {
            JOptionPane.showMessageDialog(this,
                    b.getNama() + " masih ada di pesanan PENDING dan tidak dapat dihapus "
                            + "sebelum pesanan itu diterima admin.",
                    "Hapus barang", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus " + b.getNama() + " dari katalog?", "Hapus barang",
                JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            try {
                konteks.getKatalog().hapus(b.getId());
                simpanKatalogDenganPeringatan();
                segarkanBarang();
            } catch (DataTidakDitemukanException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Barang", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    /**
     * Membuka formulir tambah atau edit barang.
     *
     * @param barangLama barang yang diedit, atau {@code null} untuk tambah baru
     */
    private void formulirBarang(Barang barangLama) {
        boolean edit = barangLama != null;
        JDialog dialog = new JDialog(this, edit ? "Edit barang" : "Tambah barang", true);
        dialog.setSize(440, 470);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Tema.IVORY);

        JTextField txtId = new JTextField(edit ? barangLama.getId() : "", 24);
        txtId.setEditable(!edit);
        JTextField txtNama = new JTextField(edit ? barangLama.getNama() : "", 24);
        JComboBox<String> comboKategori = new JComboBox<>(new String[]{"Parfum", "Printilan"});
        if (edit) {
            comboKategori.setSelectedItem(barangLama.getKategori());
        }
        JTextField txtNotes = new JTextField(edit ? barangLama.getNotes() : "", 24);
        JTextField txtHarga = new JTextField(edit ? String.valueOf(barangLama.getHarga()) : "", 24);
        JTextField txtStok = new JTextField(edit ? String.valueOf(barangLama.getStok()) : "", 24);

        JPanel formulir = new JPanel(new GridBagLayout());
        formulir.setBackground(Tema.IVORY);
        formulir.setBorder(BorderFactory.createEmptyBorder(18, 24, 8, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        String[] label = {"ID (slug)", "Nama", "Kategori", "Notes", "Harga (Rp)", "Stok"};
        java.awt.Component[] isian = {txtId, txtNama, comboKategori, txtNotes, txtHarga, txtStok};
        int baris = 0;
        for (int i = 0; i < label.length; i++) {
            c.gridy = baris++;
            formulir.add(Tema.label(label[i], Tema.FONT_BODY_TEBAL, Tema.TEKS), c);
            c.gridy = baris++;
            formulir.add(isian[i], c);
        }
        dialog.add(formulir, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new BorderLayout(12, 0));
        tombol.setBackground(Tema.IVORY);
        tombol.setBorder(BorderFactory.createEmptyBorder(8, 24, 18, 24));
        JButton tombolBatal = Tema.tombolSekunder("Batal");
        tombolBatal.addActionListener(e -> dialog.dispose());
        JButton tombolSimpan = Tema.tombolUtama("Simpan");
        tombolSimpan.addActionListener(e -> {
            try {
                String id = txtId.getText().trim();
                String nama = txtNama.getText().trim();
                String kategori = (String) comboKategori.getSelectedItem();
                String notes = txtNotes.getText().trim();
                int harga = Integer.parseInt(txtHarga.getText().trim());
                int stok = Integer.parseInt(txtStok.getText().trim());
                if (!id.matches("[a-z0-9]+(-[a-z0-9]+)*")) {
                    throw new IllegalArgumentException(
                            "ID harus slug huruf kecil/angka/dash, contoh: bonfire-vanilla.");
                }
                if (nama.isEmpty()) {
                    throw new IllegalArgumentException("Nama barang wajib diisi.");
                }
                if (harga <= 0 || harga > 100_000_000) {
                    throw new IllegalArgumentException("Harga harus antara Rp1 dan Rp100.000.000.");
                }
                if (stok < 0 || stok > 100_000) {
                    throw new IllegalArgumentException("Stok harus antara 0 dan 100.000.");
                }
                if ("Parfum".equals(kategori) && notes.isEmpty()) {
                    throw new IllegalArgumentException("Notes wajib diisi untuk kategori Parfum.");
                }
                if (edit && harga != barangLama.getHarga()
                        && konteks.adaTransaksiPendingUntuk(id)) {
                    throw new IllegalArgumentException(
                            "Harga tidak dapat diubah selama ada pesanan PENDING untuk barang ini, "
                                    + "agar invoice konsisten dengan harga saat checkout.");
                }
                String foto = edit ? barangLama.getFoto() : "assets/produk/" + id + ".jpeg";
                Barang barang = new Barang(id, nama, kategori, notes, harga, stok, foto);
                if (edit) {
                    konteks.getKatalog().update(id, barang);
                } else {
                    konteks.getKatalog().tambah(barang);
                }
                simpanKatalogDenganPeringatan();
                segarkanBarang();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Harga dan stok harus berupa angka.",
                        "Formulir barang", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException | DataTidakDitemukanException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Formulir barang", JOptionPane.WARNING_MESSAGE);
            }
        });
        tombol.add(tombolBatal, BorderLayout.WEST);
        tombol.add(tombolSimpan, BorderLayout.CENTER);
        dialog.add(tombol, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * Mengambil transaksi yang dipilih pada tabel transaksi.
     *
     * @return transaksi terpilih, atau {@code null} bila tidak ada pilihan
     */
    private Transaksi transaksiTerpilih() {
        int baris = tabelTransaksi.getSelectedRow();
        if (baris < 0 || baris >= konteks.getSemuaTransaksi().size()) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi di tabel dulu.",
                    "Transaksi", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return konteks.getSemuaTransaksi().get(baris);
    }

    /**
     * Membuka invoice transaksi terpilih dari sisi penjual.
     *
     * <p>Transaksi yang sudah diterima menampilkan invoice resminya;
     * yang masih PENDING menampilkan rincian pesanan berstatus PENDING —
     * sama persis dengan yang dilihat pembeli di riwayatnya.</p>
     */
    private void lihatInvoiceTerpilih() {
        Transaksi transaksi = transaksiTerpilih();
        if (transaksi == null) {
            return;
        }
        new InvoiceDialog(this, transaksi, konteks.invoiceUntuk(transaksi)).setVisible(true);
    }

    /** Menerima transaksi terpilih dan menampilkan invoice-nya. */
    private void terimaTerpilih() {
        Transaksi transaksi = transaksiTerpilih();
        if (transaksi == null) {
            return;
        }
        if (transaksi.isDiterima()) {
            JOptionPane.showMessageDialog(this, "Transaksi ini sudah diterima.",
                    "Transaksi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Invoice invoice = konteks.terimaTransaksi(transaksi);
            simpanKatalogDenganPeringatan();
            segarkanTransaksi();
            segarkanBarang();
            new InvoiceDialog(this, transaksi, invoice).setVisible(true);
        } catch (StokTidakCukupException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Stok tidak cukup", JOptionPane.WARNING_MESSAGE);
        }
    }
}
