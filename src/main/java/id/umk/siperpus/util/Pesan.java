package id.umk.siperpus.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Kumpulan dialog pesan agar tampilan pesan seragam di semua form. */
public class Pesan {
    private Pesan() {
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pesan) {
        int pilihan = JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION);
        return pilihan == JOptionPane.YES_OPTION;
    }

    /** Mengubah SQLException menjadi pesan yang mudah dipahami pengguna. */
    public static void errorDatabase(Component induk, SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String pesan;
        if (state.startsWith("08")) {
            pesan = "Tidak dapat terhubung ke MySQL.\n"
                    + "Pastikan MySQL di XAMPP sudah di-Start dan database db_siperpus sudah dibuat.";
        } else if (state.startsWith("23")) {
            pesan = "Data tidak dapat disimpan/dihapus karena melanggar aturan relasi atau data sudah ada.\n"
                    + "(Contoh: anggota/koleksi yang sudah pernah dipinjam tidak bisa dihapus.)";
        } else {
            pesan = "Terjadi kesalahan database:\n" + e.getMessage();
        }
        JOptionPane.showMessageDialog(induk, pesan, "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }
}
