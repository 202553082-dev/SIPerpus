package id.umk.siperpus.dao;

import id.umk.siperpus.model.DetailPeminjaman;
import id.umk.siperpus.model.Koleksi;
import id.umk.siperpus.model.Peminjaman;
import id.umk.siperpus.model.RekapPeminjaman;
import id.umk.siperpus.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LaporanDao {

    /** L2: rekap per anggota dalam rentang tanggal (JOIN 3 tabel + COUNT/SUM + GROUP BY). */
    public List<RekapPeminjaman> rekapPerAnggota(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.nama, a.jenis, "
                + "COUNT(DISTINCT p.no_peminjaman) AS jumlah_transaksi, "
                + "SUM(d.jumlah) AS jumlah_koleksi, "
                + "SUM(d.denda) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id_anggota, a.nama, a.jenis "
                + "ORDER BY jumlah_transaksi DESC, a.nama";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            return ambilRekap(ps);
        }
    }

    /**
     * L3: anggota paling aktif dalam satu bulan (JOIN 3 tabel + COUNT/SUM + GROUP BY + ORDER BY + LIMIT).
     * Urutan: transaksi terbanyak, lalu koleksi terbanyak, lalu nama.
     */
    public List<RekapPeminjaman> anggotaTeraktif(YearMonth bulan, int batas) throws SQLException {
        String sql = "SELECT a.nama, a.jenis, "
                + "COUNT(DISTINCT p.no_peminjaman) AS jumlah_transaksi, "
                + "SUM(d.jumlah) AS jumlah_koleksi, "
                + "SUM(d.denda) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id_anggota, a.nama, a.jenis "
                + "ORDER BY jumlah_transaksi DESC, jumlah_koleksi DESC, a.nama "
                + "LIMIT ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(bulan.atDay(1)));
            ps.setDate(2, Date.valueOf(bulan.atEndOfMonth()));
            ps.setInt(3, batas);
            return ambilRekap(ps);
        }
    }

    /**
     * L4: semua transaksi yang masih DIPINJAM, lengkap dengan detail dan koleksinya.
     * Header diambil lewat PeminjamanDao, detail diambil sekali dengan JOIN 3 tabel.
     */
    public List<Peminjaman> sedangDipinjam() throws SQLException {
        List<Peminjaman> daftar = new PeminjamanDao().cariByStatus(Peminjaman.DIPINJAM);
        Map<String, Peminjaman> peta = new HashMap<>();
        for (Peminjaman p : daftar) {
            peta.put(p.getNo(), p);
        }
        String sql = "SELECT d.no_peminjaman, d.jumlah, d.tgl_kembali, d.denda, "
                + "k.kode, k.jenis, k.judul, k.penulis, k.stok, k.penerbit, k.prodi "
                + "FROM detail_peminjaman d "
                + "JOIN koleksi k ON k.kode = d.kode_koleksi "
                + "JOIN peminjaman p ON p.no_peminjaman = d.no_peminjaman "
                + "WHERE p.status = ? "
                + "ORDER BY d.id_detail";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Peminjaman.DIPINJAM);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Peminjaman p = peta.get(rs.getString("no_peminjaman"));
                    if (p != null) {
                        Koleksi k = KoleksiDao.buatKoleksi(rs);
                        p.tambahDetail(new DetailPeminjaman(k, rs.getInt("jumlah"), null, rs.getInt("denda")));
                    }
                }
            }
        }
        return daftar;
    }

    private List<RekapPeminjaman> ambilRekap(PreparedStatement ps) throws SQLException {
        List<RekapPeminjaman> daftar = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new RekapPeminjaman(rs.getString("nama"), rs.getString("jenis"),
                        rs.getInt("jumlah_transaksi"), rs.getInt("jumlah_koleksi"),
                        rs.getInt("total_denda")));
            }
        }
        return daftar;
    }
}
