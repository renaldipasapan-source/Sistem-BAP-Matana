package repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.Bap;

public class CsvBapService extends AbstractFileService<Bap> {
    public CsvBapService(String filePath) {
        super(filePath);
    }

    @Override
    protected Bap parse(String line) {
        String[] p = line.split(";", -1);
        if (p.length < 17) return null;

        Bap bap = new Bap(
                p[0], p[1], Integer.parseInt(p[2]), p[3], p[4], p[5],
                p[6], p[7], p[8], p[9],
                Integer.parseInt(p[10]), Integer.parseInt(p[11]),
                Integer.parseInt(p[12]), Integer.parseInt(p[13]),
                Boolean.parseBoolean(p[14]), p[15], p[16]
        );
        if (p.length >= 18 && !p[17].isBlank()) {
            for (String nim : p[17].split(",")) {
                bap.tambahKonfirmasiMahasiswa(nim);
            }
        }
        if (p.length >= 19 && !p[18].isBlank()) {
            for (String entry : p[18].split(",")) {
                String[] kv = entry.split(":");
                if (kv.length == 2) {
                    bap.setStatusPresensiPerMahasiswa(kv[0], kv[1]);
                }
            }
        }
        return bap;
    }

    @Override
    protected String toLine(Bap b) {
        String konfirmasi = String.join(",", b.getNimKonfirmasi());
        List<String> daftarStatusMhs = new ArrayList<>();
        for (Map.Entry<String, String> entry : b.getStatusPresensiMahasiswa().entrySet()) {
            daftarStatusMhs.add(entry.getKey() + ":" + entry.getValue());
        }
        String statusMhsStr = String.join(",", daftarStatusMhs);

        return String.join(";",
                bersihkan(b.getPeriode()),
                bersihkan(b.getKodeMk()),
                String.valueOf(b.getPertemuanKe()),
                bersihkan(b.getDosenPengajar()),
                bersihkan(b.getMateri()),
                bersihkan(b.getMetode()),
                bersihkan(b.getTugas()),
                bersihkan(b.getCatatan()),
                bersihkan(b.getLampiranFile()),
                bersihkan(b.getWaktuPengesahan()),
                String.valueOf(b.getHadir()),
                String.valueOf(b.getSakit()),
                String.valueOf(b.getIzin()),
                String.valueOf(b.getAlfa()),
                String.valueOf(b.isDiserahkanKeBpap()),
                bersihkan(b.getStatusRps()),
                bersihkan(b.getCatatanKlarifikasiRps()),
                konfirmasi,
                statusMhsStr
        );
    }

    private String bersihkan(String teks) {
        return (teks == null || teks.isBlank()) ? "-" : teks.replace(";", ",").replace("\n", " ").trim();
    }
}