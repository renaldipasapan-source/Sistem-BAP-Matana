package view;

import java.util.List;
import java.util.Scanner;
import model.Bap;

public class BpapView {
    private final Scanner scanner;

    public BpapView(Scanner scanner) {
        this.scanner = scanner;
    }

    public String tampilkanMenuBpap() {
        System.out.println("\n=================== MENU UTAMA BPAP / ADMIN ===================");
        System.out.println("1. Periksa Rekap BAP, Audit RPS & Ekspor Laporan Periode");
        System.out.println("2. Keluar (Logout)");
        System.out.println("---------------------------------------------------------------");
        System.out.print("Pilih nomor menu (1-2): ");
        return scanner.nextLine().trim();
    }

    public String bacaPeriode() {
        System.out.print("Masukkan Periode Akademik (tekan Enter untuk default 2026-Ganjil): ");
        return scanner.nextLine().trim();
    }

    public String bacaTeks(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    public void tampilkanRekapPeriode(String periode, List<Bap> bapPeriode) {
        System.out.println("\n=== REKAP BAP PERIODE " + periode + " (" + bapPeriode.size() + " pertemuan) ===");
        for (Bap b : bapPeriode) {
            System.out.printf("- [%s] Pertemuan ke-%d | Pengajar: %s | Evaluasi RPS: %s%n",
                    b.getKodeMk(), b.getPertemuanKe(), b.getDosenPengajar(), b.getStatusRps());
            System.out.printf("  Materi: %s | Keterangan: %s%n",
                    b.getMateri(), b.getCatatanKlarifikasiRps());
        }
    }

    public void tampilkanPratinjauCetak(String isiLaporan) {
        System.out.println("\n================ PRATINJAU LAPORAN SIAP CETAK ================");
        System.out.println(isiLaporan);
    }

    public boolean bacaYaTidak(String pertanyaan) {
        while (true) {
            System.out.print(pertanyaan + " (y = Ya / t = Tidak): ");
            String ans = scanner.nextLine().trim().toLowerCase();
            if (ans.equals("y") || ans.equals("ya")) return true;
            if (ans.equals("t") || ans.equals("tidak")) return false;
            System.out.println("[!] Ketik 'y' untuk Ya atau 't' untuk Tidak.");
        }
    }

    public void tampilkanPesan(String pesan) {
        System.out.println(pesan);
    }
}