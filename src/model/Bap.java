package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Bap {
    private String periode;
    private String kodeMk;
    private int pertemuanKe;
    private String dosenPengajar;
    private String materi;
    private String metode;
    private String tugas;
    private String catatan;
    private String lampiranFile;
    private String waktuPengesahan;
    private int hadir;
    private int sakit;
    private int izin;
    private int alfa;
    private boolean diserahkanKeBpap;
    private String statusRps;
    private String catatanKlarifikasiRps;
    private List<String> nimKonfirmasi;
    private Map<String, String> statusPresensiMahasiswa; // NIM -> h/s/i/a

    public Bap(String periode, String kodeMk, int pertemuanKe, String dosenPengajar,
               String materi, String metode, String tugas, String catatan,
               String lampiranFile, String waktuPengesahan,
               int hadir, int sakit, int izin, int alfa,
               boolean diserahkanKeBpap, String statusRps, String catatanKlarifikasiRps) {
        this.periode = periode;
        this.kodeMk = kodeMk;
        this.pertemuanKe = pertemuanKe;
        this.dosenPengajar = dosenPengajar;
        this.materi = materi;
        this.metode = metode;
        this.tugas = tugas;
        this.catatan = catatan;
        this.lampiranFile = lampiranFile;
        this.waktuPengesahan = waktuPengesahan;
        this.hadir = hadir;
        this.sakit = sakit;
        this.izin = izin;
        this.alfa = alfa;
        this.diserahkanKeBpap = diserahkanKeBpap;
        this.statusRps = statusRps;
        this.catatanKlarifikasiRps = (catatanKlarifikasiRps == null || catatanKlarifikasiRps.isBlank()) ? "-" : catatanKlarifikasiRps;
        this.nimKonfirmasi = new ArrayList<>();
        this.statusPresensiMahasiswa = new LinkedHashMap<>();
    }

    public String getPeriode() { return periode; }
    public String getKodeMk() { return kodeMk; }
    public int getPertemuanKe() { return pertemuanKe; }
    public String getDosenPengajar() { return dosenPengajar; }
    public String getMateri() { return materi; }
    public String getMetode() { return metode; }
    public String getTugas() { return tugas; }
    public String getCatatan() { return catatan; }
    public String getLampiranFile() { return lampiranFile; }
    public String getWaktuPengesahan() { return waktuPengesahan; }
    public int getHadir() { return hadir; }
    public int getSakit() { return sakit; }
    public int getIzin() { return izin; }
    public int getAlfa() { return alfa; }
    public boolean isDiserahkanKeBpap() { return diserahkanKeBpap; }
    public String getStatusRps() { return statusRps; }
    public String getCatatanKlarifikasiRps() { return catatanKlarifikasiRps; }
    public List<String> getNimKonfirmasi() { return nimKonfirmasi; }
    public Map<String, String> getStatusPresensiMahasiswa() { return statusPresensiMahasiswa; }

    public void setStatusPresensiPerMahasiswa(String nim, String statusHuruf) {
        this.statusPresensiMahasiswa.put(nim, statusHuruf.toLowerCase());
    }

    public String getKodeStatusMahasiswa(String nim) {
        return statusPresensiMahasiswa.getOrDefault(nim, "-");
    }

    public String getLabelStatusMahasiswa(String nim) {
        String kode = getKodeStatusMahasiswa(nim);
        switch (kode) {
            case "h": return "HADIR";
            case "s": return "SAKIT";
            case "i": return "IZIN";
            case "a": return "ALFA";
            default:  return "BELUM DIABSEN";
        }
    }

    public boolean apakahMahasiswaHadir(String nim) {
        return "h".equalsIgnoreCase(getKodeStatusMahasiswa(nim));
    }

    public void serahkanKeBpap() {
        this.diserahkanKeBpap = true;
    }

    private void pastikanBelumTerkunci() {
        if (diserahkanKeBpap) {
            throw new IllegalStateException("BAP Pertemuan ke-" + pertemuanKe + " sudah diserahkan ke BPAP dan tidak dapat diedit lagi!");
        }
    }

    public void setDosenPengajar(String dosenPengajar) {
        pastikanBelumTerkunci();
        this.dosenPengajar = dosenPengajar;
    }

    public void setMateri(String materi) {
        pastikanBelumTerkunci();
        this.materi = materi;
    }

    public void setMetode(String metode) {
        pastikanBelumTerkunci();
        this.metode = metode;
    }

    public void setTugas(String tugas) {
        pastikanBelumTerkunci();
        this.tugas = tugas;
    }

    public void setCatatan(String catatan) {
        pastikanBelumTerkunci();
        this.catatan = catatan;
    }

    public void setLampiranFile(String lampiranFile) {
        pastikanBelumTerkunci();
        this.lampiranFile = lampiranFile;
    }

    public void setWaktuPengesahan(String waktuPengesahan) {
        pastikanBelumTerkunci();
        this.waktuPengesahan = waktuPengesahan;
    }

    public void setEvaluasiRps(String statusRps, String catatanKlarifikasiRps) {
        pastikanBelumTerkunci();
        this.statusRps = statusRps;
        this.catatanKlarifikasiRps = (catatanKlarifikasiRps == null || catatanKlarifikasiRps.isBlank()) ? "-" : catatanKlarifikasiRps;
    }

    public void setRekapPresensiSesi(int hadir, int sakit, int izin, int alfa) {
        pastikanBelumTerkunci();
        this.hadir = hadir;
        this.sakit = sakit;
        this.izin = izin;
        this.alfa = alfa;
    }

    public void tambahKonfirmasiMahasiswa(String nim) {
        if (!nimKonfirmasi.contains(nim)) {
            nimKonfirmasi.add(nim);
        }
    }

    public void validasiWajib() {
        if (materi == null || materi.isBlank()) {
            throw new IllegalArgumentException("Realisasi materi wajib diisi.");
        }
        if (metode == null || metode.isBlank()) {
            throw new IllegalArgumentException("Metode pembelajaran wajib diisi.");
        }
    }
}