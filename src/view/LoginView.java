package view;

import java.util.Scanner;
import model.Pengguna;

public class LoginView {
    private final Scanner scanner;

    public LoginView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void tampilkanBanner() {
        System.out.println("\n=======================================================");
        System.out.println("           SISTEM BAP UNIVERSITAS MATANA               ");
        System.out.println("=======================================================");
        System.out.println("DAFTAR AKUN CEPAT UNTUK LOGIN:");
        System.out.println(" [DOSEN]     ID: 04123456    | PW: Dosen 123 (Dr. Simon)");
        System.out.println(" [MAHASISWA] ID: 20255520004 | PW: 123 (Reza Wijaya)");
        System.out.println(" [MAHASISWA] ID: 20255520009 | PW: 123 (Renaldi Pasapan)");
        System.out.println(" [MAHASISWA] ID: 20255520006 | PW: 123 (Jonathan I. Iskandar)");
        System.out.println(" [MAHASISWA] ID: 20255520018 | PW: 123 (Rafli Gio S. Manullang)");
        System.out.println(" [MAHASISWA] ID: 20255520010 | PW: 123 (Markwell G. Airlangga)");
        System.out.println(" [BPAP]      ID: 99001       | PW: Admin123 (Admin BPAP)");
        System.out.println("-------------------------------------------------------");
    }

    public String bacaUserId() {
        System.out.print("Masukkan User ID (atau ketik EXIT untuk keluar) : ");
        return scanner.nextLine().trim();
    }

    public String bacaPassword() {
        System.out.print("Masukkan Password                              : ");
        return scanner.nextLine().trim();
    }

    public void tampilkanHeaderUser(Pengguna user) {
        System.out.println("\n=======================================================");
        System.out.println(" BERHASIL MASUK SEBAGAI " + user.getRole().toUpperCase());
        System.out.println(" " + user.getRingkasanRole());
        System.out.println("=======================================================");
    }

    public void tampilkanPesan(String pesan) {
        System.out.println(pesan);
    }
}