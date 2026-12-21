package id.umk.siperpus.dao;

import id.umk.siperpus.model.Anggota;
import id.umk.siperpus.model.DetailPeminjaman;
import id.umk.siperpus.model.Koleksi;
import id.umk.siperpus.model.Peminjaman;
import id.umk.siperpus.model.Petugas;
import id.umk.siperpus.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PeminjamanDao {
    private static final String HEADER = "SELECT p.no_peminjaman, p.tanggal, p.status, "
            + "a.id_anggota, a.jenis, a.nama, a.no_hp, a.nomor_induk, a.prodi_unit, "
            + "t.id_petugas, t.username, t.password, t.nama AS nama_petugas "
            + "FROM peminjaman p "
            + "JOIN anggota a ON a.id_anggota = p.id_anggota "
            + "JOIN petugas t ON t.id_petugas = p.id_petugas ";

    /** Nomor berikutnya dengan format PJ-0001, PJ-0002, dst. */
    public String buatNomorBaru() throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT MAX(no_peminjaman) FROM peminjaman");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            String terakhir = rs.getString(1);
            int urut = (terakhir == null) ? 1 : Integer.parseInt(terakhir.substring(3)) + 1;
            return String.format("PJ-%04d", urut);
        }
    }

    /** Jumlah eksemplar yang masih dipinjam (belum kembali) oleh seorang anggota. */
    public int hitungSedangDipinjam(int idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah), 0) FROM detail_peminjaman d "
                + "JOIN peminjaman p ON p.no_peminjaman = d.no_peminjaman "
                + "WHERE p.id_anggota = ? AND p.status = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            ps.setString(2, Peminjaman.DIPINJAM);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Menyimpan header + semua detail + pengurangan stok dalam SATU transaksi. */
    public void simpanPeminjaman(Peminjaman p) throws SQLException {
        String sqlHeader = "INSERT INTO peminjaman (no_peminjaman, tanggal, status, id_anggota, id_petugas) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah, denda) "
                + "VALUES (?, ?, ?, 0)";
        String sqlStok = "UPDATE koleksi SET stok = stok - ? WHERE kode = ? AND stok >= ?";

        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psHeader = conn.prepareStatement(sqlHeader);
                 PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlStok)) {

                psHeader.setString(1, p.getNo());
                psHeader.setDate(2, Date.valueOf(p.getTanggal()));
                psHeader.setString(3, p.getStatus());
                psHeader.setInt(4, p.getAnggota().getId());
                psHeader.setInt(5, p.getPetugas().getId());
                psHeader.executeUpdate();

                for (DetailPeminjaman d : p.getDetails()) {
                    psDetail.setString(1, p.getNo());
                    psDetail.setString(2, d.getKoleksi().getKode());
                    psDetail.setInt(3, d.getJumlah());
                    psDetail.executeUpdate();

                    psStok.setInt(1, d.getJumlah());
                    psStok.setString(2, d.getKoleksi().getKode());
                    psStok.setInt(3, d.getJumlah());
                    if (psStok.executeUpdate() == 0) {
                        throw new SQLException("Stok " + d.getKoleksi().getJudul() + " tidak cukup.");
                    }
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** Menyimpan pengembalian: tanggal kembali + denda tiap detail, stok bertambah, status SELESAI. */
    public void simpanPengembalian(Peminjaman p) throws SQLException {
        String sqlDetail = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? "
                + "WHERE no_peminjaman = ? AND kode_koleksi = ?";
        String sqlStok = "UPDATE koleksi SET stok = stok + ? WHERE kode = ?";
        String sqlHeader = "UPDATE peminjaman SET status = ? WHERE no_peminjaman = ?";

        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlStok);
                 PreparedStatement psHeader = conn.prepareStatement(sqlHeader)) {

                for (DetailPeminjaman d : p.getDetails()) {
                    psDetail.setDate(1, Date.valueOf(d.getTglKembali()));
                    psDetail.setInt(2, d.getDenda());
                    psDetail.setString(3, p.getNo());
                    psDetail.setString(4, d.getKoleksi().getKode());
                    psDetail.executeUpdate();

                    psStok.setInt(1, d.getJumlah());
                    psStok.setString(2, d.getKoleksi().getKode());
                    psStok.executeUpdate();
                }
                psHeader.setString(1, p.getStatus());
                psHeader.setString(2, p.getNo());
                psHeader.executeUpdate();
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** Semua transaksi (header saja), terbaru di atas. */
    public List<Peminjaman> cariSemua() throws SQLException {
        return ambilHeader(HEADER + "ORDER BY p.no_peminjaman DESC");
    }

    /** Transaksi dengan status tertentu (DIPINJAM / SELESAI). */
    public List<Peminjaman> cariByStatus(String status) throws SQLException {
        return ambilHeader(HEADER + "WHERE p.status = ? ORDER BY p.no_peminjaman DESC", status);
    }

    /** Satu transaksi lengkap dengan detailnya, atau null jika tidak ada. */
    public Peminjaman cariByNo(String no) throws SQLException {
        List<Peminjaman> hasil = ambilHeader(HEADER + "WHERE p.no_peminjaman = ?", no);
        if (hasil.isEmpty()) {
            return null;
        }
        Peminjaman p = hasil.get(0);
        String sql = "SELECT d.jumlah, d.tgl_kembali, d.denda, "
                + "k.kode, k.jenis, k.judul, k.penulis, k.stok, k.penerbit, k.prodi "
                + "FROM detail_peminjaman d JOIN koleksi k ON k.kode = d.kode_koleksi "
                + "WHERE d.no_peminjaman = ? ORDER BY d.id_detail";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Koleksi k = KoleksiDao.buatKoleksi(rs);
                    Date tgl = rs.getDate("tgl_kembali");
                    p.tambahDetail(new DetailPeminjaman(k, rs.getInt("jumlah"),
                            tgl == null ? null : tgl.toLocalDate(), rs.getInt("denda")));
                }
            }
        }
        return p;
    }

    private List<Peminjaman> ambilHeader(String sql, String... parameter) throws SQLException {
        List<Peminjaman> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setString(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Anggota anggota = AnggotaDao.buatAnggota(rs);
                    Petugas petugas = new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama_petugas"));
                    Peminjaman p = new Peminjaman(rs.getString("no_peminjaman"),
                            rs.getDate("tanggal").toLocalDate(), anggota, petugas);
                    p.setStatus(rs.getString("status"));
                    daftar.add(p);
                }
            }
        }
        return daftar;
    }
}
