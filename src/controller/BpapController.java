package controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import model.*;
import repository.CsvBapService;
import repository.LaporanBpapFileService;
import view.BpapView;

public class BpapController {
    private final BpapView view;
    private final CsvBapService bapRepo;
    private final LaporanBpapFileService laporanService;
    private final MataKuliah[] daftarMk;
    private final List<Bap> daftarBap;

    public BpapController(BpapView view, CsvBapService bapRepo,
                          LaporanBpapFileService laporanService,
                          MataKuliah[] daftarMk, List<Bap> daftarBap) {
        this.view = view;
        this.bapRepo = bapRepo;
        this.laporanService = laporanService;
        this.daftarMk = daftarMk;
        this.daftarBap = daftarBap;
    }

    public void handle(BpapAdmin admin) {
        boolean aktif = true;
        while (aktif) {
            String pilihan = view.tampilkanMenuBpap();
            switch (pilihan) {
                case "1":
                    prosesRekapDanEkspor();
                    break;
                case "2":
                    aktif = false;
                    break;
                default:
                    view.tampilkanPesan("[ERROR] Pilihan menu tidak valid.");
            }
        }
    }

    private void prosesRekapDanEkspor() {
        String periode = view.bacaPeriode();
        if (periode.isBlank()) {
            periode = "2026-Ganjil";
        }

        List<Bap> bapPeriode = new ArrayList<>();
        for (Bap b : daftarBap) {
            if (b.getPeriode().equalsIgnoreCase(periode)) {
                bapPeriode.add(b);
            }
        }

        if (bapPeriode.isEmpty()) {
            view.tampilkanPesan("[INFO] Informasi rekap kosong untuk periode " + periode + "; laporan tidak dibuat.");
            return;
        }

        view.tampilkanRekapPeriode(periode, bapPeriode);

        for (Bap b : bapPeriode) {
            if (b.getStatusRps().equals("KURANG_DARI_RPS")) {
                view.tampilkanPesan("\n[TEMUAN BPAP] " + b.getKodeMk() + " Pertemuan ke-" + b.getPertemuanKe()
                        + " materi KURANG dari RPS! Alasan dosen: " + b.getCatatanKlarifikasiRps());
                if (!b.isDiserahkanKeBpap() && view.bacaYaTidak("Apakah BPAP ingin menambahkan pertanyaan/catatan pemeriksaan untuk dosen ini?")) {
                    String tanyaBpap = view.bacaTeks("Masukkan pertanyaan/catatan BPAP: ");
                    if (!tanyaBpap.isBlank()) {
                        b.setEvaluasiRps(b.getStatusRps(),
                                b.getCatatanKlarifikasiRps() + " | Pertanyaan BPAP: " + tanyaBpap);
                    }
                }
            } else if (b.getStatusRps().equals("LEBIH_DARI_RPS")) {
                view.tampilkanPesan("[INFO BPAP] " + b.getKodeMk() + " Pertemuan ke-" + b.getPertemuanKe()
                        + " melebihi target RPS (Sangat Baik).");
            }
            // Kunci BAP setelah catatan BPAP disimpan
            b.serahkanKeBpap();
        }

        try {
            bapRepo.save(daftarBap);
            view.tampilkanPesan("[INFO] Seluruh BAP pada periode " + periode + " telah diterima BPAP dan dikunci permanen.");
        } catch (IOException e) {
            view.tampilkanPesan("[ERROR] Gagal memperbarui status kunci BAP: " + e.getMessage());
        }

        if (!view.bacaYaTidak("Konfirmasi ekspor laporan ke template universitas? [UC-11]")) {
            view.tampilkanPesan("[INFO] Ekspor dibatalkan.");
            return;
        }

        Path fileLaporan = null;
        while (fileLaporan == null) {
            try {
                fileLaporan = laporanService.eksporLaporan(periode, bapPeriode, daftarMk);
                view.tampilkanPesan("[BERHASIL] Laporan diekspor ke: " + fileLaporan.toAbsolutePath());
            } catch (IOException e) {
                view.tampilkanPesan("[ERROR] Ekspor gagal: " + e.getMessage());
                if (!view.bacaYaTidak("Ulangi proses ekspor?")) {
                    return;
                }
            }
        }

        if (view.bacaYaTidak("Apakah Anda ingin mencetak laporan (tambahan opsional)? [UC-15]")) {
            try {
                String pratinjau = laporanService.bacaPratinjauLaporan(fileLaporan);
                view.tampilkanPratinjauCetak(pratinjau);
                if (view.bacaYaTidak("Konfirmasi pencetakan dan teruskan ke fasilitas pencetakan?")) {
                    view.tampilkanPesan("[BERHASIL] Laporan " + fileLaporan.getFileName() + " telah diteruskan ke fasilitas pencetakan.");
                }
            } catch (IOException e) {
                view.tampilkanPesan("[ERROR] Gagal menyiapkan pratinjau cetak: " + e.getMessage());
            }
        }
    }
}