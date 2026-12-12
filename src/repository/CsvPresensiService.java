package repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Mahasiswa;
import model.MataKuliah;

public class CsvPresensiService extends AbstractFileService<String> {
    public CsvPresensiService(String filePath) {
        super(filePath);
    }

    @Override
    protected String parse(String line) {
        return line;
    }

    @Override
    protected String toLine(String item) {
        return item;
    }

    public void simpanSemuaPresensi(List<Mahasiswa> daftarMahasiswa, List<MataKuliah> daftarMk) throws IOException {
        List<String> baris = new ArrayList<>();
        for (Mahasiswa m : daftarMahasiswa) {
            for (MataKuliah mk : daftarMk) {
                String kode = mk.getKodeMk();
                baris.add(String.join(";",
                        m.getNim(),
                        kode,
                        String.valueOf(m.getTotalHadir(kode)),
                        String.valueOf(m.getTotalSakit(kode)),
                        String.valueOf(m.getTotalIzin(kode)),
                        String.valueOf(m.getTotalAlfa(kode))
                ));
            }
        }
        save(baris);
    }

    public void muatSemuaPresensi(List<Mahasiswa> daftarMahasiswa) throws IOException {
        List<String> baris = load();
        for (String line : baris) {
            String[] p = line.split(";");
            if (p.length == 6) {
                try {
                    String nim = p[0];
                    String kodeMk = p[1];
                    int h = Integer.parseInt(p[2]);
                    int s = Integer.parseInt(p[3]);
                    int iz = Integer.parseInt(p[4]);
                    int a = Integer.parseInt(p[5]);

                    for (Mahasiswa m : daftarMahasiswa) {
                        if (m.getNim().equals(nim)) {
                            m.setRekapPresensi(kodeMk, h, s, iz, a);
                        }
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }
}