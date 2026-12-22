package id.umk.siperpus.util;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/** Class bantu untuk format angka rupiah dan tanggal. */
public class Format {
    private Format() {
    }

    /** Contoh: 15000 menjadi "Rp15.000". */
    public static String rupiah(int nilai) {
        return "Rp" + String.format("%,d", nilai).replace(',', '.');
    }

    /** Mengubah teks yyyy-MM-dd menjadi LocalDate, atau melempar IllegalArgumentException. */
    public static LocalDate tanggal(String teks, String namaField) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(namaField + " harus berformat yyyy-MM-dd, contoh 2026-12-20.");
        }
    }

    /** Mengubah teks yyyy-MM menjadi YearMonth, atau melempar IllegalArgumentException. */
    public static YearMonth bulan(String teks, String namaField) {
        try {
            return YearMonth.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(namaField + " harus berformat yyyy-MM, contoh 2026-12.");
        }
    }

    /** Mengubah teks menjadi angka bulat, atau melempar IllegalArgumentException. */
    public static int angka(String teks, String namaField) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat.");
        }
    }
}
