<div align="center">

# 🎓 Sistem Berita Acara Perkuliahan (BAP) — Universitas Matana

**Aplikasi Manajemen Perkuliahan, Presensi Mahasiswa, Audit RPS, & Pelaporan Akademik Berbasis Java (MVC + Repository Pattern)**

![Java](https://img.shields.io/badge/Java-JDK%2017%2B-orange?style=for-the-badge&logo=openjdk)
![Architecture](https://img.shields.io/badge/Architecture-MVC%20%2B%20Repository-blue?style=for-the-badge)
![Storage](https://img.shields.io/badge/Persistence-CSV%20%26%20TXT-green?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Ready%20to%20Run-brightgreen?style=for-the-badge)

</div>

---

## 📖 Tentang Proyek

**Sistem BAP Matana** adalah aplikasi konsol berbasis **Object-Oriented Programming (OOP)** menggunakan bahasa **Java** untuk mendigitalisasi alur administrasi perkuliahan di Universitas Matana. Aplikasi ini menghubungkan tiga peran utama—**Dosen**, **Mahasiswa**, dan **BPAP (Biro Pelayanan Administrasi Perkuliahan)**—dalam satu siklus kerja yang terintegrasi dan memiliki validasi aturan bisnis yang ketat.

---

## ✨ Fitur Utama & Aturan Bisnis

### 👨‍🏫 1. Peran Dosen (`Dosen`)
* **Manajemen Perkuliahan & RPS:** Membuka sesi pertemuan (1–16) dan membandingkan realisasi materi terhadap target **Rencana Pembelajaran Semester (RPS)** secara otomatis (`SESUAI_RPS`, `KURANG_DARI_RPS`, atau `LEBIH_DARI_RPS`).
* **Dosen Pengganti:** Mendukung pencatatan apabila dosen pengampu utama berhalangan hadir dan digantikan oleh dosen lain.
* **Presensi Mahasiswa Per Sesi:** Mencatat kehadiran setiap mahasiswa (`Hadir`, `Sakit`, `Izin`, `Alfa`) sekaligus merekap otomatis persentase kehadiran dan kelayakan ujian (batas maksimal `Alfa <= 3`).
* **Penguncian Permanen BAP:** BAP dapat diserahkan ke BPAP kapan saja. Setelah diserahkan, status BAP **terkunci permanen** sehingga tidak dapat diubah lagi.

### 👨‍🎓 2. Peran Mahasiswa (`Mahasiswa`)
* **Transparansi Materi & Kehadiran:** Menampilkan detail BAP pertemuan, lampiran materi kuliah, tugas, catatan dosen, serta status kehadiran pribadi mahasiswa pada sesi tersebut (`HADIR` / `SAKIT` / `IZIN` / `ALFA`).
* **Konfirmasi Kesesuaian Materi (Tervalidasi):** Mahasiswa dapat memverifikasi kesesuaian materi perkuliahan dengan memasukkan kata `SETUJU` dan verifikasi password akun.
  > **Aturan Bisnis:** Mahasiswa yang berstatus **Sakit, Izin, atau Alfa** pada pertemuan tersebut otomatis **ditolak** untuk mengisi konfirmasi materi karena tidak mengikuti perkuliahan.
* **Pantau Syarat Ujian:** Melihat rekap total kehadiran dan status kelayakan mengikuti ujian untuk setiap mata kuliah.

### 🏛️ 3. Peran BPAP / Admin (`BPAP / Admin`)
* **Audit Kesesuaian RPS:** Memeriksa seluruh BAP pada periode akademik aktif, meninjau temuan materi yang kurang dari RPS, dan menambahkan catatan audit.
* **Verifikasi & Kunci Massal:** Mengunci seluruh BAP periode berjalan secara permanen setelah diaudit.
* **Ekspor & Pratinjau Laporan:** Menghasilkan file laporan resmi berformat `.txt` (`data/laporan/Laporan_BAP_Matana_<Periode>.txt`) lengkap dengan fitur pratinjau cetak.

---

## 🏗️ Arsitektur & Konsep OOP

Proyek ini dibangun dengan pemisahan tanggung jawab (*Separation of Concerns*) melalui **20 class** yang terbagi ke dalam 5 *package*:

* **`app`** — *Entry point* aplikasi dan *Dependency Injection* antar komponen.
* **`model`** — Representasi entitas domain (`Pengguna` sebagai *abstract class*, *inheritance* pada `Dosen`, `Mahasiswa`, `BpapAdmin`, serta enkapsulasi ketat pada `Bap` dan `MataKuliah`).
* **`repository`** — Lapisan persistensi file berbasis *interface* (`FileService<T>`) dan *abstract class* (`AbstractFileService<T>`) untuk menyimpan data ke format `.csv` dan laporan `.txt`.
* **`view`** — Antarmuka interaksi konsol yang terpisah untuk setiap peran (`LoginView`, `DosenView`, `MahasiswaView`, `BpapView`).
* **`controller`** — Pengendali alur aplikasi menggunakan pola **Front Controller** (`FrontController`) yang mengarahkan permintaan ke controller masing-masing peran.

---

## 📁 Struktur Direktori

```text
SISTEM BAP MATANA/
├── .gitignore
├── README.md
├── bin/                       # Hasil kompilasi bytecode (.class)
├── data/                      # Penyimpanan data otomatis (CSV, Log, & Laporan)
│   ├── bap.csv
│   ├── presensi.csv
│   ├── aktivitas.log
│   └── laporan/
│       └── Laporan_BAP_Matana_2026-Ganjil.txt
└── src/
    ├── app/
    │   └── Main.java
    ├── controller/
    │   ├── BpapController.java
    │   ├── DosenController.java
    │   ├── FrontController.java
    │   └── MahasiswaController.java
    ├── model/
    │   ├── Bap.java
    │   ├── BpapAdmin.java
    │   ├── Dosen.java
    │   ├── Mahasiswa.java
    │   ├── MataKuliah.java
    │   └── Pengguna.java
    ├── repository/
    │   ├── AbstractFileService.java
    │   ├── CsvBapService.java
    │   ├── CsvPresensiService.java
    │   ├── FileService.java
    │   └── LaporanBpapFileService.java
    └── view/
        ├── BpapView.java
        ├── DosenView.java
        ├── LoginView.java
        └── MahasiswaView.java
```

---

## 🔐 Daftar Akun Login (Demo & Pengujian)

Gunakan kredensial berikut pada layar utama aplikasi untuk menguji setiap hak akses:

| Peran (Role) | Nama Pengguna | User ID | Password |
| :--- | :--- | :---: | :---: |
| **Dosen** | Dr. Simon | `04123456` | `Dosen 123` |
| **Mahasiswa** | Reza Wijaya | `20255520004` | `123` |
| **Mahasiswa** | Renaldi Pasapan | `20255520009` | `123` |
| **Mahasiswa** | Jonathan Immanuel Iskandar | `20255520006` | `123` |
| **Mahasiswa** | Rafli Gio Saputra Manullang | `20255520018` | `123` |
| **Mahasiswa** | Markwell Giral Airlangga | `20255520010` | `123` |
| **BPAP / Admin** | Admin BPAP Matana | `99001` | `Admin123` |

> **Daftar Mata Kuliah Terdaftar:**
> * `IF201` — Praktikum Pemrograman Berorientasi Objek (3 SKS)
> * `IF202` — Struktur Data (3 SKS)
> * `IF203` — Analisis & Desain Perangkat Lunak (3 SKS)

---

## 🚀 Cara Menjalankan Program

### Prasyarat
* **Java Development Kit (JDK) 17** atau versi lebih baru sudah terpasang di komputer.

### Langkah Kompilasi & Eksekusi (Terminal / PowerShell / CMD)
1. Buka terminal dan arahkan ke direktori utama proyek (`SISTEM BAP MATANA`):
   ```bash
   cd "SISTEM BAP MATANA"
   ```
2. Kompilasi seluruh *source code* dari folder `src` ke folder `bin`:
   ```bash
   javac -d bin src/model/*.java src/repository/*.java src/view/*.java src/controller/*.java src/app/*.java
   ```
3. Jalankan program utama:
   ```bash
   java -cp bin app.Main
   ```

---

## 👥 Tim Pengembang

Proyek Tugas Akhir / UAS Mata Kuliah **Pemrograman Berorientasi Objek (IF201)** — Program Studi Informatika, **Universitas Matana**:

1. **Reza Wijaya** (`20255520004`)
2. **Renaldi Pasapan** (`20255520009`)
3. **Jonathan Immanuel Iskandar** (`20255520006`)
4. **Rafli Gio Saputra Manullang** (`20255520018`)
5. **Markwell Giral Airlangga** (`20255520010`)