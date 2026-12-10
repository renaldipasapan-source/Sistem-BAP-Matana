package controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.*;
import view.LoginView;

public class FrontController {
    private final LoginView loginView;
    private final List<Pengguna> daftarUser;
    private final DosenController dosenController;
    private final MahasiswaController mahasiswaController;
    private final BpapController bpapController;
    private final Path logPath = Path.of("data/aktivitas.log");

    public FrontController(LoginView loginView, List<Pengguna> daftarUser,
                           DosenController dosenController,
                           MahasiswaController mahasiswaController,
                           BpapController bpapController) {
        this.loginView = loginView;
        this.daftarUser = daftarUser;
        this.dosenController = dosenController;
        this.mahasiswaController = mahasiswaController;
        this.bpapController = bpapController;
    }

    public void start() {
        while (true) {
            loginView.tampilkanBanner();
            String userId = loginView.bacaUserId();

            if (userId.equalsIgnoreCase("EXIT")) {
                catatLog("SYSTEM", "Aplikasi dihentikan oleh pengguna.");
                loginView.tampilkanPesan("[INFO] Terima kasih. Program selesai.");
                break;
            }

            String password = loginView.bacaPassword();
            Pengguna userAktif = autentikasi(userId, password);

            if (userAktif == null) {
                catatLog(userId, "LOGIN_GAGAL");
                loginView.tampilkanPesan("[GAGAL] User ID atau Password salah! Silakan cek daftar akun di atas.");
                continue;
            }

            catatLog(userAktif.getId(), "LOGIN_BERHASIL (" + userAktif.getRole() + ")");
            loginView.tampilkanHeaderUser(userAktif);
            dispatch(userAktif);
        }
    }

    private Pengguna autentikasi(String userId, String password) {
        for (Pengguna u : daftarUser) {
            if (u.getId().equalsIgnoreCase(userId) && u.cekPassword(password)) {
                return u;
            }
        }
        return null;
    }

    private void dispatch(Pengguna userAktif) {
        if (userAktif instanceof Dosen) {
            dosenController.handle((Dosen) userAktif);
        } else if (userAktif instanceof Mahasiswa) {
            mahasiswaController.handle((Mahasiswa) userAktif);
        } else if (userAktif instanceof BpapAdmin) {
            bpapController.handle((BpapAdmin) userAktif);
        }
    }

    private void catatLog(String aktor, String aktivitas) {
        try {
            if (logPath.getParent() != null && Files.notExists(logPath.getParent())) {
                Files.createDirectories(logPath.getParent());
            }
            String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String baris = waktu + " | " + aktor + " | " + aktivitas + "\n";
            Files.writeString(logPath, baris, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}