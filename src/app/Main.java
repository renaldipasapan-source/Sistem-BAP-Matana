package app;

import controller.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import model.*;
import repository.*;
import view.*;

public class Main {
    public static void main(String[] args) {
        final String PERIODE_AKTIF = "2026-Ganjil";
        Scanner scanner = new Scanner(System.in);

        // 1. Siapkan Repository File
// 1. Siapkan Repository File
        CsvMataKuliahService mkRepo = new CsvMataKuliahService(
                "Sistem-BAP-Matana/data/datamatakuliah.csv",
                "Sistem-BAP-Matana/data/datarps.csv");
        CsvPenggunaService penggunaRepo = new CsvPenggunaService("Sistem-BAP-Matana/data/datapengguna.csv");
        CsvBapService bapRepo = new CsvBapService("Sistem-BAP-Matana/data/bap.csv");
        CsvPresensiService presensiRepo = new CsvPresensiService("Sistem-BAP-Matana/data/presensi.csv");
        LaporanBpapFileService laporanService = new LaporanBpapFileService("Sistem-BAP-Matana/data/laporan");

        // 2. Muat Data dari File CSV (100% tanpa array)
        List<MataKuliah> daftarMk = new ArrayList<>();
        List<Pengguna> daftarUser = new ArrayList<>();
        List<Bap> daftarBap = new ArrayList<>();

        try {
            daftarMk = mkRepo.load();
            daftarUser = penggunaRepo.load();
            daftarBap = bapRepo.load();
        } catch (IOException e) {
            System.err.println("[PERINGATAN] Gagal memuat file data awal: " + e.getMessage());
        }

        List<Mahasiswa> daftarMahasiswa = new ArrayList<>();
        for (Pengguna u : daftarUser) {
            if (u instanceof Mahasiswa) {
                daftarMahasiswa.add((Mahasiswa) u);
            }
        }

        try {
            presensiRepo.muatSemuaPresensi(daftarMahasiswa);
        } catch (IOException e) {
            System.err.println("[PERINGATAN] Gagal memuat presensi: " + e.getMessage());
        }

        // 3. Sinkronisasi jumlah pertemuan terlaksana dari data BAP tersimpan
        Map<String, Integer> totalPertemuanPerMk = new LinkedHashMap<>();
        for (MataKuliah mk : daftarMk) {
            totalPertemuanPerMk.put(mk.getKodeMk(), 0);
        }
        for (Bap b : daftarBap) {
            int saatIni = totalPertemuanPerMk.getOrDefault(b.getKodeMk(), 0);
            if (b.getPertemuanKe() > saatIni) {
                totalPertemuanPerMk.put(b.getKodeMk(), b.getPertemuanKe());
            }
        }

        // 4. Siapkan View
        LoginView loginView = new LoginView(scanner);
        DosenView dosenView = new DosenView(scanner);
        MahasiswaView mahasiswaView = new MahasiswaView(scanner);
        BpapView bpapView = new BpapView(scanner);

        // 5. Dependency Injection ke Controller
        DosenController dosenController = new DosenController(
                dosenView, bapRepo, presensiRepo, daftarMk, daftarMahasiswa,
                daftarBap, totalPertemuanPerMk, PERIODE_AKTIF);
        MahasiswaController mahasiswaController = new MahasiswaController(
                mahasiswaView, bapRepo, daftarMk, daftarBap);
        BpapController bpapController = new BpapController(
                bpapView, bapRepo, laporanService, daftarMk, daftarBap);

        // 6. Jalankan Front Controller
        FrontController frontController = new FrontController(
                loginView, daftarUser, dosenController, mahasiswaController, bpapController);
        frontController.start();

        scanner.close();
    }
}