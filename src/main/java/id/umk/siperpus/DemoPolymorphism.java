package id.umk.siperpus;

import id.umk.siperpus.model.Anggota;
import id.umk.siperpus.model.Buku;
import id.umk.siperpus.model.Dosen;
import id.umk.siperpus.model.Koleksi;
import id.umk.siperpus.model.Mahasiswa;
import id.umk.siperpus.model.Peminjaman;
import id.umk.siperpus.model.Petugas;
import id.umk.siperpus.model.Skripsi;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Uji konsol (Hari 1): encapsulation, inheritance, dan polymorphism tanpa database. */
public class DemoPolymorphism {
    public static void main(String[] args) {
        System.out.println("=== SIPerpus - Uji Model (Hari 1) ===\n");

        // 1. Upcasting + dynamic binding pada hierarki Anggota
        List<Anggota> daftarAnggota = new ArrayList<>();
        daftarAnggota.add(new Mahasiswa(1, "Muhammad Rafi Mujib", "081234567890", "202553082", "Sistem Informasi"));
        daftarAnggota.add(new Dosen(2, "Budi Santoso", "081298765432", "0612345678", "Fakultas Teknik"));

        System.out.println("[Aturan anggota]");
        for (Anggota a : daftarAnggota) {
            System.out.println(a + " | batas pinjam: " + a.getBatasPinjam()
                    + " koleksi | lama pinjam: " + a.getLamaPinjam() + " hari");
        }

        // 2. Upcasting + dynamic binding pada hierarki Koleksi
        List<Koleksi> daftarKoleksi = new ArrayList<>();
        daftarKoleksi.add(new Buku("BK001", "Pemrograman Java", "Eko Darmanto", 5, "Informatika"));
        daftarKoleksi.add(new Skripsi("SK001", "Sistem Informasi Pemesanan Jasa Editing Video",
                "Andi Pratama", 2, "Sistem Informasi"));

        System.out.println("\n[Denda 3 hari terlambat, 1 eksemplar]");
        for (Koleksi k : daftarKoleksi) {
            System.out.println(k + " -> Rp" + k.hitungDenda(3, 1));
        }

        // 3. Transaksi peminjaman (header + detail)
        Anggota anggota = daftarAnggota.get(0);
        Petugas petugas = new Petugas(1, "admin", "admin123", "Petugas Perpustakaan");
        Peminjaman p = new Peminjaman("PJ-0001", LocalDate.of(2026, 12, 14), anggota, petugas);
        p.tambahDetail(daftarKoleksi.get(0), 2);
        p.tambahDetail(daftarKoleksi.get(1));

        System.out.println("\n[Peminjaman " + p.getNo() + "]");
        System.out.println("Peminjam      : " + p.getAnggota().getNama());
        System.out.println("Tanggal pinjam: " + p.getTanggal());
        System.out.println("Jatuh tempo   : " + p.getTanggalJatuhTempo());
        System.out.println("Total koleksi : " + p.getTotalJumlah());

        // 4. Pengembalian terlambat 3 hari
        p.kembalikan(LocalDate.of(2026, 12, 24));
        System.out.println("Dikembalikan  : 2026-12-24 (status " + p.getStatus() + ")");
        System.out.println("Total denda   : Rp" + p.getTotalDenda());

        // 5. Uji validasi encapsulation
        System.out.println("\n[Uji validasi setter]");
        try {
            daftarKoleksi.get(0).setStok(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
        try {
            anggota.setNama("   ");
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }
}
