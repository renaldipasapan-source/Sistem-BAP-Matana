package app;

import controller.*;
import model.*;
import repository.*;
import view.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        final String PERIODE_AKTIF = "2026-Ganjil";
        Scanner scanner = new Scanner(System.in);

        // 1. Inisialisasi Data Mata Kuliah & Topik Wajib RPS per Pertemuan
        String[][] rpsPbo = {
            {"Class dan Object", "Enkapsulasi"},
            {"Inheritance", "Polymorphism"},
            {"Abstract Class", "Interface"}
        };
        String[][] rpsSd = {
            {"Kompleksitas", "Array"},
            {"Linked List", "Pointer"},
            {"Stack", "Queue"}
        };
        String[][] rpsAdpl = {
            {"SDLC", "Analisis Kebutuhan"},
            {"Use Case Diagram", "Activity Diagram"},
            {"Class Diagram", "Arsitektur MVC"}
        };

        MataKuliah[] daftarMk = {
            new MataKuliah("IF201", "Praktikum Pemrograman Berorientasi Objek", 3, rpsPbo),
            new MataKuliah("IF202", "Struktur Data", 3, rpsSd),
            new MataKuliah("IF203", "Analisis & Desain Perangkat Lunak", 3, rpsAdpl)
        };

        int[] targetPertemuanPerMk = {16, 16, 16};
        int[] totalPertemuanPerMk  = {0, 0, 0};

        // 2. Inisialisasi Akun Pengguna (Dosen, 5 Mahasiswa, BPAP)
        Dosen dosenPbo = new Dosen("04123456", "Dr. Simon", "04123456", "Dosen 123");

        Mahasiswa[] daftarMahasiswa = {
            new Mahasiswa("20255520004", "Reza Wijaya",                 "20255520004", "123"),
            new Mahasiswa("20255520009", "Renaldi Pasapan",             "20255520009", "123"),
            new Mahasiswa("20255520006", "Jonathan Immanuel Iskandar",  "20255520006", "123"),
            new Mahasiswa("20255520018", "Rafli Gio Saputra Manullang", "20255520018", "123"),
            new Mahasiswa("20255520010", "Markwell Giral Airlangga",    "20255520010", "123")
        };

        BpapAdmin adminBpap = new BpapAdmin("99001", "Admin BPAP Matana", "19880101", "Admin123");

        Pengguna[] daftarUser = {
            dosenPbo,
            daftarMahasiswa[0],
            daftarMahasiswa[1],
            daftarMahasiswa[2],
            daftarMahasiswa[3],
            daftarMahasiswa[4],
            adminBpap
        };

        // 3. Siapkan Repository Penyimpanan File
        CsvBapService bapRepo = new CsvBapService("data/bap.csv");
        CsvPresensiService presensiRepo = new CsvPresensiService("data/presensi.csv");
        LaporanBpapFileService laporanService = new LaporanBpapFileService("data/laporan");

        List<Bap> daftarBap = new ArrayList<>();
        try {
            daftarBap = bapRepo.load();
            presensiRepo.muatSemuaPresensi(daftarMahasiswa);
        } catch (IOException e) {
            System.err.println("[PERINGATAN] Gagal memuat file awal: " + e.getMessage());
        }

        // Sinkronisasi jumlah pertemuan terlaksana dari data tersimpan
        for (Bap b : daftarBap) {
            for (int i = 0; i < daftarMk.length; i++) {
                if (b.getKodeMk().equals(daftarMk[i].getKodeMk()) && b.getPertemuanKe() > totalPertemuanPerMk[i]) {
                    totalPertemuanPerMk[i] = b.getPertemuanKe();
                }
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
                mahasiswaView, bapRepo, daftarMk, daftarBap, targetPertemuanPerMk);
        BpapController bpapController = new BpapController(
                bpapView, bapRepo, laporanService, daftarMk, daftarBap);

        // 6. Jalankan Front Controller
        FrontController frontController = new FrontController(
                loginView, daftarUser, dosenController, mahasiswaController, bpapController);
        frontController.start();

        scanner.close();
    }
}