# SIPerpus - Sistem Informasi Perpustakaan Prodi

Proyek UAS Praktek Pemrograman Berorientasi Obyek (SOB213), Universitas Muria Kudus.

- Nama: Muhammad Rafi Mujib
- NIM: 202553082
- Varian kasus: 2 (Perpustakaan prodi)

## Teknologi
Java (JDK 17+), Maven, Swing, MySQL/MariaDB (JDBC), OpenPDF.

## Cara menjalankan
1. Pastikan JDK dan Maven sudah terpasang (`java -version`, `mvn -version`).
2. Compile: `mvn clean compile`
3. Jalankan: `mvn exec:java`

## Konfigurasi MySQL
*(diisi pada Hari 2: import `sql/siperpus.sql`, lalu atur `src/main/resources/db.properties`)*

## Struktur package
- `model`   : class entitas (Anggota, Koleksi, Peminjaman, dll.)
- `dao`     : akses database
- `service` : aturan bisnis
- `view`    : form GUI Swing
- `util`    : class bantu

## Dokumen rancangan (folder `docs/`)
- `docs/rancangan-hari1.md`: deskripsi kasus, aturan bisnis, class, tabel, dan rencana per hari
- `docs/diagram/SIPerpus_ClassDiagram.mdj` dan `.png`: Class Diagram (buka dengan StarUML)
- `docs/diagram/SIPerpus_ERD.mdj` dan `.png`: ERD 5 tabel (buka dengan StarUML)
