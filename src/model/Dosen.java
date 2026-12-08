package model;

public class Dosen extends Pengguna {
    private String nidn;

    public Dosen(String id, String nama, String nidn, String password) {
        super(id, nama, "Dosen", password);
        this.nidn = nidn;
    }

    public String getNidn() { return nidn; }

    @Override
    public String getRingkasanRole() {
        return "Nama: " + getNama() + " | Role: " + getRole() + " | NIDN: " + nidn;
    }
}