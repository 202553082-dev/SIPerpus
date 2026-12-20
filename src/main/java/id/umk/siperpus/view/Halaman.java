package id.umk.siperpus.view;

import id.umk.siperpus.view.komponen.Tema;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Superclass abstract untuk setiap halaman di MenuUtama.
 * MenuUtama cukup memanggil segarkan() lewat tipe Halaman (polymorphism),
 * jadi tidak perlu instanceof untuk tahu halaman mana yang aktif.
 */
public abstract class Halaman extends JPanel {
    private static final long serialVersionUID = 1L;

    protected Halaman() {
        super(new BorderLayout(14, 14));
        setBackground(Tema.LATAR);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    }

    /** Memuat ulang data halaman setiap kali tab halaman ini dibuka. */
    public abstract void segarkan();
}
