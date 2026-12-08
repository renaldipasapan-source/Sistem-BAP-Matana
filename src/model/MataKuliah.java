package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MataKuliah {
    private String kodeMk;
    private String namaMk;
    private int sks;
    private String[][] topikRpsPerPertemuan;

    public MataKuliah() {
        this.kodeMk = "";
        this.namaMk = "";
        this.sks = 0;
        this.topikRpsPerPertemuan = new String[16][];
    }

    public MataKuliah(String kodeMk, String namaMk, int sks, String[][] topikRpsPerPertemuan) {
        setKodeMk(kodeMk);
        setNamaMk(namaMk);
        setSks(sks);
        this.topikRpsPerPertemuan = (topikRpsPerPertemuan != null) ? topikRpsPerPertemuan : new String[16][];
    }

    public String getKodeMk() { return kodeMk; }
    public String getNamaMk() { return namaMk; }
    public int getSks() { return sks; }

    public List<String> getTopikRps(int pertemuanKe) {
        if (pertemuanKe >= 1 && pertemuanKe <= topikRpsPerPertemuan.length
                && topikRpsPerPertemuan[pertemuanKe - 1] != null) {
            return Arrays.asList(topikRpsPerPertemuan[pertemuanKe - 1]);
        }
        return List.of("Konsep Dasar Pertemuan " + pertemuanKe, "Implementasi Pertemuan " + pertemuanKe);
    }

    public String getRingkasanRps(int pertemuanKe) {
        return String.join(", ", getTopikRps(pertemuanKe));
    }

    public void setKodeMk(String kodeMk) {
        if (kodeMk == null || kodeMk.isBlank()) {
            throw new IllegalArgumentException("Kode mata kuliah tidak boleh kosong.");
        }
        this.kodeMk = kodeMk.trim();
    }

    public void setNamaMk(String namaMk) {
        if (namaMk == null || namaMk.isBlank()) {
            throw new IllegalArgumentException("Nama mata kuliah tidak boleh kosong.");
        }
        this.namaMk = namaMk.trim();
    }

    public void setSks(int sks) {
        if (sks < 1 || sks > 6) {
            throw new IllegalArgumentException("SKS harus antara 1 sampai 6.");
        }
        this.sks = sks;
    }

    public String evaluasiKesesuaianRps(int pertemuanKe, String realisasiMateri) {
        List<String> wajibRps = getTopikRps(pertemuanKe);
        String lowerMateri = realisasiMateri.toLowerCase();

        int terpenuhi = 0;
        for (String topik : wajibRps) {
            if (lowerMateri.contains(topik.toLowerCase())) {
                terpenuhi++;
            }
        }

        List<String> poinRealisasi = new ArrayList<>();
        for (String item : realisasiMateri.split("[,+]")) {
            if (!item.isBlank()) poinRealisasi.add(item.trim());
        }

        if (terpenuhi < wajibRps.size()) {
            return "KURANG_DARI_RPS";
        } else if (poinRealisasi.size() > wajibRps.size()) {
            return "LEBIH_DARI_RPS";
        } else {
            return "SESUAI_RPS";
        }
    }
}