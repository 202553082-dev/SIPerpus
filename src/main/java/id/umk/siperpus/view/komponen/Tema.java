package id.umk.siperpus.view.komponen;

import java.awt.Color;
import java.awt.Font;

/** Palet warna dan font SIPerpus, dipakai oleh semua komponen tampilan. */
public final class Tema {
    public static final Color UTAMA_TUA = new Color(13, 78, 92);
    public static final Color UTAMA = new Color(17, 122, 139);
    public static final Color UTAMA_MUDA = new Color(214, 238, 241);
    public static final Color LATAR = new Color(240, 246, 247);
    public static final Color GARIS = new Color(200, 220, 224);
    public static final Color BARIS_GENAP = new Color(246, 251, 251);
    public static final Color SELEKSI = new Color(186, 228, 233);
    public static final Color KUNING = new Color(232, 163, 23);
    public static final Color MERAH = new Color(208, 64, 64);
    public static final Color HIJAU = new Color(38, 150, 90);
    public static final Color UNGU = new Color(108, 84, 196);
    public static final Color TEKS = new Color(36, 48, 56);
    public static final Color HINT = new Color(140, 156, 162);

    private Tema() {
    }

    public static Font font(int gaya, int ukuran) {
        return new Font("SansSerif", gaya, ukuran);
    }
}
