package id.umk.siperpus.model;

/** Superclass abstract untuk anggota perpustakaan. */
public abstract class Anggota {
    private int id;
    private String nama;
    private String noHp;

    public Anggota() {
    }

    public Anggota(int id, String nama, String noHp) {
        setId(id);
        setNama(nama);
        setNoHp(noHp);
    }

    // Overloading constructor: anggota baru belum punya id
    public Anggota(String nama, String noHp) {
        this(0, nama, noHp);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID tidak boleh negatif.");
        }
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama anggota tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 8-15 digit.");
        }
        this.noHp = noHp;
    }

    /** Batas jumlah koleksi yang boleh dipinjam sekaligus. */
    public abstract int getBatasPinjam();

    /** Lama peminjaman dalam hari. */
    public abstract int getLamaPinjam();

    /** Jenis anggota, dipakai sebagai nilai kolom "jenis" di tabel. */
    public abstract String getJenis();

    /** NIM untuk mahasiswa, NIDN untuk dosen (kolom nomor_induk). */
    public abstract String getNomorInduk();

    /** Prodi untuk mahasiswa, unit untuk dosen (kolom prodi_unit). */
    public abstract String getProdiUnit();

    @Override
    public String toString() {
        return getJenis() + " - " + nama;
    }
}
