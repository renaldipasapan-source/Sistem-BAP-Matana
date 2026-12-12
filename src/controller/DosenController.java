package controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.*;
import repository.CsvBapService;
import repository.CsvPresensiService;
import view.DosenView;

public class DosenController {
    private final DosenView view;
    private final CsvBapService bapRepo;
    private final CsvPresensiService presensiRepo;
    private final List<MataKuliah> daftarMk;
    private final List<Mahasiswa> daftarMahasiswa;
    private final List<Bap> daftarBap;
    private final Map<String, Integer> totalPertemuanPerMk;
    private final String periodeAktif;

    public DosenController(DosenView view, CsvBapService bapRepo, CsvPresensiService presensiRepo,
                           List<MataKuliah> daftarMk, List<Mahasiswa> daftarMahasiswa,
                           List<Bap> daftarBap, Map<String, Integer> totalPertemuanPerMk, String periodeAktif) {
        this.view = view;
        this.bapRepo = bapRepo;
        this.presensiRepo = presensiRepo;
        this.daftarMk = daftarMk;
        this.daftarMahasiswa = daftarMahasiswa;
        this.daftarBap = daftarBap;
        this.totalPertemuanPerMk = totalPertemuanPerMk;
        this.periodeAktif = periodeAktif;
    }

    public void handle(Dosen dosen) {
        boolean aktif = true;
        while (aktif) {
            String pilihan = view.tampilkanMenuDosen();
            switch (pilihan) {
                case "1":
                    view.tampilkanDaftarKelas(daftarMk, totalPertemuanPerMk);
                    break;
                case "2":
                    bukaPertemuanDanIsiEditBap(dosen);
                    break;
                case "3":
                    tambahMateriFileMandiri();
                    break;
                case "4":
                    mengabsenMahasiswaMandiri();
                    break;
                case "5":
                    serahkanBapKeBpap();
                    break;
                case "6":
                    view.tampilkanRekapBap(daftarMk, daftarBap);
                    break;
                case "7":
                    aktif = false;
                    break;
                default:
                    view.tampilkanPesan("[!] Pilihan menu tidak valid. Masukkan angka 1 sampai 7.");
            }
        }
    }

    private void bukaPertemuanDanIsiEditBap(Dosen dosen) {
        view.tampilkanDaftarKelas(daftarMk, totalPertemuanPerMk);
        int mkIdx = view.bacaPilihanAngka("Pilih nomor mata kuliah (1-" + daftarMk.size() + "): ", 1, daftarMk.size()) - 1;
        MataKuliah mk = daftarMk.get(mkIdx);

        int terlaksana = totalPertemuanPerMk.getOrDefault(mk.getKodeMk(), 0);
        int maxPilihan = Math.min(terlaksana + 1, mk.getTargetPertemuan());
        int pertemuanKe = view.bacaPilihanAngka(
                "Pilih pertemuan ke- (1-" + maxPilihan + ", ketik " + (terlaksana + 1) + " untuk pertemuan baru): ",
                1, maxPilihan);

        Bap bapLama = cariBap(mk.getKodeMk(), pertemuanKe);

        if (bapLama != null && bapLama.isDiserahkanKeBpap()) {
            view.tampilkanPesan("\n[DITOLAK] BAP " + mk.getNamaMk() + " Pertemuan ke-" + pertemuanKe
                    + " sudah diserahkan ke BPAP dan TERKUNCI permanen. Tidak dapat diedit lagi!");
            return;
        }

        boolean modeEdit = (bapLama != null);
        view.tampilkanPesan(modeEdit
                ? "\n=== EDIT BAP: " + mk.getNamaMk() + " (Pertemuan ke-" + pertemuanKe + ") ==="
                : "\n=== ISI BAP BARU: " + mk.getNamaMk() + " (Pertemuan ke-" + pertemuanKe + ") ===");

        String dosenPengajar = modeEdit ? bapLama.getDosenPengajar() : dosen.getNama();
        if (view.bacaYaTidak("Apakah dosen utama berhalangan hadir dan digantikan dosen lain?")) {
            String pengganti = view.bacaTeks("Masukkan nama dosen pengganti: ");
            if (!pengganti.isBlank()) {
                dosenPengajar = pengganti + " (Pengganti " + dosen.getNama() + ")";
            }
        }

        String targetRps = mk.getRingkasanRps(pertemuanKe);
        view.tampilkanPesan("\n[TARGET RPS PERTEMUAN KE-" + pertemuanKe + "] " + targetRps);

        String rencanaRps = "";
        if (view.bacaYaTidak("Gunakan topik RPS di atas sebagai dasar pengisian materi?")) {
            rencanaRps = targetRps;
        }

        String materi = "", metode = "", tugas = "", catatan = "";
        String lampiranFile = modeEdit ? bapLama.getLampiranFile() : "Tidak ada";
        String statusRps = "SESUAI_RPS";
        String klarifikasiRps = "-";
        boolean valid = false;

        while (!valid) {
            if (!rencanaRps.isBlank()) {
                String tambahan = view.bacaTeks("Realisasi materi (tekan Enter jika persis RPS, atau ketik topik lengkap/tambahan): ");
                materi = tambahan.isBlank() ? rencanaRps : tambahan;
            } else {
                materi = view.bacaTeks("Isi realisasi materi (pisahkan dengan koma jika lebih dari 1 topik): ");
            }

            metode = view.bacaTeks("Metode pembelajaran (contoh: Ceramah / Praktikum / Diskusi): ");
            tugas = view.bacaTeks("Tugas / evaluasi (ketik '-' jika tidak ada): ");
            catatan = view.bacaTeks("Catatan perkuliahan: ");

            if (view.bacaYaTidak("Apakah ingin melampirkan nama file materi?")) {
                String fileInput = view.bacaTeks("Masukkan nama file materi (contoh: Modul_Pertemuan1.pdf): ");
                if (!fileInput.isBlank()) lampiranFile = fileInput;
            }

            if (materi.isBlank() || metode.isBlank()) {
                view.tampilkanPesan("[!] Realisasi materi dan metode pembelajaran wajib diisi!");
                continue;
            }

            statusRps = mk.evaluasiKesesuaianRps(pertemuanKe, materi);
            if (statusRps.equals("KURANG_DARI_RPS")) {
                view.tampilkanPesan("\n[PERINGATAN] Realisasi materi KURANG dari target RPS (" + targetRps + ")!");
                view.tampilkanPesan("Catatan: Materi yang kurang dari RPS akan ditanyakan oleh pihak BPAP.");
                if (view.bacaYaTidak("Apakah Anda ingin memperbaiki isian materi agar sesuai RPS?")) {
                    continue;
                }
                while (klarifikasiRps.equals("-") || klarifikasiRps.isBlank()) {
                    klarifikasiRps = view.bacaTeks("Wajib isi alasan untuk BPAP mengapa materi kurang dari RPS: ");
                }
            } else if (statusRps.equals("LEBIH_DARI_RPS")) {
                view.tampilkanPesan("\n[SANGAT BAGUS] Realisasi materi MELEBIHI target RPS (ada materi pengayaan)!");
                klarifikasiRps = "Melebihi target RPS (Pengayaan materi)";
            } else {
                view.tampilkanPesan("\n[SESUAI] Realisasi materi sudah sesuai dengan target RPS.");
                klarifikasiRps = "Sesuai target RPS";
            }

            valid = true;
        }

        int h = modeEdit ? bapLama.getHadir() : 0;
        int s = modeEdit ? bapLama.getSakit() : 0;
        int iz = modeEdit ? bapLama.getIzin() : 0;
        int a = modeEdit ? bapLama.getAlfa() : 0;
        List<Character> statusBaru = new ArrayList<>();
        boolean isiAbsen = !modeEdit || view.bacaYaTidak("Apakah ingin memperbarui absensi mahasiswa pada pertemuan ini?");

        if (isiAbsen) {
            view.tampilkanPesan("\n--- INPUT KEHADIRAN MAHASISWA ---");
            h = 0; s = 0; iz = 0; a = 0;
            for (Mahasiswa m : daftarMahasiswa) {
                char st = view.bacaStatusPresensi(m);
                statusBaru.add(st);
                if (st == 'h') h++;
                else if (st == 's') s++;
                else if (st == 'i') iz++;
                else if (st == 'a') a++;
            }
        }

        view.tampilkanTinjauanBap(mk, pertemuanKe, dosenPengajar, materi, statusRps, klarifikasiRps,
                metode, tugas, catatan, lampiranFile, h, s, iz, a);
        if (!view.bacaYaTidak("Simpan dan sahkan BAP pertemuan ini?")) {
            view.tampilkanPesan("[INFO] Pengesahan dibatalkan.");
            return;
        }

        boolean langsungSerahkanBpap = view.bacaYaTidak("Langsung serahkan BAP ke BPAP sekarang? (Jika Ya, BAP langsung terkunci permanen)");
        String waktuSah = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        simpanBapDanPresensi(mk, bapLama, pertemuanKe, dosenPengajar, materi, metode, tugas, catatan,
                lampiranFile, waktuSah, h, s, iz, a, isiAbsen, statusBaru,
                langsungSerahkanBpap, statusRps, klarifikasiRps);
    }

    private void tambahMateriFileMandiri() {
        view.tampilkanDaftarKelas(daftarMk, totalPertemuanPerMk);
        int mkIdx = view.bacaPilihanAngka("Pilih nomor mata kuliah (1-" + daftarMk.size() + "): ", 1, daftarMk.size()) - 1;
        MataKuliah mk = daftarMk.get(mkIdx);
        int terlaksana = totalPertemuanPerMk.getOrDefault(mk.getKodeMk(), 0);

        if (terlaksana == 0) {
            view.tampilkanPesan("[INFO] Belum ada pertemuan yang tersimpan untuk mata kuliah ini.");
            return;
        }

        int pert = view.bacaPilihanAngka("Pilih pertemuan ke- (1-" + terlaksana + "): ", 1, terlaksana);
        Bap target = cariBap(mk.getKodeMk(), pert);
        if (target == null) return;

        if (target.isDiserahkanKeBpap()) {
            view.tampilkanPesan("[DITOLAK] BAP pertemuan ini sudah diserahkan ke BPAP dan tidak dapat diubah lagi!");
            return;
        }

        String fileBaru = view.bacaTeks("Masukkan nama file materi baru: ");
        if (fileBaru.isBlank()) return;

        String gabungan = target.getLampiranFile().equals("Tidak ada")
                ? fileBaru : target.getLampiranFile() + ", " + fileBaru;
        target.setLampiranFile(gabungan);

        try {
            bapRepo.save(daftarBap);
            view.tampilkanPesan("[BERHASIL] File materi berhasil ditambahkan ke pertemuan ke-" + pert + ".");
        } catch (IOException e) {
            view.tampilkanPesan("[ERROR] Gagal menyimpan: " + e.getMessage());
        }
    }

    private void mengabsenMahasiswaMandiri() {
        view.tampilkanDaftarKelas(daftarMk, totalPertemuanPerMk);
        int mkIdx = view.bacaPilihanAngka("Pilih nomor mata kuliah (1-" + daftarMk.size() + "): ", 1, daftarMk.size()) - 1;
        MataKuliah mk = daftarMk.get(mkIdx);
        int terlaksana = totalPertemuanPerMk.getOrDefault(mk.getKodeMk(), 0);

        if (terlaksana == 0) {
            view.tampilkanPesan("[INFO] Belum ada pertemuan yang dibuka untuk mata kuliah ini.");
            return;
        }

        int pert = view.bacaPilihanAngka("Pilih pertemuan ke- (1-" + terlaksana + "): ", 1, terlaksana);
        Bap target = cariBap(mk.getKodeMk(), pert);
        if (target == null) return;

        if (target.isDiserahkanKeBpap()) {
            view.tampilkanPesan("[DITOLAK] BAP pertemuan ini sudah diserahkan ke BPAP sehingga absensi terkunci!");
            return;
        }

        view.tampilkanPesan("\n--- PERBARUI KEHADIRAN MAHASISWA (PERTEMUAN KE-" + pert + ") ---");
        int h = 0, s = 0, iz = 0, a = 0;
        for (Mahasiswa m : daftarMahasiswa) {
            char st = view.bacaStatusPresensi(m);
            target.setStatusPresensiPerMahasiswa(m.getNim(), String.valueOf(st));
            if (st == 'h') h++;
            else if (st == 's') s++;
            else if (st == 'i') iz++;
            else if (st == 'a') a++;
        }
        target.setRekapPresensiSesi(h, s, iz, a);
        hitungUlangRekapPresensiSemuaMahasiswa();

        try {
            bapRepo.save(daftarBap);
            presensiRepo.simpanSemuaPresensi(daftarMahasiswa, daftarMk);
            view.tampilkanPesan("[BERHASIL] Data presensi mahasiswa berhasil diperbarui.");
        } catch (IOException e) {
            view.tampilkanPesan("[ERROR] Gagal menyimpan: " + e.getMessage());
        }
    }

    private void serahkanBapKeBpap() {
        view.tampilkanDaftarKelas(daftarMk, totalPertemuanPerMk);
        int mkIdx = view.bacaPilihanAngka("Pilih nomor mata kuliah (1-" + daftarMk.size() + "): ", 1, daftarMk.size()) - 1;
        MataKuliah mk = daftarMk.get(mkIdx);
        int terlaksana = totalPertemuanPerMk.getOrDefault(mk.getKodeMk(), 0);

        if (terlaksana == 0) {
            view.tampilkanPesan("[INFO] Belum ada BAP pada mata kuliah ini.");
            return;
        }

        int pert = view.bacaPilihanAngka("Pilih pertemuan ke- yang akan diserahkan ke BPAP (1-" + terlaksana + "): ", 1, terlaksana);
        Bap target = cariBap(mk.getKodeMk(), pert);
        if (target == null) return;

        if (target.isDiserahkanKeBpap()) {
            view.tampilkanPesan("[INFO] BAP pertemuan ini memang sudah diserahkan ke BPAP sebelumnya.");
            return;
        }

        if (view.bacaYaTidak("Yakin serahkan BAP ini ke BPAP? Setelah diserahkan BAP terkunci dan TIDAK BISA diedit lagi")) {
            target.serahkanKeBpap();
            try {
                bapRepo.save(daftarBap);
                view.tampilkanPesan("[BERHASIL] BAP Pertemuan ke-" + pert + " telah diserahkan ke BPAP dan dikunci permanen!");
            } catch (IOException e) {
                view.tampilkanPesan("[ERROR] Gagal menyimpan status penyerahan: " + e.getMessage());
            }
        }
    }

    private void simpanBapDanPresensi(MataKuliah mk, Bap bapLama, int pertemuanKe, String dosenPengajar,
                                      String materi, String metode, String tugas, String catatan,
                                      String lampiranFile, String waktuSah,
                                      int h, int s, int iz, int a, boolean isiAbsen, List<Character> statusBaru,
                                      boolean serahkanBpap, String statusRps, String klarifikasiRps) {
        Bap bapDiproses;

        if (bapLama != null) {
            bapLama.setDosenPengajar(dosenPengajar);
            bapLama.setMateri(materi);
            bapLama.setMetode(metode);
            bapLama.setTugas(tugas);
            bapLama.setCatatan(catatan);
            bapLama.setLampiranFile(lampiranFile);
            bapLama.setWaktuPengesahan(waktuSah);
            bapLama.setEvaluasiRps(statusRps, klarifikasiRps);
            bapLama.setRekapPresensiSesi(h, s, iz, a);
            if (isiAbsen) {
                for (int i = 0; i < daftarMahasiswa.size(); i++) {
                    bapLama.setStatusPresensiPerMahasiswa(daftarMahasiswa.get(i).getNim(), String.valueOf(statusBaru.get(i)));
                }
            }
            if (serahkanBpap) bapLama.serahkanKeBpap();
            bapDiproses = bapLama;
        } else {
            bapDiproses = new Bap(periodeAktif, mk.getKodeMk(), pertemuanKe, dosenPengajar,
                    materi, metode, tugas, catatan, lampiranFile, waktuSah, h, s, iz, a,
                    serahkanBpap, statusRps, klarifikasiRps);
            for (int i = 0; i < daftarMahasiswa.size(); i++) {
                bapDiproses.setStatusPresensiPerMahasiswa(daftarMahasiswa.get(i).getNim(), String.valueOf(statusBaru.get(i)));
            }
        }
        bapDiproses.validasiWajib();

        boolean tersimpan = false;
        while (!tersimpan) {
            try {
                if (bapLama == null) {
                    int saatIni = totalPertemuanPerMk.getOrDefault(mk.getKodeMk(), 0);
                    totalPertemuanPerMk.put(mk.getKodeMk(), saatIni + 1);
                    daftarBap.add(bapDiproses);
                }
                hitungUlangRekapPresensiSemuaMahasiswa();
                bapRepo.save(daftarBap);
                presensiRepo.simpanSemuaPresensi(daftarMahasiswa, daftarMk);
                tersimpan = true;
                view.tampilkanPesan("\n[BERHASIL] BAP tersimpan! Status: "
                        + (serahkanBpap ? "DISERAHKAN KE BPAP (TERKUNCI)" : "DISAHKAN DOSEN (MASIH BISA DIEDIT)"));
            } catch (IOException e) {
                view.tampilkanPesan("[ERROR] Gagal menyimpan: " + e.getMessage());
                if (!view.bacaYaTidak("Coba simpan kembali?")) {
                    break;
                }
            }
        }
    }

    private void hitungUlangRekapPresensiSemuaMahasiswa() {
        for (Mahasiswa m : daftarMahasiswa) {
            for (MataKuliah mk : daftarMk) {
                int h = 0, s = 0, iz = 0, a = 0;
                String kodeMk = mk.getKodeMk();
                for (Bap b : daftarBap) {
                    if (b.getKodeMk().equals(kodeMk)) {
                        String st = b.getKodeStatusMahasiswa(m.getNim());
                        if ("h".equals(st)) h++;
                        else if ("s".equals(st)) s++;
                        else if ("i".equals(st)) iz++;
                        else if ("a".equals(st)) a++;
                    }
                }
                m.setRekapPresensi(kodeMk, h, s, iz, a);
            }
        }
    }

    private Bap cariBap(String kodeMk, int pertemuanKe) {
        for (Bap b : daftarBap) {
            if (b.getKodeMk().equals(kodeMk) && b.getPertemuanKe() == pertemuanKe) {
                return b;
            }
        }
        return null;
    }
}