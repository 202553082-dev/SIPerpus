package id.umk.siperpus.dao;

import id.umk.siperpus.model.Buku;
import id.umk.siperpus.model.Koleksi;
import id.umk.siperpus.model.Skripsi;
import id.umk.siperpus.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KoleksiDao implements Dao<Koleksi> {
    private static final String KOLOM = "SELECT kode, jenis, judul, penulis, stok, penerbit, prodi FROM koleksi ";

    @Override
    public void simpan(Koleksi k) throws SQLException {
        String sql = "INSERT INTO koleksi (kode, jenis, judul, penulis, stok, penerbit, prodi) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getJenis());
            ps.setString(3, k.getJudul());
            ps.setString(4, k.getPenulis());
            ps.setInt(5, k.getStok());
            ps.setString(6, k.getPenerbit());
            ps.setString(7, k.getProdi());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Koleksi k) throws SQLException {
        String sql = "UPDATE koleksi SET jenis = ?, judul = ?, penulis = ?, stok = ?, penerbit = ?, prodi = ? "
                + "WHERE kode = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getJenis());
            ps.setString(2, k.getJudul());
            ps.setString(3, k.getPenulis());
            ps.setInt(4, k.getStok());
            ps.setString(5, k.getPenerbit());
            ps.setString(6, k.getProdi());
            ps.setString(7, k.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(String kode) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM koleksi WHERE kode = ?")) {
            ps.setString(1, kode);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Koleksi> cariSemua() throws SQLException {
        return ambilDaftar(KOLOM + "ORDER BY kode");
    }

    /** Overloading 1: cari berdasarkan kode atau judul. */
    public List<Koleksi> cari(String kataKunci) throws SQLException {
        return ambilDaftar(KOLOM + "WHERE kode LIKE ? OR judul LIKE ? ORDER BY kode",
                "%" + kataKunci + "%", "%" + kataKunci + "%");
    }

    /** Overloading 2: cari berdasarkan kata kunci dan jenis koleksi. */
    public List<Koleksi> cari(String kataKunci, String jenis) throws SQLException {
        return ambilDaftar(KOLOM + "WHERE (kode LIKE ? OR judul LIKE ?) AND jenis = ? ORDER BY kode",
                "%" + kataKunci + "%", "%" + kataKunci + "%", jenis);
    }

    public Koleksi cariByKode(String kode) throws SQLException {
        List<Koleksi> hasil = ambilDaftar(KOLOM + "WHERE kode = ?", kode);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public boolean adaKode(String kode) throws SQLException {
        return cariByKode(kode) != null;
    }

    private List<Koleksi> ambilDaftar(String sql, String... parameter) throws SQLException {
        List<Koleksi> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setString(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(buatKoleksi(rs));
                }
            }
        }
        return daftar;
    }

    /** Mengubah satu baris tabel koleksi menjadi objek Buku atau Skripsi sesuai kolom jenis. */
    static Koleksi buatKoleksi(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String judul = rs.getString("judul");
        String penulis = rs.getString("penulis");
        int stok = rs.getInt("stok");
        if ("Skripsi".equals(rs.getString("jenis"))) {
            return new Skripsi(kode, judul, penulis, stok, rs.getString("prodi"));
        }
        return new Buku(kode, judul, penulis, stok, rs.getString("penerbit"));
    }
}
