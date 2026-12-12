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
    private final List<MataKuliah> daftarMk;
    private final List<Bap> daftarBap;

    public MahasiswaController(MahasiswaView view, CsvBapService bapRepo,
                               List<MataKuliah> daftarMk, List<Bap> daftarBap) {
        this.view = view;
        this.bapRepo = bapRepo;
        this.daftarMk = daftarMk;
        this.daftarBap = daftarBap;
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
                    view.tampilkanRekapPresensi(mhs, daftarMk);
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
        MataKuliah mk = daftarMk.get(mkIdx);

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

        view.tampilkanDetailBapReadOnly(bapDipilih, mhs);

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