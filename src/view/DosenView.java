package view;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import model.Bap;
import model.Mahasiswa;
import model.MataKuliah;

public class DosenView {
    private final Scanner scanner;

    public DosenView(Scanner scanner) {
        this.scanner = scanner;
    }

    public String tampilkanMenuDosen() {
        System.out.println("\n==================== MENU UTAMA DOSEN ====================");
        System.out.println("1. Lihat Daftar Mata Kuliah & Jumlah Pertemuan");
        System.out.println("2. Isi BAP Baru / Edit BAP Pertemuan");
        System.out.println("3. Tambah File / Materi ke Pertemuan yang Sudah Ada");
        System.out.println("4. Input / Perbarui Presensi Mahasiswa");
        System.out.println("5. Serahkan BAP ke BPAP (Kunci Permanen)");
        System.out.println("6. Lihat Rekap Seluruh BAP Perkuliahan");
        System.out.println("7. Keluar (Logout)");
        System.out.println("----------------------------------------------------------");
        System.out.print("Pilih nomor menu (1-7): ");
        return scanner.nextLine().trim();
    }

    public void tampilkanDaftarKelas(List<MataKuliah> daftarMk, Map<String, Integer> totalPertemuan) {
        System.out.println("\n=== DAFTAR MATA KULIAH ===");
        for (int i = 0; i < daftarMk.size(); i++) {
            MataKuliah mk = daftarMk.get(i);
            int terlaksana = totalPertemuan.getOrDefault(mk.getKodeMk(), 0);
            System.out.printf("%d. [%s] %s (%d SKS) - Terlaksana: %d dari %d pertemuan%n",
                    (i + 1), mk.getKodeMk(), mk.getNamaMk(),
                    mk.getSks(), terlaksana, mk.getTargetPertemuan());
        }
    }

    public int bacaPilihanAngka(String label, int min, int max) {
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

    public char bacaStatusPresensi(Mahasiswa mhs) {
        while (true) {
            System.out.printf("  - %-28s (%s) [h=Hadir, s=Sakit, i=Izin, a=Alfa]: ",
                    mhs.getNama(), mhs.getNim());
            String st = scanner.nextLine().trim().toLowerCase();
            if (st.equals("h") || st.equals("s") || st.equals("i") || st.equals("a")) {
                return st.charAt(0);
            }
            System.out.println("    [!] Pilihan salah. Ketik h, s, i, atau a.");
        }
    }

    public void tampilkanTinjauanBap(MataKuliah mk, int pertemuan, String pengajar,
                                     String materi, String statusRps, String klarifikasiRps,
                                     String metode, String tugas, String catatan, String file,
                                     int h, int s, int i, int a) {
        System.out.println("\n================ RINGKASAN & PENGESAHAN BAP ================");
        System.out.println("Mata Kuliah   : " + mk.getKodeMk() + " - " + mk.getNamaMk() + " (Pertemuan ke-" + pertemuan + ")");
        System.out.println("Dosen Pengajar: " + pengajar);
        System.out.println("Target RPS    : " + mk.getRingkasanRps(pertemuan));
        System.out.println("Realisasi     : " + materi);
        System.out.println("Status RPS    : " + statusRps + " (" + klarifikasiRps + ")");
        System.out.println("Metode Kuliah : " + metode);
        System.out.println("Tugas         : " + tugas);
        System.out.println("Catatan       : " + catatan);
        System.out.println("Lampiran File : " + file);
        System.out.printf("Rekap Absensi : Hadir = %d | Sakit = %d | Izin = %d | Alfa = %d%n", h, s, i, a);
        System.out.println("============================================================");
    }

    public void tampilkanRekapBap(List<MataKuliah> daftarMk, List<Bap> daftarBap) {
        System.out.println("\n================ REKAP SELURUH BAP ================");
        if (daftarBap.isEmpty()) {
            System.out.println("[INFO] Belum ada data BAP yang tersimpan.");
            return;
        }
        for (MataKuliah mk : daftarMk) {
            System.out.println("\n[" + mk.getKodeMk() + "] " + mk.getNamaMk());
            boolean ada = false;
            for (Bap b : daftarBap) {
                if (b.getKodeMk().equals(mk.getKodeMk())) {
                    ada = true;
                    String statusKunci = b.isDiserahkanKeBpap()
                            ? "[TERKUNCI - SUDAH DISERAHKAN KE BPAP]"
                            : "[TERBUKA - MASIH BISA DIEDIT]";
                    System.out.printf("  Pertemuan ke-%d %s | Disahkan: %s%n",
                            b.getPertemuanKe(), statusKunci, b.getWaktuPengesahan());
                    System.out.printf("  Materi  : %s (%s - %s)%n",
                            b.getMateri(), b.getStatusRps(), b.getCatatanKlarifikasiRps());
                    System.out.printf("  Absensi : Hadir=%d | Sakit=%d | Izin=%d | Alfa=%d%n",
                            b.getHadir(), b.getSakit(), b.getIzin(), b.getAlfa());
                }
            }
            if (!ada) {
                System.out.println("  Belum ada pertemuan yang diisi.");
            }
        }
    }

    public void tampilkanPesan(String pesan) {
        System.out.println(pesan);
    }
}