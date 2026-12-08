package model;

public class BpapAdmin extends Pengguna {
    private String nip;

    public BpapAdmin(String id, String nama, String nip, String password) {
        super(id, nama, "BPAP / Admin", password);
        this.nip = nip;
    }

    public String getNip() { return nip; }

    @Override
    public String getRingkasanRole() {
        return "Nama: " + getNama() + " | Role: " + getRole() + " | NIP: " + nip;
    }
}