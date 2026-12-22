# SIPerpus - Sistem Informasi Perpustakaan Prodi

Proyek UAS Praktek Pemrograman Berorientasi Obyek (SOB213), Universitas Muria Kudus.

- Nama: Muhammad Rafi Mujib
- NIM: 202553082
- Varian kasus: 2 (Perpustakaan prodi)

## Fitur
- Login petugas, menu utama
- CRUD Data Anggota dan Data Koleksi + validasi, cek duplikat, pencarian
- Transaksi peminjaman (master-detail, commit/rollback) dan pengembalian dengan denda
- Laporan L1 (bukti peminjaman) dan L2 (rekap per periode): preview, cetak, ekspor PDF
- Laporan tambahan L3 (5 anggota paling aktif per bulan) dan L4 (daftar tunggakan + perkiraan denda): preview, cetak, ekspor PDF

## Kebutuhan
- JDK 25, Apache Maven
- XAMPP (MySQL/MariaDB) dengan engine InnoDB
- Visual Studio Code + Extension Pack for Java

## 1. Menyiapkan database
1. Buka XAMPP Control Panel, klik **Start** pada MySQL.
2. Import script `sql/siperpus.sql` dengan salah satu cara:
   - phpMyAdmin: buka `http://localhost/phpmyadmin`, tab **Import**, pilih `sql/siperpus.sql`, klik **Go/Import**.
   - PowerShell (dari folder proyek):
     ```powershell
     Get-Content sql\siperpus.sql | C:\xampp\mysql\bin\mysql.exe -u root
     ```
   Script membuat ulang database `db_siperpus` (5 tabel) beserta data contoh.

## 2. Konfigurasi koneksi
File `src/main/resources/db.properties`:
```
db.url=jdbc:mysql://localhost:3306/db_siperpus?serverTimezone=Asia/Jakarta
db.user=root
db.password=
```
Ubah `db.user` / `db.password` jika MySQL kamu memakai password.

## 3. Menjalankan aplikasi
```powershell
mvn clean compile
mvn exec:java
```
Login: username `admin` / password `admin123`, atau `petugas2` / `petugas123`.

Setelah login, semua fitur ada di satu jendela Menu Utama: pilih tab di header untuk berpindah halaman.

Uji polymorphism di konsol (tanpa database):
```powershell
mvn exec:java "-Dexec.mainClass=id.umk.siperpus.DemoPolymorphism"
```

## Aturan bisnis
| Class | Batas pinjam | Lama pinjam | Denda per eksemplar per hari |
|---|---|---|---|
| Mahasiswa | 3 koleksi | 7 hari | - |
| Dosen | 5 koleksi | 14 hari | - |
| Buku | - | - | Rp1.000 |
| Skripsi | - | - | Rp3.000 |

## Struktur package
- `model`   : class entitas (Anggota, Mahasiswa, Dosen, Koleksi, Buku, Skripsi, Petugas, Peminjaman, DetailPeminjaman)
- `dao`     : akses database (Dao&lt;T&gt;, AnggotaDao, KoleksiDao, PeminjamanDao, ...)
- `service` : aturan bisnis (PeminjamanService, ...)
- `view`    : jendela dan halaman GUI Swing (LoginForm, MenuUtama, Halaman, FormAnggota, ...)
- `view.komponen` : komponen tampilan bergaya (Tema, Ikon, TombolBerwarna, TombolTab, KartuBulat, JudulBar, KolomTeks, Gaya)
- `util`    : class bantu (Koneksi, Pesan, Format, UiHelper)

## Dokumen rancangan (folder `docs/`)
- `docs/rancangan-hari1.md`: deskripsi kasus, aturan bisnis, class, tabel, dan rencana per hari
- `docs/diagram/SIPerpus_ClassDiagram.mdj` dan `.png`: Class Diagram (buka dengan StarUML)
- `docs/diagram/SIPerpus_ERD.mdj` dan `.png`: ERD 5 tabel (buka dengan StarUML)
- `docs/gambar/`: tangkapan layar aplikasi (login, anggota, koleksi, transaksi, laporan, PDF)

## Pengujian black-box
File `src/test/java/id/umk/siperpus/UjiBlackBox.java` berisi 12 kasus uji otomatis
(sama dengan tabel 7.1 di template, termasuk laporan tambahan L3 dan L4). Data yang diubah saat uji dikembalikan seperti semula.

1. Import ulang `sql/siperpus.sql` agar data contoh masih asli.
2. Jalankan dari VS Code (buka file, klik **Run** di atas `main`), atau:
   ```powershell
   mvn test-compile exec:java "-Dexec.mainClass=id.umk.siperpus.UjiBlackBox" "-Dexec.classpathScope=test"
   ```
3. Hasil yang diharapkan: `12 lulus, 0 gagal dari 12 kasus uji.`
