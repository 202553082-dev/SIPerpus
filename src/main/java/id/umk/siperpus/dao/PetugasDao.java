package id.umk.siperpus.dao;

import id.umk.siperpus.model.Petugas;
import id.umk.siperpus.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDao {

    /** Mengembalikan Petugas jika username dan password cocok, atau null jika tidak. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id_petugas, username, password, nama FROM petugas "
                + "WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
            }
        }
        return null;
    }
}
