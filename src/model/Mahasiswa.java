package model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Mahasiswa extends Pengguna {
    private String nim;
    private Map<String, Integer> totalHadir = new LinkedHashMap<>();
    private Map<String, Integer> totalSakit = new LinkedHashMap<>();
    private Map<String, Integer> totalIzin  = new LinkedHashMap<>();
    private Map<String, Integer> totalAlfa  = new LinkedHashMap<>();

    public Mahasiswa(String id, String nama, String nim, String password) {
        super(id, nama, "Mahasiswa", password);
        this.nim = nim;
    }

    public String getNim() { return nim; }
    public int getTotalHadir(String kodeMk) { return totalHadir.getOrDefault(kodeMk, 0); }
    public int getTotalSakit(String kodeMk) { return totalSakit.getOrDefault(kodeMk, 0); }
    public int getTotalIzin(String kodeMk)  { return totalIzin.getOrDefault(kodeMk, 0); }
    public int getTotalAlfa(String kodeMk)  { return totalAlfa.getOrDefault(kodeMk, 0); }

    public void setRekapPresensi(String kodeMk, int h, int s, int iz, int a) {
        if (kodeMk == null || kodeMk.isBlank()) {
            throw new IllegalArgumentException("Kode mata kuliah tidak valid.");
        }
        if (h < 0 || s < 0 || iz < 0 || a < 0) {
            throw new IllegalArgumentException("Jumlah presensi tidak boleh negatif.");
        }
        totalHadir.put(kodeMk, h);
        totalSakit.put(kodeMk, s);
        totalIzin.put(kodeMk, iz);
        totalAlfa.put(kodeMk, a);
    }

    public void catatPresensi(String kodeMk, String status) {
        if (kodeMk == null || kodeMk.isBlank()) {
            throw new IllegalArgumentException("Kode mata kuliah tidak valid.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status presensi tidak boleh kosong.");
        }
        switch (status.toLowerCase()) {
            case "h": totalHadir.put(kodeMk, getTotalHadir(kodeMk) + 1); break;
            case "s": totalSakit.put(kodeMk, getTotalSakit(kodeMk) + 1); break;
            case "i": totalIzin.put(kodeMk, getTotalIzin(kodeMk) + 1); break;
            case "a": totalAlfa.put(kodeMk, getTotalAlfa(kodeMk) + 1); break;
            default: throw new IllegalArgumentException("Status harus h, s, i, atau a.");
        }
    }

    public boolean memenuhiSyaratUjian(String kodeMk) {
        return getTotalAlfa(kodeMk) <= 3;
    }

    @Override
    public String getRingkasanRole() {
        return "Nama: " + getNama() + " | Role: " + getRole() + " | NIM: " + nim;
    }
}