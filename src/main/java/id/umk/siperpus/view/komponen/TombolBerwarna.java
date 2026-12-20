package id.umk.siperpus.view.komponen;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import javax.swing.JButton;

/** Tombol bersudut bulat dengan warna isi, ikon, dan efek hover/klik. */
public class TombolBerwarna extends JButton {
    private static final long serialVersionUID = 1L;
    private final Color warna;
    private final Icon ikon;

    public TombolBerwarna(String teks, Color warna, Ikon.Jenis jenisIkon) {
        super(teks);
        this.warna = warna;
        this.ikon = jenisIkon == null ? null : new Ikon(jenisIkon, 17, Color.WHITE);
        setForeground(Color.WHITE);
        setFont(Tema.font(java.awt.Font.BOLD, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(140, 38));
    }

    /** Mengatur ukuran tombol, contoh: new TombolBerwarna(...).ukuran(120, 34). */
    public TombolBerwarna ukuran(int lebar, int tinggi) {
        setPreferredSize(new Dimension(lebar, tinggi));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color isi = warna;
        if (!isEnabled()) {
            isi = Tema.GARIS;
        } else if (getModel().isPressed()) {
            isi = warna.darker().darker();
        } else if (getModel().isRollover()) {
            isi = warna.darker();
        }
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

        FontMetrics fm = g2.getFontMetrics(getFont());
        int lebarIkon = ikon == null ? 0 : ikon.getIconWidth() + 8;
        int x = (getWidth() - (lebarIkon + fm.stringWidth(getText()))) / 2;
        if (ikon != null) {
            ikon.paintIcon(this, g2, x, (getHeight() - ikon.getIconHeight()) / 2);
        }
        g2.setColor(getForeground());
        g2.setFont(getFont());
        g2.drawString(getText(), x + lebarIkon, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
