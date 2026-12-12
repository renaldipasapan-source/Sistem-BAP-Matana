package repository;

import model.*;

public class CsvPenggunaService extends AbstractFileService<Pengguna> {
    public CsvPenggunaService(String filePath) {
        super(filePath);
    }

    @Override
    protected Pengguna parse(String line) {
        String[] p = line.split(";", -1);
        if (p.length < 5) return null;

        String role = p[0].trim().toUpperCase();
        String id = p[1].trim();
        String nama = p[2].trim();
        String identitas = p[3].trim();
        String password = p[4].trim();

        switch (role) {
            case "DOSEN":
                return new Dosen(id, nama, identitas, password);
            case "MAHASISWA":
                return new Mahasiswa(id, nama, identitas, password);
            case "BPAP":
                return new BpapAdmin(id, nama, identitas, password);
            default:
                return null;
        }
    }

    @Override
    protected String toLine(Pengguna u) {
        String identitas = "-";
        String roleKode = "";
        if (u instanceof Dosen) {
            roleKode = "DOSEN";
            identitas = ((Dosen) u).getNidn();
        } else if (u instanceof Mahasiswa) {
            roleKode = "MAHASISWA";
            identitas = ((Mahasiswa) u).getNim();
        } else if (u instanceof BpapAdmin) {
            roleKode = "BPAP";
            identitas = ((BpapAdmin) u).getNip();
        }
        return String.join(";", roleKode, u.getId(), u.getNama(), identitas, "***");
    }
}