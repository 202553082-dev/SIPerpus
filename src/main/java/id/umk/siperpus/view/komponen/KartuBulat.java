package id.umk.siperpus.view.komponen;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Panel putih bersudut bulat dengan bayangan tipis, wadah form dan tabel. */
public class KartuBulat extends JPanel {
    private static final long serialVersionUID = 1L;

    public KartuBulat(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 78, 92, 18));
        g2.fillRoundRect(2, 3, getWidth() - 3, getHeight() - 3, 16, 16);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 4, 16, 16);
        g2.setColor(Tema.GARIS);
        g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 4, 16, 16);
        g2.dispose();
        super.paintComponent(g);
    }
}
