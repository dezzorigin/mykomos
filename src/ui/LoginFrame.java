package ui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import model.Admin;
import model.Akun;
import model.Customer;
import model.exception.LoginGagalException;

/**
 * Jendela login Mykomos untuk pelanggan dan admin.
 *
 * <p>Setelah login berhasil, jendela yang dibuka mengikuti peran akun:
 * {@link CustomerFrame} untuk pelanggan dan {@link AdminFrame} untuk admin.
 * Login gagal ditangani lewat {@link LoginGagalException} dari model dan
 * ditampilkan sebagai pesan di formulir.</p>
 *
 * @author Nabil Aulia Dika
 * @version 1.0
 */
public class LoginFrame extends JFrame {

    /** Versi serialisasi kelas tampilan. */
    private static final long serialVersionUID = 1L;

    /** Keadaan bersama aplikasi. */
    private final Konteks konteks;

    /** Isian username. */
    private final JTextField txtUsername = new JTextField(22);

    /** Isian password. */
    private final JPasswordField txtPassword = new JPasswordField(22);

    /** Label pesan kesalahan. */
    private final JLabel lblPesan = Tema.label(" ", Tema.FONT_BODY, Tema.MERAH);

    /**
     * Membuat jendela login.
     *
     * @param konteks keadaan bersama aplikasi
     */
    public LoginFrame(Konteks konteks) {
        super("Mykomos — Login");
        this.konteks = konteks;
        if (Tema.gambarLogo() != null) {
            setIconImage(Tema.gambarLogo());
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(panelMerek(), BorderLayout.WEST);
        add(panelFormulir(), BorderLayout.CENTER);
        getRootPane().setDefaultButton(tombolLogin);
    }

    /** Tombol login (juga tombol bawaan Enter). */
    private final JButton tombolLogin = Tema.tombolUtama("Masuk");

    /**
     * Panel merek di sisi kiri.
     *
     * @return panel merek
     */
    private JPanel panelMerek() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tema.PLUM);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 48, 40, 48));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 0, 4, 0);

        c.gridy = 0;
        if (Tema.logo(120) != null) {
            JLabel lblLogo = new JLabel(Tema.logo(120));
            c.insets = new Insets(0, 0, 18, 0);
            panel.add(lblLogo, c);
            c.insets = new Insets(4, 0, 4, 0);
            c.gridy = 1;
        }
        panel.add(Tema.label("M Y K O M O S", Tema.FONT_KECIL, Tema.EMAS_TERANG), c);
        c.gridy++;
        panel.add(Tema.label("Mykomos", Tema.FONT_MEREK, Tema.IVORY), c);
        c.gridy++;
        panel.add(Tema.label("Parfum yang tinggal lebih lama", Tema.FONT_BODY, Tema.EMAS_TERANG), c);
        c.gridy++;
        c.gridy++;
        panel.add(Tema.label("dari kesan pertama.", Tema.FONT_BODY, Tema.EMAS_TERANG), c);
        c.gridy++;
        c.insets = new Insets(28, 0, 4, 0);
        panel.add(Tema.label("8 varian parfum + printilan racik,", Tema.FONT_KECIL, Tema.IVORY), c);
        c.gridy++;
        c.insets = new Insets(2, 0, 4, 0);
        panel.add(Tema.label("dipesan dari satu katalog.", Tema.FONT_KECIL, Tema.IVORY), c);
        return panel;
    }

    /**
     * Panel formulir login di sisi kanan.
     *
     * @return panel formulir
     */
    private JPanel panelFormulir() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tema.IVORY);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 56, 40, 56));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);

        c.gridy = 0;
        panel.add(Tema.label("Selamat datang", Tema.FONT_JUDUL, Tema.PLUM), c);
        c.gridy = 1;
        panel.add(Tema.label("Masuk untuk melihat katalog dan berbelanja.", Tema.FONT_BODY, Tema.TEKS_REDUP), c);

        c.gridy = 2;
        c.insets = new Insets(22, 0, 4, 0);
        panel.add(Tema.label("Username", Tema.FONT_BODY_TEBAL, Tema.TEKS), c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 6, 0);
        txtUsername.setFont(Tema.FONT_BODY);
        panel.add(txtUsername, c);

        c.gridy = 4;
        c.insets = new Insets(10, 0, 4, 0);
        panel.add(Tema.label("Password", Tema.FONT_BODY_TEBAL, Tema.TEKS), c);
        c.gridy = 5;
        c.insets = new Insets(0, 0, 6, 0);
        txtPassword.setFont(Tema.FONT_BODY);
        panel.add(txtPassword, c);

        c.gridy = 6;
        lblPesan.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(lblPesan, c);

        c.gridy = 7;
        tombolLogin.addActionListener(e -> prosesLogin());
        panel.add(tombolLogin, c);

        c.gridy = 8;
        c.insets = new Insets(20, 0, 0, 0);
        panel.add(Tema.label("Akun demo — pelanggan: customer / customer123", Tema.FONT_KECIL, Tema.TEKS_REDUP), c);
        c.gridy = 9;
        c.insets = new Insets(2, 0, 0, 0);
        panel.add(Tema.label("Akun demo — admin: admin / admin123", Tema.FONT_KECIL, Tema.TEKS_REDUP), c);
        return panel;
    }

    /** Memproses login dan membuka jendela sesuai peran akun. */
    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        try {
            Akun akun = konteks.login(username, password);
            lblPesan.setText(" ");
            dispose();
            if (akun instanceof Admin) {
                new AdminFrame(konteks, (Admin) akun).setVisible(true);
            } else {
                new CustomerFrame(konteks, (Customer) akun).setVisible(true);
            }
        } catch (LoginGagalException e) {
            lblPesan.setText(e.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        }
    }
}
