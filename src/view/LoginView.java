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