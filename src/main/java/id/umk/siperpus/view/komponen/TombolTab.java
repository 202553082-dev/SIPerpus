package id.umk.siperpus.view.komponen;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import javax.swing.JToggleButton;

/**
 * Tombol tab. Mode header: untuk menu di header gelap (aktif = putih).
 * Mode terang: untuk sub-menu di dalam halaman (aktif = warna utama).
 */
public class TombolTab extends JToggleButton {
    private static final long serialVersionUID = 1L;
    private final boolean modeHeader;
    private final Icon ikonAktif;
    private final Icon ikonBiasa;

    public TombolTab(String teks, Ikon.Jenis jenis, boolean modeHeader) {
        super(teks);
        this.modeHeader = modeHeader;
        this.ikonAktif = new Ikon(jenis, 18, modeHeader ? Tema.UTAMA_TUA : Color.WHITE);
        this.ikonBiasa = new Ikon(jenis, 18, modeHeader ? Color.WHITE : Tema.UTAMA_TUA);
        setFont(Tema.font(java.awt.Font.BOLD, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        int lebar = getFontMetrics(getFont()).stringWidth(teks) + 58;
        setPreferredSize(new Dimension(Math.max(120, lebar), 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean aktif = isSelected();
        Color latar;
        Color teks;
        if (modeHeader) {
            latar = aktif ? Color.WHITE : new Color(255, 255, 255, getModel().isRollover() ? 70 : 40);
            teks = aktif ? Tema.UTAMA_TUA : Color.WHITE;
        } else {
            latar = aktif ? Tema.UTAMA : Color.WHITE;
            teks = aktif ? Color.WHITE : Tema.UTAMA_TUA;
        }
        g2.setColor(latar);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        if (!modeHeader && !aktif) {
            g2.setColor(Tema.GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        }

        Icon ikon = aktif ? ikonAktif : ikonBiasa;
        FontMetrics fm = g2.getFontMetrics(getFont());
        int lebarIkon = ikon.getIconWidth() + 8;
        int x = (getWidth() - (lebarIkon + fm.stringWidth(getText()))) / 2;
        ikon.paintIcon(this, g2, x, (getHeight() - ikon.getIconHeight()) / 2);
        g2.setColor(teks);
        g2.setFont(getFont());
        g2.drawString(getText(), x + lebarIkon, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
