package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import model.MataKuliah;

public class CsvMataKuliahService extends AbstractFileService<MataKuliah> {
    private final Path rpsFilePath;

    public CsvMataKuliahService(String mkFilePath, String rpsFilePath) {
        super(mkFilePath);
        this.rpsFilePath = Path.of(rpsFilePath);
    }

    @Override
    public List<MataKuliah> load() throws IOException {
        List<MataKuliah> daftarMk = super.load();
        if (Files.exists(rpsFilePath)) {
            List<String> rpsLines = Files.readAllLines(rpsFilePath, StandardCharsets.UTF_8);
            for (String line : rpsLines) {
                if (line.isBlank()) continue;
                String[] p = line.split(";", -1);
                if (p.length >= 3) {
                    String kodeMk = p[0].trim();
                    int pertemuan = Integer.parseInt(p[1].trim());
                    List<String> topik = Arrays.asList(p[2].split(","));

                    for (MataKuliah mk : daftarMk) {
                        if (mk.getKodeMk().equalsIgnoreCase(kodeMk)) {
                            mk.tambahTopikRps(pertemuan, topik);
                        }
                    }
                }
            }
        }
        return daftarMk;
    }

    @Override
    protected MataKuliah parse(String line) {
        String[] p = line.split(";", -1);
        if (p.length < 4) return null;
        return new MataKuliah(
                p[0].trim(),
                p[1].trim(),
                Integer.parseInt(p[2].trim()),
                Integer.parseInt(p[3].trim())
        );
    }

    @Override
    protected String toLine(MataKuliah mk) {
        return String.join(";",
                mk.getKodeMk(),
                mk.getNamaMk(),
                String.valueOf(mk.getSks()),
                String.valueOf(mk.getTargetPertemuan())
        );
    }
}