package id.umk.siperpus.view.komponen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/** Kumpulan method bantu agar semua halaman memakai gaya tampilan yang sama. */
public final class Gaya {
    private Gaya() {
    }

    /** Label form (tebal, warna teks tema). */
    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.font(java.awt.Font.BOLD, 12));
        l.setForeground(Tema.TEKS);
        return l;
    }

    /** Label keterangan kecil (miring, warna utama). */
    public static JLabel info(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.font(java.awt.Font.ITALIC, 12));
        l.setForeground(Tema.UTAMA);
        return l;
    }

    public static <T> JComboBox<T> combo(JComboBox<T> c) {
        c.setFont(Tema.font(java.awt.Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
        c.setForeground(Tema.TEKS);
        return c;
    }

    public static JPasswordField sandi(JPasswordField p) {
        p.setFont(Tema.font(java.awt.Font.PLAIN, 13));
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Tema.GARIS, 1, true),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return p;
    }

    /** JTable bergaya: baris belang, header berwarna, tanpa garis vertikal. */
    public static JTable tabel(DefaultTableModel model) {
        JTable t = new JTable(model) {
            private static final long serialVersionUID = 1L;

            @Override
            public Component prepareRenderer(TableCellRenderer r, int baris, int kolom) {
                Component c = super.prepareRenderer(r, baris, kolom);
                if (!isRowSelected(baris)) {
                    c.setBackground(baris % 2 == 0 ? Color.WHITE : Tema.BARIS_GENAP);
                }
                return c;
            }
        };
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(27);
        t.setFont(Tema.font(java.awt.Font.PLAIN, 12));
        t.setForeground(Tema.TEKS);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(226, 236, 238));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(Tema.SELEKSI);
        t.setSelectionForeground(Tema.TEKS);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(100, 30));

        DefaultTableCellRenderer kepala = new DefaultTableCellRenderer();
        kepala.setHorizontalAlignment(SwingConstants.CENTER);
        kepala.setBackground(Tema.UTAMA_MUDA);
        kepala.setForeground(Tema.UTAMA_TUA);
        kepala.setFont(Tema.font(java.awt.Font.BOLD, 12));
        kepala.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS));
        t.getTableHeader().setDefaultRenderer(kepala);

        DefaultTableCellRenderer isi = new DefaultTableCellRenderer();
        isi.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        t.setDefaultRenderer(Object.class, isi);
        DefaultTableCellRenderer angka = new DefaultTableCellRenderer();
        angka.setHorizontalAlignment(SwingConstants.CENTER);
        t.setDefaultRenderer(Integer.class, angka);
        return t;
    }

    /** Membuat kolom tabel tertentu rata tengah. */
    public static void tengah(JTable t, int... kolom) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.CENTER);
        for (int k : kolom) {
            t.getColumnModel().getColumn(k).setCellRenderer(r);
        }
    }

    public static JScrollPane gulir(Component isi) {
        JScrollPane s = new JScrollPane(isi);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.getViewport().setBackground(Color.WHITE);
        s.setOpaque(false);
        return s;
    }

    /** Kartu dengan bilah judul di atas dan isi di tengah. */
    public static KartuBulat kartu(String judul, Ikon.Jenis ikon, JComponent isi) {
        KartuBulat kartu = new KartuBulat(new BorderLayout());
        kartu.add(new JudulBar(judul, ikon), BorderLayout.NORTH);
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        bungkus.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 14));
        bungkus.add(isi, BorderLayout.CENTER);
        kartu.add(bungkus, BorderLayout.CENTER);
        return kartu;
    }

    /** Panel transparan dengan susunan baris dari kiri. */
    public static JPanel baris(int jarak, Component... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, jarak, 0));
        p.setOpaque(false);
        for (Component c : isi) {
            p.add(c);
        }
        return p;
    }

    /** Panel transparan dengan susunan baris dari kanan. */
    public static JPanel barisKanan(int jarak, Component... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, jarak, 0));
        p.setOpaque(false);
        for (Component c : isi) {
            p.add(c);
        }
        return p;
    }
}
