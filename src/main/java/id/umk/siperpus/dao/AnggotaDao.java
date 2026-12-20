package id.umk.siperpus.dao;

import id.umk.siperpus.model.Anggota;
import id.umk.siperpus.model.Dosen;
import id.umk.siperpus.model.Mahasiswa;
import id.umk.siperpus.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDao implements Dao<Anggota> {
    private static final String KOLOM = "SELECT id_anggota, jenis, nama, no_hp, nomor_induk, prodi_unit FROM anggota ";

    @Override
    public void simpan(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (jenis, nama, no_hp, nomor_induk, prodi_unit) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getNoHp());
            ps.setString(4, a.getNomorInduk());
            ps.setString(5, a.getProdiUnit());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET jenis = ?, nama = ?, no_hp = ?, nomor_induk = ?, prodi_unit = ? "
                + "WHERE id_anggota = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getNoHp());
            ps.setString(4, a.getNomorInduk());
            ps.setString(5, a.getProdiUnit());
            ps.setInt(6, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(String id) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM anggota WHERE id_anggota = ?")) {
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return ambilDaftar(KOLOM + "ORDER BY nama");
    }

    /** Overloading 1: cari berdasarkan nama atau NIM/NIDN. */
    public List<Anggota> cari(String kataKunci) throws SQLException {
        return ambilDaftar(KOLOM + "WHERE nama LIKE ? OR nomor_induk LIKE ? ORDER BY nama",
                "%" + kataKunci + "%", "%" + kataKunci + "%");
    }

    /** Overloading 2: cari berdasarkan kata kunci dan jenis anggota. */
    public List<Anggota> cari(String kataKunci, String jenis) throws SQLException {
        return ambilDaftar(KOLOM + "WHERE (nama LIKE ? OR nomor_induk LIKE ?) AND jenis = ? ORDER BY nama",
                "%" + kataKunci + "%", "%" + kataKunci + "%", jenis);
    }

    public Anggota cariById(int id) throws SQLException {
        List<Anggota> hasil = ambilDaftar(KOLOM + "WHERE id_anggota = ?", String.valueOf(id));
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** True jika NIM/NIDN sudah dipakai anggota lain (kecualiId = anggota yang sedang diubah). */
    public boolean adaNomorInduk(String nomorInduk, int kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota WHERE nomor_induk = ? AND id_anggota <> ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomorInduk);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private List<Anggota> ambilDaftar(String sql, String... parameter) throws SQLException {
        List<Anggota> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setString(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(buatAnggota(rs));
                }
            }
        }
        return daftar;
    }

    /** Mengubah satu baris tabel anggota menjadi objek Mahasiswa atau Dosen sesuai kolom jenis. */
    static Anggota buatAnggota(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_anggota");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        String nomorInduk = rs.getString("nomor_induk");
        String prodiUnit = rs.getString("prodi_unit");
        if ("Dosen".equals(rs.getString("jenis"))) {
            return new Dosen(id, nama, noHp, nomorInduk, prodiUnit);
        }
        return new Mahasiswa(id, nama, noHp, nomorInduk, prodiUnit);
    }
}
