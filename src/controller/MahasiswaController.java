package controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.*;
import repository.CsvBapService;
import view.MahasiswaView;

public class MahasiswaController {
    private final MahasiswaView view;
    private final CsvBapService bapRepo;
    private final MataKuliah[] daftarMk;
    private final List<Bap> daftarBap;
    private final int[] targetPertemuanPerMk;

    public MahasiswaController(MahasiswaView view, CsvBapService bapRepo,
                               MataKuliah[] daftarMk, List<Bap> daftarBap,
                               int[] targetPertemuanPerMk) {
        this.view = view;
        this.bapRepo = bapRepo;
        this.daftarMk = daftarMk;
        this.daftarBap = daftarBap;
        this.targetPertemuanPerMk = targetPertemuanPerMk;
    }

    public void handle(Mahasiswa mhs) {
        boolean aktif = true;
        while (aktif) {
            String pilihan = view.tampilkanMenuMahasiswa();
            switch (pilihan) {
                case "1":
                    tampilkanBapDanKonfirmasi(mhs);
                    break;
                case "2":
                    view.tampilkanRekapPresensi(mhs, daftarMk, targetPertemuanPerMk);
                    break;
                case "3":
                    aktif = false;
                    break;
                default:
                    view.tampilkanPesan("[!] Pilihan menu tidak valid. Masukkan angka 1 sampai 3.");
            }
        }
    }

    private void tampilkanBapDanKonfirmasi(Mahasiswa mhs) {
        int mkIdx = view.pilihMataKuliah(daftarMk);
        MataKuliah mk = daftarMk[mkIdx];

        List<Bap> bapMatkul = new ArrayList<>();
        for (Bap b : daftarBap) {
            if (b.getKodeMk().equals(mk.getKodeMk())) {
                bapMatkul.add(b);
            }
        }

        if (bapMatkul.isEmpty()) {
            view.tampilkanPesan("[INFO] Belum ada BAP / materi yang diisi dosen untuk mata kuliah " + mk.getNamaMk() + ".");
            return;
        }

        int sesiIdx = view.pilihSesiBap(mk, bapMatkul);
        Bap bapDipilih = bapMatkul.get(sesiIdx);

        // Tampilkan detail BAP beserta status kehadiran mahasiswa pada pertemuan tersebut
        view.tampilkanDetailBapReadOnly(bapDipilih, mhs);

        // Aturan: Mahasiswa yang Sakit, Izin, atau Alfa tidak boleh mengonfirmasi kesesuaian materi
        if (!bapDipilih.apakahMahasiswaHadir(mhs.getNim())) {
            view.tampilkanPesan("[INFO] Anda tidak dapat mengonfirmasi kesesuaian materi karena status kehadiran Anda pada pertemuan ini adalah "
                    + bapDipilih.getLabelStatusMahasiswa(mhs.getNim()) + " (tidak mengikuti perkuliahan).");
            return;
        }

        if (bapDipilih.getNimKonfirmasi().contains(mhs.getNim())) {
            view.tampilkanPesan("[INFO] Anda sudah mengonfirmasi kesesuaian materi untuk pertemuan ini.");
            return;
        }

        if (!view.bacaYaTidak("Apakah Anda ingin mengonfirmasi kesesuaian materi sesi ini?")) {
            view.tampilkanPesan("[INFO] Konfirmasi dilewati.");
            return;
        }

        while (true) {
            view.tampilkanPesan("\n--- FORM KONFIRMASI KESESUAIAN MATERI ---");
            String persetujuan = view.bacaTeks("Ketik 'SETUJU' untuk mengonfirmasi kesesuaian materi: ");
            String kredensial = view.bacaTeks("Masukkan ulang Password akun Anda sebagai verifikasi: ");

            if (persetujuan.equalsIgnoreCase("SETUJU") && mhs.cekPassword(kredensial)) {
                bapDipilih.tambahKonfirmasiMahasiswa(mhs.getNim());
                try {
                    bapRepo.save(daftarBap);
                    view.tampilkanPesan("[BERHASIL] Konfirmasi kesesuaian materi berhasil disimpan.");
                } catch (IOException e) {
                    view.tampilkanPesan("[ERROR] Gagal menyimpan konfirmasi: " + e.getMessage());
                }
                break;
            } else {
                view.tampilkanPesan("[GAGAL] Kata konfirmasi bukan 'SETUJU' atau Password Anda salah.");
                if (!view.bacaYaTidak("Ingin mencoba konfirmasi lagi?")) {
                    view.tampilkanPesan("[INFO] Konfirmasi dibatalkan.");
                    break;
                }
            }
        }
    }
}