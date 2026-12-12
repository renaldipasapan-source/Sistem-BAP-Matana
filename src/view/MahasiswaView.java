package view;

import java.util.List;
import java.util.Scanner;
import model.Bap;
import model.Mahasiswa;
import model.MataKuliah;

public class MahasiswaView {
    private final Scanner scanner;

    public MahasiswaView(Scanner scanner) {
        this.scanner = scanner;
    }

    public String tampilkanMenuMahasiswa() {
        System.out.println("\n================== MENU UTAMA MAHASISWA ==================");
        System.out.println("1. Tampilkan BAP & Konfirmasi Kesesuaian Materi");
        System.out.println("2. Lihat Rekap Kehadiran & Status Syarat Ujian");
        System.out.println("3. Keluar (Logout)");
        System.out.println("----------------------------------------------------------");
        System.out.print("Pilih nomor menu (1-3): ");
        return scanner.nextLine().trim();
    }

    public int pilihMataKuliah(List<MataKuliah> daftarMk) {
        System.out.println("\n=== PILIH MATA KULIAH ===");
        for (int i = 0; i < daftarMk.size(); i++) {
            MataKuliah mk = daftarMk.get(i);
            System.out.println((i + 1) + ". [" + mk.getKodeMk() + "] " + mk.getNamaMk());
        }
        return bacaAngka("Masukkan nomor mata kuliah (1-" + daftarMk.size() + "): ", 1, daftarMk.size()) - 1;
    }

    public int pilihSesiBap(MataKuliah mk, List<Bap> bapMatkul) {
        System.out.println("\n=== PILIH PERTEMUAN (" + mk.getNamaMk() + ") ===");
        for (int i = 0; i < bapMatkul.size(); i++) {
            Bap b = bapMatkul.get(i);
            System.out.println((i + 1) + ". Pertemuan ke-" + b.getPertemuanKe() + " | Materi: " + b.getMateri());
        }
        return bacaAngka("Masukkan nomor pilihan pertemuan (1-" + bapMatkul.size() + "): ", 1, bapMatkul.size()) - 1;
    }

    public void tampilkanDetailBapReadOnly(Bap b, Mahasiswa mhs) {
        String statusKehadiran = b.getLabelStatusMahasiswa(mhs.getNim());
        System.out.println("\n==================== DETAIL BAP & MATERI ====================");
        System.out.println("Pertemuan Ke     : " + b.getPertemuanKe() + " (" + b.getPeriode() + ")");
        System.out.println("Dosen Pengajar   : " + b.getDosenPengajar());
        System.out.println("Status Kehadiran : " + statusKehadiran + " (" + mhs.getNama() + ")");
        System.out.println("Materi Kuliah    : " + b.getMateri());
        System.out.println("Metode Belajar   : " + b.getMetode());
        System.out.println("Tugas / Evaluasi : " + b.getTugas());
        System.out.println("Catatan Dosen    : " + b.getCatatan());
        System.out.println("File Materi      : " + b.getLampiranFile());
        System.out.println("Waktu Disahkan   : " + b.getWaktuPengesahan());
        System.out.println("=============================================================");
    }

    public void tampilkanRekapPresensi(Mahasiswa mhs, List<MataKuliah> daftarMk) {
        System.out.println("\n============= REKAP KEHADIRAN & SYARAT UJIAN =============");
        System.out.println("Nama Mahasiswa : " + mhs.getNama() + " (" + mhs.getNim() + ")");
        for (MataKuliah mk : daftarMk) {
            String kode = mk.getKodeMk();
            int h = mhs.getTotalHadir(kode);
            int s = mhs.getTotalSakit(kode);
            int iz = mhs.getTotalIzin(kode);
            int a = mhs.getTotalAlfa(kode);
            int target = mk.getTargetPertemuan();
            double persentase = target > 0 ? ((double) h / target) * 100.0 : 0.0;

            System.out.println("\n[" + kode + "] " + mk.getNamaMk());
            System.out.printf("  Hadir: %d | Sakit: %d | Izin: %d | Alfa: %d (Kehadiran %.1f%% dari %d pertemuan)%n",
                    h, s, iz, a, persentase, target);
            System.out.println("  Status Ujian : " + (mhs.memenuhiSyaratUjian(kode)
                    ? "BOLEH MENGIKUTI UJIAN" : "TIDAK MEMENUHI SYARAT (Alfa lebih dari 3)"));
        }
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

    public String bacaTeks(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    public void tampilkanPesan(String pesan) {
        System.out.println(pesan);
    }

    private int bacaAngka(String label, int min, int max) {
        while (true) {
            System.out.print(label);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.println("[!] Pilihan harus angka antara " + min + " sampai " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("[!] Masukkan angka yang valid.");
            }
        }
    }
}
