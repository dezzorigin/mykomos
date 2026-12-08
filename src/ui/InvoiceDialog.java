package ui;

import java.awt.BorderLayout;
import java.awt.Frame;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import model.Invoice;

/**
 * Dialog yang menampilkan invoice transaksi yang sudah diterima admin.
 *
 * <p>Isi invoice diambil dari {@link Invoice#toDisplayText()} milik model,
 * sehingga tampilan dan data selalu sinkron.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class InvoiceDialog extends JDialog {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

    /**
     * Membuat dialog invoice.
     *
     * @param pemilik jendela pemilik dialog
     * @param invoice invoice yang ditampilkan
     */
    public InvoiceDialog(Frame pemilik, Invoice invoice) {
        super(pemilik, "Invoice " + invoice.getId() + " — Mykomos", true);
        setSize(480, 520);
        setLocationRelativeTo(pemilik);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.IVORY);

        JTextArea txtInvoice = new JTextArea(invoice.toDisplayText());
        txtInvoice.setFont(Tema.FONT_MONO);
        txtInvoice.setEditable(false);
        txtInvoice.setBackground(Tema.KARTU);
        txtInvoice.setForeground(Tema.TEKS);
        txtInvoice.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JScrollPane gulir = new JScrollPane(txtInvoice);
        gulir.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(20, 24, 8, 24),
                BorderFactory.createLineBorder(Tema.GARIS, 1)));
        add(gulir, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new BorderLayout());
        panelTombol.setBackground(Tema.IVORY);
        panelTombol.setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));
        JButton tombolTutup = Tema.tombolUtama("Tutup");
        tombolTutup.addActionListener(e -> dispose());
        panelTombol.add(tombolTutup, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);
    }
}
