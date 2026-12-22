package id.umk.siperpus.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import id.umk.siperpus.model.DetailPeminjaman;
import id.umk.siperpus.model.Peminjaman;
import id.umk.siperpus.model.RekapPeminjaman;
import id.umk.siperpus.util.Format;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Membuat teks preview dan file PDF untuk laporan L1, L2, L3, dan L4 (memakai OpenPDF). */
public class LaporanService {
    private static final Font JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
    private static final Font TEBAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font BIASA = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // ===================== L1: Bukti peminjaman =====================

    /** Teks preview bukti peminjaman untuk ditampilkan di form. */
    public String teksBukti(Peminjaman p) {
        StringBuilder sb = new StringBuilder();
        sb.append("SIPerpus - BUKTI PEMINJAMAN\n");
        sb.append("==============================================================\n");
        sb.append(String.format("No Peminjaman : %s%n", p.getNo()));
        sb.append(String.format("Tanggal Pinjam: %s%n", p.getTanggal()));
        sb.append(String.format("Jatuh Tempo   : %s%n", p.getTanggalJatuhTempo()));
        sb.append(String.format("Anggota       : %s (%s %s)%n", p.getAnggota().getNama(),
                p.getAnggota().getJenis(), p.getAnggota().getNomorInduk()));
        sb.append(String.format("Petugas       : %s%n", p.getPetugas().getNama()));
        sb.append(String.format("Status        : %s%n", p.getStatus()));
        sb.append("--------------------------------------------------------------\n");
        sb.append(String.format("%-6s %-26s %-7s %3s %-10s %8s%n", "Kode", "Judul", "Jenis", "Jml", "Kembali", "Denda"));
        for (DetailPeminjaman d : p.getDetails()) {
            String judul = d.getKoleksi().getJudul();
            if (judul.length() > 26) {
                judul = judul.substring(0, 23) + "...";
            }
            sb.append(String.format("%-6s %-26s %-7s %3d %-10s %8s%n", d.getKoleksi().getKode(), judul,
                    d.getKoleksi().getJenis(), d.getJumlah(), tanggalAtauStrip(d.getTglKembali()),
                    Format.rupiah(d.getDenda())));
        }
        sb.append("--------------------------------------------------------------\n");
        sb.append(String.format("Total koleksi : %d%n", p.getTotalJumlah()));
        sb.append(String.format("Total denda   : %s%n", Format.rupiah(p.getTotalDenda())));
        return sb.toString();
    }

    /** Membuat file PDF bukti peminjaman di folder "laporan". */
    public File pdfBukti(Peminjaman p) throws IOException {
        File file = siapkanFile("Bukti_" + p.getNo() + ".pdf");
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try (FileOutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(judul("BUKTI PEMINJAMAN SIPerpus"));

            PdfPTable info = new PdfPTable(new float[]{1.3f, 3f});
            info.setWidthPercentage(70);
            info.setHorizontalAlignment(Element.ALIGN_LEFT);
            barisInfo(info, "No Peminjaman", p.getNo());
            barisInfo(info, "Tanggal Pinjam", p.getTanggal().toString());
            barisInfo(info, "Jatuh Tempo", p.getTanggalJatuhTempo().toString());
            barisInfo(info, "Anggota", p.getAnggota().getNama() + " (" + p.getAnggota().getJenis()
                    + " " + p.getAnggota().getNomorInduk() + ")");
            barisInfo(info, "Petugas", p.getPetugas().getNama());
            barisInfo(info, "Status", p.getStatus());
            doc.add(info);
            doc.add(new Paragraph(" "));

            PdfPTable tabel = new PdfPTable(new float[]{0.5f, 1f, 4f, 1.2f, 0.8f, 1.6f, 1.4f});
            tabel.setWidthPercentage(100);
            kepala(tabel, "No", "Kode", "Judul", "Jenis", "Jml", "Tgl Kembali", "Denda");
            int no = 1;
            for (DetailPeminjaman d : p.getDetails()) {
                sel(tabel, String.valueOf(no++), Element.ALIGN_CENTER);
                sel(tabel, d.getKoleksi().getKode(), Element.ALIGN_LEFT);
                sel(tabel, d.getKoleksi().getJudul(), Element.ALIGN_LEFT);
                sel(tabel, d.getKoleksi().getJenis(), Element.ALIGN_LEFT);
                sel(tabel, String.valueOf(d.getJumlah()), Element.ALIGN_CENTER);
                sel(tabel, tanggalAtauStrip(d.getTglKembali()), Element.ALIGN_CENTER);
                sel(tabel, Format.rupiah(d.getDenda()), Element.ALIGN_RIGHT);
            }
            PdfPCell label = new PdfPCell(new Phrase("Total", TEBAL));
            label.setColspan(4);
            label.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabel.addCell(label);
            sel(tabel, String.valueOf(p.getTotalJumlah()), Element.ALIGN_CENTER);
            sel(tabel, "", Element.ALIGN_CENTER);
            PdfPCell denda = new PdfPCell(new Phrase(Format.rupiah(p.getTotalDenda()), TEBAL));
            denda.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabel.addCell(denda);
            doc.add(tabel);

            doc.add(catatanCetak());
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
        return file;
    }

    // ===================== L2: Rekap per periode =====================

    public File pdfRekap(List<RekapPeminjaman> data, LocalDate awal, LocalDate akhir) throws IOException {
        File file = siapkanFile("Rekap_" + awal + "_sd_" + akhir + ".pdf");
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try (FileOutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(judul("REKAP PEMINJAMAN PER ANGGOTA"));
            Paragraph periode = new Paragraph("Periode: " + awal + " s.d. " + akhir, BIASA);
            periode.setAlignment(Element.ALIGN_CENTER);
            periode.setSpacingAfter(10);
            doc.add(periode);

            PdfPTable tabel = new PdfPTable(new float[]{0.5f, 3.5f, 1.4f, 1.4f, 1.4f, 1.8f});
            tabel.setWidthPercentage(100);
            kepala(tabel, "No", "Nama Anggota", "Jenis", "Transaksi", "Koleksi", "Total Denda");
            int no = 1;
            int totalTransaksi = 0;
            int totalKoleksi = 0;
            int totalDenda = 0;
            for (RekapPeminjaman r : data) {
                sel(tabel, String.valueOf(no++), Element.ALIGN_CENTER);
                sel(tabel, r.getNama(), Element.ALIGN_LEFT);
                sel(tabel, r.getJenis(), Element.ALIGN_LEFT);
                sel(tabel, String.valueOf(r.getJumlahTransaksi()), Element.ALIGN_CENTER);
                sel(tabel, String.valueOf(r.getJumlahKoleksi()), Element.ALIGN_CENTER);
                sel(tabel, Format.rupiah(r.getTotalDenda()), Element.ALIGN_RIGHT);
                totalTransaksi += r.getJumlahTransaksi();
                totalKoleksi += r.getJumlahKoleksi();
                totalDenda += r.getTotalDenda();
            }
            PdfPCell label = new PdfPCell(new Phrase("Total", TEBAL));
            label.setColspan(3);
            label.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabel.addCell(label);
            sel(tabel, String.valueOf(totalTransaksi), Element.ALIGN_CENTER);
            sel(tabel, String.valueOf(totalKoleksi), Element.ALIGN_CENTER);
            PdfPCell denda = new PdfPCell(new Phrase(Format.rupiah(totalDenda), TEBAL));
            denda.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabel.addCell(denda);
            doc.add(tabel);

            doc.add(catatanCetak());
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
        return file;
    }

    // ===================== L3: 5 anggota paling aktif per bulan =====================

    public File pdfTeraktif(List<RekapPeminjaman> data, YearMonth bulan) throws IOException {
        File file = siapkanFile("Anggota_Teraktif_" + bulan + ".pdf");
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try (FileOutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(judul("5 ANGGOTA PALING AKTIF"));
            Paragraph periode = new Paragraph("Bulan: " + bulan + " (" + bulan.atDay(1) + " s.d. "
                    + bulan.atEndOfMonth() + ")", BIASA);
            periode.setAlignment(Element.ALIGN_CENTER);
            periode.setSpacingAfter(10);
            doc.add(periode);

            PdfPTable tabel = new PdfPTable(new float[]{1.3f, 3.5f, 1.4f, 1.4f, 1.4f, 1.8f});
            tabel.setWidthPercentage(100);
            kepala(tabel, "Peringkat", "Nama Anggota", "Jenis", "Transaksi", "Koleksi", "Total Denda");
            int peringkat = 1;
            for (RekapPeminjaman r : data) {
                sel(tabel, String.valueOf(peringkat++), Element.ALIGN_CENTER);
                sel(tabel, r.getNama(), Element.ALIGN_LEFT);
                sel(tabel, r.getJenis(), Element.ALIGN_LEFT);
                sel(tabel, String.valueOf(r.getJumlahTransaksi()), Element.ALIGN_CENTER);
                sel(tabel, String.valueOf(r.getJumlahKoleksi()), Element.ALIGN_CENTER);
                sel(tabel, Format.rupiah(r.getTotalDenda()), Element.ALIGN_RIGHT);
            }
            doc.add(tabel);

            doc.add(catatanCetak());
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
        return file;
    }

    // ===================== L4: daftar tunggakan =====================

    /**
     * Transaksi DIPINJAM yang sudah lewat jatuh tempo pada tanggal acuan,
     * diurutkan dari yang paling lama terlambat.
     */
    public List<Peminjaman> daftarTunggakan(List<Peminjaman> sedangDipinjam, LocalDate acuan) {
        List<Peminjaman> hasil = new ArrayList<>();
        for (Peminjaman p : sedangDipinjam) {
            if (hariTerlambat(p, acuan) > 0) {
                hasil.add(p);
            }
        }
        hasil.sort(Comparator.comparing(Peminjaman::getTanggalJatuhTempo).thenComparing(Peminjaman::getNo));
        return hasil;
    }

    /** Jumlah hari lewat jatuh tempo pada tanggal acuan (0 jika belum lewat). */
    public int hariTerlambat(Peminjaman p, LocalDate acuan) {
        return new PeminjamanService().hitungHariTerlambat(p, acuan);
    }

    public File pdfTunggakan(List<Peminjaman> data, LocalDate acuan) throws IOException {
        File file = siapkanFile("Tunggakan_" + acuan + ".pdf");
        Document doc = new Document(PageSize.A4.rotate(), 30, 30, 36, 36);
        try (FileOutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(judul("DAFTAR TUNGGAKAN PEMINJAMAN"));
            Paragraph periode = new Paragraph("Kondisi per tanggal: " + acuan
                    + "  (perkiraan denda jika dikembalikan pada tanggal tersebut)", BIASA);
            periode.setAlignment(Element.ALIGN_CENTER);
            periode.setSpacingAfter(10);
            doc.add(periode);

            PdfPTable tabel = new PdfPTable(new float[]{0.5f, 1.3f, 3f, 1.3f, 1.4f, 1.4f, 1.1f, 1.1f, 1.7f});
            tabel.setWidthPercentage(100);
            kepala(tabel, "No", "No Pinjam", "Anggota", "Jenis", "Tgl Pinjam", "Jatuh Tempo",
                    "Terlambat", "Koleksi", "Perkiraan Denda");
            int no = 1;
            int totalDenda = 0;
            for (Peminjaman p : data) {
                int hari = hariTerlambat(p, acuan);
                int denda = p.hitungPerkiraanDenda(hari);
                sel(tabel, String.valueOf(no++), Element.ALIGN_CENTER);
                sel(tabel, p.getNo(), Element.ALIGN_CENTER);
                sel(tabel, p.getAnggota().getNama(), Element.ALIGN_LEFT);
                sel(tabel, p.getAnggota().getJenis(), Element.ALIGN_LEFT);
                sel(tabel, p.getTanggal().toString(), Element.ALIGN_CENTER);
                sel(tabel, p.getTanggalJatuhTempo().toString(), Element.ALIGN_CENTER);
                sel(tabel, hari + " hari", Element.ALIGN_CENTER);
                sel(tabel, String.valueOf(p.getTotalJumlah()), Element.ALIGN_CENTER);
                sel(tabel, Format.rupiah(denda), Element.ALIGN_RIGHT);
                totalDenda += denda;
            }
            PdfPCell label = new PdfPCell(new Phrase("Total perkiraan denda", TEBAL));
            label.setColspan(8);
            label.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabel.addCell(label);
            PdfPCell total = new PdfPCell(new Phrase(Format.rupiah(totalDenda), TEBAL));
            total.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabel.addCell(total);
            doc.add(tabel);

            doc.add(catatanCetak());
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
        return file;
    }

    // ===================== method bantu =====================

    private File siapkanFile(String namaFile) throws IOException {
        File folder = new File("laporan");
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Folder laporan tidak bisa dibuat.");
        }
        return new File(folder, namaFile);
    }

    private Paragraph judul(String teks) {
        Paragraph p = new Paragraph(teks, JUDUL);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(12);
        return p;
    }

    private Paragraph catatanCetak() {
        Paragraph p = new Paragraph("Dicetak: " + LocalDateTime.now().format(WAKTU), BIASA);
        p.setSpacingBefore(14);
        return p;
    }

    private void barisInfo(PdfPTable tabel, String label, String isi) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, TEBAL));
        PdfPCell c2 = new PdfPCell(new Phrase(": " + isi, BIASA));
        c1.setBorder(0);
        c2.setBorder(0);
        tabel.addCell(c1);
        tabel.addCell(c2);
    }

    private void kepala(PdfPTable tabel, String... judulKolom) {
        for (String j : judulKolom) {
            PdfPCell c = new PdfPCell(new Phrase(j, TEBAL));
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            c.setGrayFill(0.85f);
            c.setPadding(4);
            tabel.addCell(c);
        }
    }

    private void sel(PdfPTable tabel, String isi, int rata) {
        PdfPCell c = new PdfPCell(new Phrase(isi, BIASA));
        c.setHorizontalAlignment(rata);
        c.setPadding(4);
        tabel.addCell(c);
    }

    private String tanggalAtauStrip(LocalDate tgl) {
        return tgl == null ? "-" : tgl.toString();
    }
}
