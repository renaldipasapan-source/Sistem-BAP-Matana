package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MataKuliah {
    private String kodeMk;
    private String namaMk;
    private int sks;
    private int targetPertemuan;
    private Map<Integer, List<String>> topikRpsPerPertemuan;

    public MataKuliah(String kodeMk, String namaMk, int sks, int targetPertemuan) {
        setKodeMk(kodeMk);
        setNamaMk(namaMk);
        setSks(sks);
        this.targetPertemuan = targetPertemuan;
        this.topikRpsPerPertemuan = new LinkedHashMap<>();
    }

    public String getKodeMk() { return kodeMk; }
    public String getNamaMk() { return namaMk; }
    public int getSks() { return sks; }
    public int getTargetPertemuan() { return targetPertemuan; }

    public void tambahTopikRps(int pertemuanKe, List<String> topik) {
        this.topikRpsPerPertemuan.put(pertemuanKe, topik);
    }

    public List<String> getTopikRps(int pertemuanKe) {
        if (topikRpsPerPertemuan.containsKey(pertemuanKe)) {
            return topikRpsPerPertemuan.get(pertemuanKe);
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
            if (lowerMateri.contains(topik.trim().toLowerCase())) {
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