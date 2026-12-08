package model;

public class Mahasiswa extends Pengguna {
    private String nim;
    private int[] totalHadir = new int[3];
    private int[] totalSakit = new int[3];
    private int[] totalIzin  = new int[3];
    private int[] totalAlfa  = new int[3];

    public Mahasiswa(String id, String nama, String nim, String password) {
        super(id, nama, "Mahasiswa", password);
        this.nim = nim;
    }

    public String getNim() { return nim; }
    public int getTotalHadir(int indexMk) { return totalHadir[indexMk]; }
    public int getTotalSakit(int indexMk) { return totalSakit[indexMk]; }
    public int getTotalIzin(int indexMk)  { return totalIzin[indexMk]; }
    public int getTotalAlfa(int indexMk)  { return totalAlfa[indexMk]; }

    public void setRekapPresensi(int indexMk, int h, int s, int iz, int a) {
        if (indexMk < 0 || indexMk >= totalHadir.length) {
            throw new IllegalArgumentException("Indeks mata kuliah tidak valid: " + indexMk);
        }
        if (h < 0 || s < 0 || iz < 0 || a < 0) {
            throw new IllegalArgumentException("Jumlah presensi tidak boleh negatif.");
        }
        totalHadir[indexMk] = h;
        totalSakit[indexMk] = s;
        totalIzin[indexMk]  = iz;
        totalAlfa[indexMk]  = a;
    }

    public void catatPresensi(int indexMk, char status) {
        catatPresensi(indexMk, String.valueOf(status));
    }

    public void catatPresensi(int indexMk, String status) {
        if (indexMk < 0 || indexMk >= totalHadir.length) {
            throw new IllegalArgumentException("Indeks mata kuliah tidak valid.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status presensi tidak boleh kosong.");
        }
        switch (status.toLowerCase()) {
            case "h": totalHadir[indexMk]++; break;
            case "s": totalSakit[indexMk]++; break;
            case "i": totalIzin[indexMk]++; break;
            case "a": totalAlfa[indexMk]++; break;
            default: throw new IllegalArgumentException("Status harus h, s, i, atau a.");
        }
    }

    public boolean memenuhiSyaratUjian(int indexMk) {
        return totalAlfa[indexMk] <= 3;
    }

    @Override
    public String getRingkasanRole() {
        return "Nama: " + getNama() + " | Role: " + getRole() + " | NIM: " + nim;
    }
}