package model;

public abstract class Pengguna {
    private String id;
    private String nama;
    private String role;
    private String password;

    public Pengguna(String id, String nama, String role, String password) {
        this.id = id;
        this.nama = nama;
        this.role = role;
        this.password = password;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getRole() { return role; }

    public boolean cekPassword(String inputPassword) {
        return inputPassword != null && this.password.equals(inputPassword);
    }

    public abstract String getRingkasanRole();
}