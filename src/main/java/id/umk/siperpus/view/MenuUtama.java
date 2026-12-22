package id.umk.siperpus.view;

import id.umk.siperpus.model.Petugas;
import id.umk.siperpus.util.Pesan;
import id.umk.siperpus.view.komponen.Ikon;
import id.umk.siperpus.view.komponen.Tema;
import id.umk.siperpus.view.komponen.TombolBerwarna;
import id.umk.siperpus.view.komponen.TombolTab;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Menu utama: satu jendela dengan header bergradasi, tab menu, dan halaman yang berganti (CardLayout). */
public class MenuUtama extends JFrame {
    private final Petugas petugas;
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final JLabel lblJudul = new JLabel();
    private final JPanel panelTab = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final ButtonGroup grupTab = new ButtonGroup();
    private final List<Halaman> daftarHalaman = new ArrayList<>();
    private final List<String> daftarJudul = new ArrayList<>();
    private final List<TombolTab> daftarTombol = new ArrayList<>();

    public MenuUtama(Petugas petugas) {
        this.petugas = petugas;
        setTitle("SIPerpus - Sistem Informasi Perpustakaan Prodi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        isi.setBackground(Tema.LATAR);

        tambahHalaman("Anggota", "Data Anggota", Ikon.Jenis.ANGGOTA, new FormAnggota());
        tambahHalaman("Koleksi", "Data Koleksi", Ikon.Jenis.BUKU, new FormKoleksi());
        tambahHalaman("Transaksi", "Transaksi Peminjaman", Ikon.Jenis.TRANSAKSI, new FormTransaksi(this.petugas));
        tambahHalaman("Laporan", "Laporan", Ikon.Jenis.LAPORAN, new FormLaporan());

        JPanel akar = new JPanel(new BorderLayout());
        akar.add(buatHeader(), BorderLayout.NORTH);
        akar.add(isi, BorderLayout.CENTER);
        akar.add(buatFooter(), BorderLayout.SOUTH);
        setContentPane(akar);

        setSize(1220, 740);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        tampilkan(0);
    }

    private void tambahHalaman(String namaTab, String judul, Ikon.Jenis ikon, Halaman halaman) {
        int indeks = daftarHalaman.size();
        daftarHalaman.add(halaman);
        daftarJudul.add(judul);
        isi.add(halaman, judul);

        TombolTab tombol = new TombolTab(namaTab, ikon, true);
        tombol.addActionListener(e -> tampilkan(indeks));
        grupTab.add(tombol);
        daftarTombol.add(tombol);
        panelTab.add(tombol);
    }

    /** Menampilkan halaman ke-indeks dan memuat ulang datanya (dynamic binding segarkan()). */
    private void tampilkan(int indeks) {
        kartu.show(isi, daftarJudul.get(indeks));
        daftarTombol.get(indeks).setSelected(true);
        lblJudul.setText(daftarJudul.get(indeks));
        daftarHalaman.get(indeks).segarkan();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Tema.UTAMA_TUA, getWidth(), getHeight(), Tema.UTAMA));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(getWidth() - 260, -90, 220, 220);
                g2.fillOval(getWidth() - 120, 10, 160, 160);
                g2.setColor(Tema.KUNING);
                g2.fillRect(0, getHeight() - 4, getWidth(), 4);
                g2.dispose();
            }
        };
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 18, 22));

        JLabel logo = new JLabel(new Ikon(Ikon.Jenis.BUKU, 50, Color.WHITE));
        JPanel garis = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 140));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(getWidth() / 2, 4, getWidth() / 2, getHeight() - 4);
                g2.dispose();
            }
        };
        garis.setOpaque(false);
        garis.setPreferredSize(new Dimension(10, 52));

        lblJudul.setForeground(Color.WHITE);
        lblJudul.setFont(Tema.font(Font.BOLD, 28));
        JLabel sub = new JLabel("SIPerpus · Sistem Informasi Perpustakaan Prodi");
        sub.setForeground(new Color(222, 242, 245));
        sub.setFont(Tema.font(Font.PLAIN, 13));
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(lblJudul);
        teks.add(sub);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiri.setOpaque(false);
        kiri.add(logo);
        kiri.add(garis);
        kiri.add(teks);

        TombolBerwarna btnLogout = new TombolBerwarna("Logout", Tema.MERAH, Ikon.Jenis.KELUAR).ukuran(115, 36);
        btnLogout.addActionListener(e -> logout());
        panelTab.setOpaque(false);
        panelTab.add(btnLogout);

        JPanel kanan = new JPanel(new GridLayout(1, 1));
        kanan.setOpaque(false);
        kanan.add(panelTab);
        JPanel tengahVertikal = new JPanel(new java.awt.GridBagLayout());
        tengahVertikal.setOpaque(false);
        tengahVertikal.add(kanan);

        header.add(kiri, BorderLayout.WEST);
        header.add(tengahVertikal, BorderLayout.EAST);
        return header;
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Tema.UTAMA_MUDA);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));

        JLabel lblPetugas = new JLabel("Login sebagai: " + petugas.getNama() + " (" + petugas.getUsername() + ")",
                new Ikon(Ikon.Jenis.ANGGOTA, 17, Tema.UTAMA_TUA), SwingConstants.LEFT);
        lblPetugas.setIconTextGap(8);
        lblPetugas.setFont(Tema.font(Font.BOLD, 12));
        lblPetugas.setForeground(Tema.UTAMA_TUA);

        String tanggal = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID")));
        JLabel lblTanggal = new JLabel(tanggal + "  ·  Universitas Muria Kudus",
                new Ikon(Ikon.Jenis.INFO, 16, Tema.UTAMA), SwingConstants.RIGHT);
        lblTanggal.setIconTextGap(8);
        lblTanggal.setFont(Tema.font(Font.ITALIC, 12));
        lblTanggal.setForeground(Tema.TEKS);

        footer.add(lblPetugas, BorderLayout.WEST);
        footer.add(lblTanggal, BorderLayout.EAST);
        return footer;
    }

    private void logout() {
        if (Pesan.konfirmasi(this, "Keluar dari akun " + petugas.getNama() + "?")) {
            dispose();
            new LoginForm().setVisible(true);
        }
    }
}
