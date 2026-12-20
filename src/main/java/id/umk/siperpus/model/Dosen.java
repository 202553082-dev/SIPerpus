package id.umk.siperpus.model;

public class Dosen extends Anggota {
    private String nidn;
    private String unit;

    public Dosen() {
        super();
    }

    public Dosen(int id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        if (nidn == null || !nidn.matches("\\d{8,12}")) {
            throw new IllegalArgumentException("NIDN harus berupa angka 8-12 digit.");
        }
        this.nidn = nidn;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Unit tidak boleh kosong.");
        }
        this.unit = unit.trim();
    }

    @Override
    public int getBatasPinjam() {
        return 5;
    }

    @Override
    public int getLamaPinjam() {
        return 14;
    }

    @Override
    public String getNomorInduk() {
        return nidn;
    }

    @Override
    public String getProdiUnit() {
        return unit;
    }

    @Override
    public String getJenis() {
        return "Dosen";
    }
}
