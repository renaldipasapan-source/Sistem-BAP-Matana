package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import model.Bap;
import model.MataKuliah;

public class LaporanBpapFileService {
    private final Path folderLaporan;

    public LaporanBpapFileService(String folderLaporan) {
        this.folderLaporan = Path.of(folderLaporan);
    }

    public Path eksporLaporan(String periode, List<Bap> bapPeriode, List<MataKuliah> daftarMk) throws IOException {
        if (Files.notExists(folderLaporan)) {
            Files.createDirectories(folderLaporan);
        }
        String namaFile = "Laporan_BAP_Matana_" + periode.replaceAll("[^a-zA-Z0-9-]", "_") + ".txt";
        Path target = folderLaporan.resolve(namaFile);

        StringBuilder sb = new StringBuilder();
        sb.append("=================================================================\n");
        sb.append("        UNIVERSITAS MATANA - LAPORAN REKAPITULASI BAP            \n");
        sb.append("        Periode Akademik : ").append(periode).append("\n");
        sb.append("=================================================================\n\n");

        for (MataKuliah mk : daftarMk) {
            sb.append("Mata Kuliah : ").append(mk.getKodeMk()).append(" - ")
              .append(mk.getNamaMk()).append(" (").append(mk.getSks()).append(" SKS)\n");
            sb.append("-----------------------------------------------------------------\n");
            boolean ada = false;
            for (Bap b : bapPeriode) {
                if (b.getKodeMk().equals(mk.getKodeMk())) {
                    ada = true;
                    sb.append(String.format("Pertemuan ke-%d | Pengajar: %s | Disahkan: %s | Status: %s%n",
                            b.getPertemuanKe(), b.getDosenPengajar(), b.getWaktuPengesahan(),
                            b.isDiserahkanKeBpap() ? "TERKUNCI (Diterima BPAP)" : "DISAHKAN DOSEN"));
                    sb.append(String.format("  Target RPS : %s%n", mk.getRingkasanRps(b.getPertemuanKe())));
                    sb.append(String.format("  Realisasi  : %s%n", b.getMateri()));
                    sb.append(String.format("  Evaluasi   : %s | Catatan: %s%n",
                            b.getStatusRps(), b.getCatatanKlarifikasiRps()));
                    sb.append(String.format("  Presensi   : Hadir=%d, Sakit=%d, Izin=%d, Alfa=%d | Konfirmasi Mhs=%d%n",
                            b.getHadir(), b.getSakit(), b.getIzin(), b.getAlfa(), b.getNimKonfirmasi().size()));
                }
            }
            if (!ada) {
                sb.append("  (Belum ada data perkuliahan pada periode ini)\n");
            }
            sb.append("\n");
        }

        Files.writeString(target, sb.toString(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return target;
    }

    public String bacaPratinjauLaporan(Path pathLaporan) throws IOException {
        return Files.readString(pathLaporan, StandardCharsets.UTF_8);
    }
}