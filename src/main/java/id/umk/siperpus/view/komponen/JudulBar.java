package id.umk.siperpus.view.komponen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Bilah judul berwarna di bagian atas kartu, dengan aksen kuning di kiri. */
public class JudulBar extends JPanel {
    private static final long serialVersionUID = 1L;

    public JudulBar(String teks, Ikon.Jenis jenis) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 10));
        setPreferredSize(new Dimension(100, 36));
        JLabel lbl = new JLabel(teks, new Ikon(jenis, 18, Color.WHITE), JLabel.LEFT);
        lbl.setIconTextGap(9);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(Tema.font(java.awt.Font.BOLD, 14));
        add(lbl, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(0, 0, getWidth(), getHeight());
        g2.setColor(Tema.UTAMA_TUA);
        g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() + 16, 16, 16);
        g2.setColor(Tema.KUNING);
        g2.fillRect(0, 9, 5, getHeight() - 18);
        g2.dispose();
        super.paintComponent(g);
    }
}
