package id.umk.siperpus.view.komponen;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/** Ikon vektor yang digambar dengan Graphics2D pada kotak 24 x 24, jadi tidak butuh file gambar. */
public class Ikon implements Icon {

    public enum Jenis {
        SIMPAN, UBAH, HAPUS, BERSIHKAN, CARI, TAMBAH, INFO, ANGGOTA, BUKU,
        TRANSAKSI, LAPORAN, KEMBALI, CETAK, PDF, KELUAR, KUNCI
    }

    private final Jenis jenis;
    private final int ukuran;
    private final Color warna;

    public Ikon(Jenis jenis, int ukuran, Color warna) {
        this.jenis = jenis;
        this.ukuran = ukuran;
        this.warna = warna;
    }

    @Override
    public int getIconWidth() {
        return ukuran;
    }

    @Override
    public int getIconHeight() {
        return ukuran;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.scale(ukuran / 24.0, ukuran / 24.0);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (jenis) {
            case SIMPAN:
                g2.draw(new RoundRectangle2D.Double(3.5, 3.5, 17, 17, 3, 3));
                g2.draw(new Line2D.Double(7.5, 3.5, 7.5, 8.5));
                g2.draw(new Line2D.Double(7.5, 8.5, 15.5, 8.5));
                g2.draw(new Line2D.Double(15.5, 8.5, 15.5, 3.5));
                g2.draw(new RoundRectangle2D.Double(7.5, 13, 9, 7.5, 1, 1));
                break;
            case UBAH:
                Path2D.Double pensil = new Path2D.Double();
                pensil.moveTo(4, 20);
                pensil.lineTo(5, 15.5);
                pensil.lineTo(15.5, 5);
                pensil.lineTo(19, 8.5);
                pensil.lineTo(8.5, 19);
                pensil.closePath();
                g2.draw(pensil);
                g2.draw(new Line2D.Double(13, 7.5, 16.5, 11));
                break;
            case HAPUS:
                g2.draw(new Line2D.Double(4.5, 6.5, 19.5, 6.5));
                g2.draw(new RoundRectangle2D.Double(9, 3, 6, 3.5, 1, 1));
                Path2D.Double badan = new Path2D.Double();
                badan.moveTo(6.5, 9);
                badan.lineTo(7.5, 21);
                badan.lineTo(16.5, 21);
                badan.lineTo(17.5, 9);
                g2.draw(badan);
                g2.draw(new Line2D.Double(10.5, 11.5, 10.5, 18));
                g2.draw(new Line2D.Double(13.5, 11.5, 13.5, 18));
                break;
            case BERSIHKAN:
                g2.draw(new Arc2D.Double(4.5, 4.5, 15, 15, 40, 280, Arc2D.OPEN));
                Path2D.Double panah = new Path2D.Double();
                panah.moveTo(21, 3);
                panah.lineTo(21, 10.5);
                panah.lineTo(13.5, 8.5);
                panah.closePath();
                g2.fill(panah);
                break;
            case CARI:
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 11.5, 11.5));
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(13.5, 13.5, 20.5, 20.5));
                break;
            case TAMBAH:
                g2.draw(new Line2D.Double(12, 5, 12, 19));
                g2.draw(new Line2D.Double(5, 12, 19, 12));
                break;
            case INFO:
                g2.fill(new Ellipse2D.Double(2, 2, 20, 20));
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(10.5, 5.5, 3, 3));
                g2.fill(new RoundRectangle2D.Double(10.5, 10, 3, 8, 1.5, 1.5));
                break;
            case ANGGOTA:
                g2.draw(new Ellipse2D.Double(5, 4, 7.5, 7.5));
                Path2D.Double bahu = new Path2D.Double();
                bahu.moveTo(2, 20.5);
                bahu.curveTo(2, 15, 15.5, 15, 15.5, 20.5);
                g2.draw(bahu);
                g2.draw(new Arc2D.Double(13, 4.5, 6.5, 6.5, -60, 240, Arc2D.OPEN));
                Path2D.Double bahu2 = new Path2D.Double();
                bahu2.moveTo(17.5, 14.5);
                bahu2.curveTo(20.5, 15, 22, 17, 22, 20.5);
                g2.draw(bahu2);
                break;
            case BUKU:
                Path2D.Double kiri = new Path2D.Double();
                kiri.moveTo(12, 6.5);
                kiri.curveTo(9, 4.5, 5.5, 4.5, 2.5, 5.5);
                kiri.lineTo(2.5, 19);
                kiri.curveTo(5.5, 18, 9, 18, 12, 20);
                kiri.closePath();
                g2.draw(kiri);
                Path2D.Double kanan = new Path2D.Double();
                kanan.moveTo(12, 6.5);
                kanan.curveTo(15, 4.5, 18.5, 4.5, 21.5, 5.5);
                kanan.lineTo(21.5, 19);
                kanan.curveTo(18.5, 18, 15, 18, 12, 20);
                g2.draw(kanan);
                break;
            case TRANSAKSI:
                g2.draw(new Line2D.Double(4, 8, 19, 8));
                Path2D.Double p1 = new Path2D.Double();
                p1.moveTo(15.5, 4.5);
                p1.lineTo(19.5, 8);
                p1.lineTo(15.5, 11.5);
                g2.draw(p1);
                g2.draw(new Line2D.Double(20, 16, 5, 16));
                Path2D.Double p2 = new Path2D.Double();
                p2.moveTo(8.5, 12.5);
                p2.lineTo(4.5, 16);
                p2.lineTo(8.5, 19.5);
                g2.draw(p2);
                break;
            case LAPORAN:
                Path2D.Double kertas = new Path2D.Double();
                kertas.moveTo(5.5, 2.5);
                kertas.lineTo(14.5, 2.5);
                kertas.lineTo(19.5, 7.5);
                kertas.lineTo(19.5, 21.5);
                kertas.lineTo(5.5, 21.5);
                kertas.closePath();
                g2.draw(kertas);
                g2.draw(new Line2D.Double(14.5, 2.5, 14.5, 7.5));
                g2.draw(new Line2D.Double(14.5, 7.5, 19.5, 7.5));
                g2.draw(new Line2D.Double(9, 12, 16, 12));
                g2.draw(new Line2D.Double(9, 16, 16, 16));
                break;
            case KEMBALI:
                g2.draw(new Arc2D.Double(5, 5, 15, 14, 90, -200, Arc2D.OPEN));
                g2.draw(new Line2D.Double(12.5, 5, 4.5, 5));
                Path2D.Double ujung = new Path2D.Double();
                ujung.moveTo(8, 1.5);
                ujung.lineTo(4.5, 5);
                ujung.lineTo(8, 8.5);
                g2.draw(ujung);
                break;
            case CETAK:
                g2.draw(new RoundRectangle2D.Double(2.5, 8.5, 19, 9, 2, 2));
                g2.draw(new Line2D.Double(7, 8.5, 7, 3));
                g2.draw(new Line2D.Double(7, 3, 17, 3));
                g2.draw(new Line2D.Double(17, 3, 17, 8.5));
                g2.draw(new RoundRectangle2D.Double(7, 14, 10, 7.5, 1, 1));
                break;
            case PDF:
                Path2D.Double dok = new Path2D.Double();
                dok.moveTo(9, 2.5);
                dok.lineTo(5, 2.5);
                dok.lineTo(5, 21.5);
                dok.lineTo(19, 21.5);
                dok.lineTo(19, 2.5);
                dok.lineTo(15, 2.5);
                g2.draw(dok);
                g2.draw(new Line2D.Double(12, 3, 12, 14));
                Path2D.Double turun = new Path2D.Double();
                turun.moveTo(8.5, 10.5);
                turun.lineTo(12, 14);
                turun.lineTo(15.5, 10.5);
                g2.draw(turun);
                g2.draw(new Line2D.Double(8.5, 18, 15.5, 18));
                break;
            case KELUAR:
                Path2D.Double pintu = new Path2D.Double();
                pintu.moveTo(10, 3.5);
                pintu.lineTo(4, 3.5);
                pintu.lineTo(4, 20.5);
                pintu.lineTo(10, 20.5);
                g2.draw(pintu);
                g2.draw(new Line2D.Double(9.5, 12, 20.5, 12));
                Path2D.Double keluar = new Path2D.Double();
                keluar.moveTo(16.5, 8);
                keluar.lineTo(20.5, 12);
                keluar.lineTo(16.5, 16);
                g2.draw(keluar);
                break;
            case KUNCI:
                g2.draw(new RoundRectangle2D.Double(4, 10.5, 16, 11, 3, 3));
                g2.draw(new Arc2D.Double(7.5, 3, 9, 13, 0, 180, Arc2D.OPEN));
                g2.draw(new Line2D.Double(7.5, 9.5, 7.5, 10.5));
                g2.draw(new Line2D.Double(16.5, 9.5, 16.5, 10.5));
                g2.fill(new Ellipse2D.Double(10.5, 14, 3, 3));
                break;
            default:
                break;
        }
        g2.dispose();
    }
}
