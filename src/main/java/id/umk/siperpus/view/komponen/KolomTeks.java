package id.umk.siperpus.view.komponen;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;

/** JTextField dengan teks petunjuk abu-abu dan garis tepi yang berubah warna saat fokus. */
public class KolomTeks extends JTextField {
    private static final long serialVersionUID = 1L;
    private final String petunjuk;
    private boolean berBorder = true;

    public KolomTeks(String petunjuk) {
        this(petunjuk, "");
    }

    public KolomTeks(String petunjuk, String isi) {
        super(isi);
        this.petunjuk = petunjuk;
        setFont(Tema.font(java.awt.Font.PLAIN, 13));
        setForeground(Tema.TEKS);
        setBorder(garis(Tema.GARIS));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (berBorder) {
                    setBorder(garis(Tema.UTAMA));
                }
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (berBorder) {
                    setBorder(garis(Tema.GARIS));
                }
                repaint();
            }
        });
    }

    private static Border garis(java.awt.Color warna) {
        return BorderFactory.createCompoundBorder(new LineBorder(warna, 1, true),
                BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    /** Dipakai untuk kolom cari yang sudah berada di dalam kartu. */
    public void tanpaBorder() {
        berBorder = false;
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.HINT);
            g2.setFont(getFont().deriveFont(java.awt.Font.ITALIC));
            int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(petunjuk, getInsets().left, y);
            g2.dispose();
        }
    }
}
