package ui;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import model.Customer;
import model.Transaksi;

/**
 * Dialog riwayat belanja pelanggan.
 *
 * <p>Setiap transaksi ditampilkan sebagai satu baris tabel; memilih baris
 * lalu menekan "Lihat invoice" (atau klik ganda barisnya) membuka
 * {@link InvoiceDialog} untuk transaksi itu sendiri — invoice resmi bila
 * sudah diterima admin, atau rincian berstatus PENDING bila belum.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class RiwayatDialog extends JDialog {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

    /** Format waktu transaksi pada tabel riwayat. */
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    /** Keadaan bersama aplikasi. */
    private final Konteks konteks;

    /** Transaksi pelanggan, urut seperti pada tabel. */
    private final List<Transaksi> daftarTransaksi;

    /** Tabel riwayat transaksi. */
    private final JTable tabel;

    /**
     * Membuat dialog riwayat belanja pelanggan.
     *
     * @param pemilik  jendela pemilik dialog
     * @param konteks  keadaan bersama aplikasi
     * @param customer pelanggan pemilik riwayat
     */
    public RiwayatDialog(Frame pemilik, Konteks konteks, Customer customer) {
        super(pemilik, "Riwayat belanja — Mykomos", true);
        this.konteks = konteks;
        this.daftarTransaksi = konteks.getTransaksiCustomer(customer.getUsername());
        setSize(760, 480);
        setLocationRelativeTo(pemilik);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.IVORY);

        JPanel kepala = new JPanel(new BorderLayout(0, 4));
        kepala.setBackground(Tema.IVORY);
        kepala.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        kepala.add(Tema.label("Riwayat belanja", Tema.FONT_JUDUL, Tema.PLUM), BorderLayout.NORTH);
        kepala.add(Tema.label("Klik ganda satu baris, atau pilih lalu tekan Lihat invoice, "
                + "untuk membuka invoice transaksi itu.", Tema.FONT_BODY, Tema.TEKS_REDUP),
                BorderLayout.CENTER);
        add(kepala, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Waktu", "ID Transaksi", "Pembayaran", "Total", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        for (Transaksi t : daftarTransaksi) {
            model.addRow(new Object[]{
                    t.getWaktu().format(FORMAT_WAKTU), t.getId(),
                    t.getPembayaran().getNama(), Tema.rupiah(t.getTotal()), t.getStatus()});
        }
        tabel = new JTable(model);
        Tema.gayaTabel(tabel);
        tabel.getColumnModel().getColumn(3).setCellRenderer(Tema.rendererRata(SwingConstants.RIGHT));
        tabel.getColumnModel().getColumn(4).setCellRenderer(Tema.rendererStatus());
        tabel.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(240);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(110);
        if (!daftarTransaksi.isEmpty()) {
            tabel.setRowSelectionInterval(daftarTransaksi.size() - 1, daftarTransaksi.size() - 1);
        }
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    bukaInvoiceTerpilih();
                }
            }
        });
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 24, 8, 24),
                BorderFactory.createLineBorder(Tema.GARIS, 1)));
        gulir.getViewport().setBackground(Tema.KARTU);
        add(gulir, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new BorderLayout(12, 0));
        tombol.setBackground(Tema.IVORY);
        tombol.setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));
        JButton tombolTutup = Tema.tombolSekunder("Tutup");
        tombolTutup.addActionListener(e -> dispose());
        JButton tombolInvoice = Tema.tombolUtama("Lihat invoice");
        tombolInvoice.addActionListener(e -> bukaInvoiceTerpilih());
        tombol.add(tombolTutup, BorderLayout.WEST);
        tombol.add(tombolInvoice, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
    }

    /** Membuka invoice transaksi yang dipilih pada tabel riwayat. */
    private void bukaInvoiceTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= daftarTransaksi.size()) {
            return;
        }
        Transaksi transaksi = daftarTransaksi.get(baris);
        new InvoiceDialog((Frame) getOwner(), transaksi, konteks.invoiceUntuk(transaksi))
                .setVisible(true);
    }
}
