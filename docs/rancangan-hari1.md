# Rancangan SIPerpus (Hari 1)

Varian kasus: digit 2, perpustakaan program studi.
Nama: Muhammad Rafi Mujib, NIM 202553082.

## Deskripsi singkat
SIPerpus dipakai petugas perpustakaan prodi untuk mengelola data anggota
(mahasiswa dan dosen) dan data koleksi (buku dan skripsi). Petugas login,
lalu mencatat peminjaman satu anggota yang berisi satu atau beberapa koleksi.
Saat koleksi dikembalikan, sistem menghitung denda keterlambatan dan
mengembalikan stok. Laporan: bukti peminjaman (L1) dan rekap per anggota
dalam satu periode (L2).

## Aturan bisnis per subclass
| Subclass  | Superclass | Method yang di-override              | Aturan |
|-----------|------------|--------------------------------------|--------|
| Mahasiswa | Anggota    | getBatasPinjam(), getLamaPinjam()    | Maksimal 3 koleksi, lama pinjam 7 hari |
| Dosen     | Anggota    | getBatasPinjam(), getLamaPinjam()    | Maksimal 5 koleksi, lama pinjam 14 hari |
| Buku      | Koleksi    | hitungDenda(hariTerlambat, jumlah)   | Rp1.000 per eksemplar per hari |
| Skripsi   | Koleksi    | hitungDenda(hariTerlambat, jumlah)   | Rp3.000 per eksemplar per hari |

## Class dan relasi
- `Anggota` (abstract) diturunkan menjadi `Mahasiswa` dan `Dosen`.
- `Koleksi` (abstract) diturunkan menjadi `Buku` dan `Skripsi`.
- `Peminjaman` berisi banyak `DetailPeminjaman` (composition).
- `Peminjaman` mengacu ke satu `Anggota` (aggregation) dan satu `Petugas` (association).
- `DetailPeminjaman` mengacu ke satu `Koleksi`.

Diagram lengkap ada di folder `diagram/`:
- `SIPerpus_ClassDiagram.mdj` dan `.png` (Class Diagram, StarUML)
- `SIPerpus_ERD.mdj` dan `.png` (ERD, StarUML)

## Tabel database (MySQL, InnoDB)
| Tabel             | Kunci                         | Keterangan |
|-------------------|-------------------------------|------------|
| petugas           | PK id_petugas                 | Akun login petugas |
| anggota           | PK id_anggota, UNIQUE nomor_induk | Kolom `jenis` membedakan Mahasiswa/Dosen |
| koleksi           | PK kode                       | Kolom `jenis` membedakan Buku/Skripsi; `penerbit` dan `prodi` boleh NULL |
| peminjaman        | PK no_peminjaman, FK id_anggota, FK id_petugas | Header transaksi, status DIPINJAM/SELESAI |
| detail_peminjaman | PK id_detail, FK no_peminjaman, FK kode_koleksi | Baris koleksi yang dipinjam, tanggal kembali, denda |

## Rencana pengerjaan
| Hari | Target |
|------|--------|
| 1 | Setup proyek Maven, class model, Class Diagram dan ERD |
| 2 | Script SQL, koneksi JDBC, login, menu utama, CRUD Anggota |
| 3 | CRUD Koleksi, validasi, pencarian |
| 4 | Transaksi peminjaman master-detail (commit/rollback), pengembalian dan denda |
| 5 | Laporan L1 dan L2 (preview, cetak, PDF), exception handling, pengujian |
