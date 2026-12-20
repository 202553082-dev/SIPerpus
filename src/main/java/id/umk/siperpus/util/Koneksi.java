package id.umk.siperpus.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class yang membuka koneksi ke MySQL. Pengaturan dibaca dari db.properties. */
public class Koneksi {
    private static Properties properti;

    private Koneksi() {
    }

    private static Properties getProperti() throws SQLException {
        if (properti == null) {
            Properties p = new Properties();
            try (InputStream in = Koneksi.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in == null) {
                    throw new SQLException("File db.properties tidak ditemukan di src/main/resources.");
                }
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Gagal membaca db.properties: " + e.getMessage());
            }
            properti = p;
        }
        return properti;
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = getProperti();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }

    /** Mengecek apakah MySQL bisa dihubungi. */
    public static boolean tesKoneksi() {
        try (Connection conn = getConnection()) {
            return conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
}
