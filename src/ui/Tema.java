package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;

/**
 * Tema visual Mykomos: ivory hangat, plum gelap, dan aksen emas.
 *
 * <p>Kelas ini menampung token warna, font, format rupiah, serta pemuat foto
 * produk. Foto produk dibaca dari path pada data barang
 * ({@code assets/produk/<slug>.png}); bila file foto belum tersedia, dibuatkan
 * placeholder elegan berisi inisial produk agar katalog tetap rapi dan foto
 * asli tinggal diletakkan di folder tersebut tanpa mengubah kode.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public final class Tema {

    /** Latar utama: ivory hangat. */
    public static final Color IVORY = new Color(0xF7, 0xF2, 0xEA);

    /** Permukaan kartu: putih gading. */
    public static final Color KARTU = new Color(0xFF, 0xFD, 0xF8);

    /** Warna utama merek: plum sangat gelap. */
    public static final Color PLUM = new Color(0x2A, 0x1B, 0x2E);

    /** Plum sekunder untuk panel dan hover. */
    public static final Color PLUM_MUDA = new Color(0x4A, 0x2F, 0x52);

    /** Aksen emas untuk harga, garis, dan tombol utama. */
    public static final Color EMAS = new Color(0xB8, 0x8A, 0x3D);

    /** Emas terang untuk teks di atas plum. */
    public static final Color EMAS_TERANG = new Color(0xD9, 0xB8, 0x7A);

    /** Teks utama. */
    public static final Color TEKS = new Color(0x2B, 0x24, 0x2E);

    /** Teks sekunder. */
    public static final Color TEKS_REDUP = new Color(0x7A, 0x70, 0x7E);

    /** Garis pembatas. */
    public static final Color GARIS = new Color(0xE3, 0xD9, 0xC8);

    /** Warna peringatan dan error. */
    public static final Color MERAH = new Color(0xA6, 0x2A, 0x2A);

    /** Warna sukses. */
    public static final Color HIJAU = new Color(0x2E, 0x6B, 0x4F);

    /** Font merek besar (serif elegan). */
    public static final Font FONT_MEREK = new Font("Serif", Font.BOLD, 46);

    /** Font judul jendela. */
    public static final Font FONT_JUDUL = new Font("Serif", Font.BOLD, 26);

    /** Font subjudul. */
    public static final Font FONT_SUBJUDUL = new Font("SansSerif", Font.BOLD, 15);

    /** Font isi. */
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);

    /** Font isi tebal. */
    public static final Font FONT_BODY_TEBAL = new Font("SansSerif", Font.BOLD, 13);

    /** Font kecil. */
    public static final Font FONT_KECIL = new Font("SansSerif", Font.PLAIN, 11);

    /** Font harga. */
    public static final Font FONT_HARGA = new Font("SansSerif", Font.BOLD, 15);

    /** Font monospace untuk invoice. */
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    private Tema() {
        // Kelas utilitas: tidak untuk diinstansiasi.
    }

    /**
     * Memformat angka menjadi rupiah, contoh {@code Rp189.000}.
     *
     * @param nilai nilai rupiah
     * @return teks rupiah terformat
     */
    public static String rupiah(int nilai) {
        NumberFormat format = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));
        return "Rp" + format.format(nilai);
    }

    /**
     * Membuat tombol utama berwarna plum dengan teks ivory.
     *
     * @param teks label tombol
     * @return tombol siap pakai
     */
    public static JButton tombolUtama(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(FONT_BODY_TEBAL);
        tombol.setBackground(PLUM);
        tombol.setForeground(IVORY);
        tombol.setFocusPainted(false);
        tombol.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        tombol.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return tombol;
    }

    /**
     * Membuat tombol sekunder bergaris emas.
     *
     * @param teks label tombol
     * @return tombol siap pakai
     */
    public static JButton tombolSekunder(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(FONT_BODY_TEBAL);
        tombol.setBackground(KARTU);
        tombol.setForeground(PLUM);
        tombol.setFocusPainted(false);
        Border garis = BorderFactory.createLineBorder(EMAS, 1);
        Border ruang = BorderFactory.createEmptyBorder(8, 16, 8, 16);
        tombol.setBorder(BorderFactory.createCompoundBorder(garis, ruang));
        tombol.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return tombol;
    }

    /**
     * Membuat label dengan font dan warna tertentu.
     *
     * @param teks  isi label
     * @param font  font label
     * @param warna warna teks
     * @return label siap pakai
     */
    public static JLabel label(String teks, Font font, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(font);
        label.setForeground(warna);
        return label;
    }

    /**
     * Memuat foto produk dan menskalakannya ke ukuran yang diminta.
     *
     * <p>Bila file foto tidak ditemukan atau gagal dibaca, dikembalikan
     * placeholder gradasi plum-emas berisi inisial nama produk.</p>
     *
     * @param pathFoto   path foto dari data barang, mis. {@code assets/produk/inception.png}
     * @param namaProduk nama produk untuk inisial placeholder
     * @param lebar      lebar gambar hasil
     * @param tinggi     tinggi gambar hasil
     * @return ikon foto atau placeholder
     */
    public static ImageIcon fotoProduk(String pathFoto, String namaProduk, int lebar, int tinggi) {
        if (pathFoto != null && !pathFoto.trim().isEmpty()) {
            File berkas = new File(pathFoto.trim());
            if (berkas.isFile()) {
                try {
                    BufferedImage asli = ImageIO.read(berkas);
                    if (asli != null) {
                        BufferedImage hasil = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_RGB);
                        Graphics2D g = hasil.createGraphics();
                        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                        // Isi penuh (crop tengah) agar kartu seragam.
                        double skala = Math.max((double) lebar / asli.getWidth(),
                                (double) tinggi / asli.getHeight());
                        int w = (int) Math.ceil(asli.getWidth() * skala);
                        int h = (int) Math.ceil(asli.getHeight() * skala);
                        g.drawImage(asli, (lebar - w) / 2, (tinggi - h) / 2, w, h, null);
                        g.dispose();
                        return new ImageIcon(hasil);
                    }
                } catch (Exception abaikan) {
                    // Jatuh ke placeholder di bawah.
                }
            }
        }
        return new ImageIcon(placeholder(namaProduk, lebar, tinggi));
    }

    /**
     * Menggambar placeholder produk: gradasi plum ke emas dengan inisial.
     *
     * @param namaProduk nama produk
     * @param lebar      lebar gambar
     * @param tinggi     tinggi gambar
     * @return gambar placeholder
     */
    private static BufferedImage placeholder(String namaProduk, int lebar, int tinggi) {
        BufferedImage gambar = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = gambar.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, PLUM, lebar, tinggi, PLUM_MUDA));
        g.fillRect(0, 0, lebar, tinggi);
        g.setColor(EMAS);
        g.drawRect(8, 8, lebar - 17, tinggi - 17);

        String inisial = inisial(namaProduk);
        g.setFont(new Font("Serif", Font.BOLD, Math.max(28, lebar / 4)));
        g.setColor(EMAS_TERANG);
        int lebarTeks = g.getFontMetrics().stringWidth(inisial);
        int tinggiTeks = g.getFontMetrics().getAscent();
        g.drawString(inisial, (lebar - lebarTeks) / 2, (tinggi + tinggiTeks) / 2 - 6);

        g.setFont(FONT_KECIL);
        g.setColor(IVORY);
        String merek = "M Y K O M O S";
        int lebarMerek = g.getFontMetrics().stringWidth(merek);
        g.drawString(merek, (lebar - lebarMerek) / 2, tinggi - 18);
        g.dispose();
        return gambar;
    }

    /**
     * Mengambil inisial dari nama produk (maksimal dua huruf).
     *
     * @param nama nama produk
     * @return inisial huruf besar
     */
    private static String inisial(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return "M";
        }
        String[] kata = nama.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String k : kata) {
            if (!k.isEmpty() && Character.isLetter(k.charAt(0)) && sb.length() < 2) {
                sb.append(Character.toUpperCase(k.charAt(0)));
            }
        }
        return sb.length() == 0 ? "M" : sb.toString();
    }
}
