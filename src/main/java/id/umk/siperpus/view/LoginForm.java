package id.umk.siperpus.view;

import id.umk.siperpus.dao.PetugasDao;
import id.umk.siperpus.model.Petugas;
import id.umk.siperpus.util.Koneksi;
import id.umk.siperpus.util.Pesan;
import id.umk.siperpus.view.komponen.Gaya;
import id.umk.siperpus.view.komponen.Ikon;
import id.umk.siperpus.view.komponen.KolomTeks;
import id.umk.siperpus.view.komponen.Tema;
import id.umk.siperpus.view.komponen.TombolBerwarna;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

public class LoginForm extends JFrame {
    private final PetugasDao petugasDao = new PetugasDao();
    private final KolomTeks txtUsername = new KolomTeks("Masukkan username...");
    private final JPasswordField txtPassword = Gaya.sandi(new JPasswordField());

    public LoginForm() {
        setTitle("SIPerpus - Login Petugas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel isi = new JPanel(new GridLayout(1, 2));
        isi.add(buatPanelKiri());
        isi.add(buatPanelKanan());
        setContentPane(isi);

        setSize(760, 440);
        setLocationRelativeTo(null);
    }

    /** Panel kiri bergradasi berisi logo dan nama aplikasi. */
    private JPanel buatPanelKiri() {
        JPanel kiri = new JPanel(new GridBagLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Tema.UTAMA_TUA, getWidth(), getHeight(), Tema.UTAMA));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(getWidth() - 170, -60, 240, 240);
                g2.fillOval(-80, getHeight() - 140, 220, 220);
                g2.dispose();
            }
        };
        JLabel logo = new JLabel(new Ikon(Ikon.Jenis.BUKU, 76, Color.WHITE));
        JLabel nama = new JLabel("SIPerpus", SwingConstants.CENTER);
        nama.setFont(Tema.font(Font.BOLD, 34));
        nama.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Sistem Informasi Perpustakaan Prodi", SwingConstants.CENTER);
        sub.setFont(Tema.font(Font.PLAIN, 14));
        sub.setForeground(new Color(222, 242, 245));
        JLabel kampus = new JLabel("Universitas Muria Kudus", SwingConstants.CENTER);
        kampus.setFont(Tema.font(Font.ITALIC, 12));
        kampus.setForeground(new Color(255, 225, 160));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(4, 10, 4, 10);
        kiri.add(logo, c);
        kiri.add(nama, c);
        kiri.add(sub, c);
        c.insets = new Insets(18, 10, 4, 10);
        kiri.add(kampus, c);
        return kiri;
    }

    /** Panel kanan berisi form login. */
    private JPanel buatPanelKanan() {
        JLabel judul = new JLabel("Masuk Petugas");
        judul.setFont(Tema.font(Font.BOLD, 24));
        judul.setForeground(Tema.UTAMA_TUA);
        JLabel petunjuk = new JLabel("Silakan login untuk mengelola perpustakaan.");
        petunjuk.setFont(Tema.font(Font.PLAIN, 12));
        petunjuk.setForeground(Tema.HINT);

        TombolBerwarna btnLogin = new TombolBerwarna("Login", Tema.UTAMA, Ikon.Jenis.KUNCI).ukuran(130, 40);
        TombolBerwarna btnKeluar = new TombolBerwarna("Keluar", Tema.MERAH, Ikon.Jenis.KELUAR).ukuran(130, 40);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(2, 0, 2, 0);
        form.add(judul, c);
        c.insets = new Insets(0, 0, 22, 0);
        form.add(petunjuk, c);
        c.insets = new Insets(4, 0, 4, 0);
        form.add(Gaya.label("Username"), c);
        form.add(txtUsername, c);
        c.insets = new Insets(12, 0, 4, 0);
        form.add(Gaya.label("Password"), c);
        c.insets = new Insets(4, 0, 4, 0);
        form.add(txtPassword, c);
        c.insets = new Insets(24, 0, 0, 0);
        form.add(Gaya.baris(10, btnLogin, btnKeluar), c);

        btnLogin.addActionListener(e -> login());
        btnKeluar.addActionListener(e -> System.exit(0));
        txtPassword.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBackground(Color.WHITE);
        kanan.add(form, BorderLayout.CENTER);
        return kanan;
    }

    @Override
    public void setVisible(boolean tampil) {
        super.setVisible(tampil);
        if (tampil && !Koneksi.tesKoneksi()) {
            Pesan.peringatan(this, "Tidak dapat terhubung ke MySQL.\n"
                    + "Jalankan MySQL di XAMPP Control Panel, pastikan database db_siperpus\n"
                    + "sudah dibuat dari sql/siperpus.sql, lalu coba login lagi.");
        }
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            Pesan.peringatan(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                Pesan.peringatan(this, "Username atau password salah.");
                txtPassword.setText("");
                return;
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }
}
