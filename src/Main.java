import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import ui.Konteks;
import ui.LoginFrame;

/**
 * Titik masuk aplikasi Mykomos.
 *
 * <p>Memuat katalog dari {@code data/barang.csv} melalui {@link Konteks},
 * lalu membuka jendela login. Jalankan dari folder akar proyek agar path
 * data dan foto produk terbaca:</p>
 *
 * <pre>
 * javac -d out $(find src -name "*.java")
 * java -cp out Main
 * </pre>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class Main {

    /** Kelas titik masuk; tidak untuk diinstansiasi. */
    private Main() {
    }

    /**
     * Menjalankan aplikasi Mykomos.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception abaikan) {
                // Tetap jalan dengan tampilan bawaan Swing.
            }
            try {
                Konteks konteks = new Konteks();
                new LoginFrame(konteks).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Gagal memuat data katalog.\n" + e.getMessage()
                                + "\n\nPastikan aplikasi dijalankan dari folder akar proyek"
                                + " (yang berisi folder data/).",
                        "Mykomos", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
