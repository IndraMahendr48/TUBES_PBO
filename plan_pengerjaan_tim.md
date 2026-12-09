# Plan Pengerjaan — Sistem Absensi Cerdas (internal, gak usah formal)

Buat dipake sendiri sama tim, biar semua paham arahnya sebelum mulai ngoding. ERD ada di file terpisah (`erd.png`).

---

## 1. Tech Stack

| Bagian | Pilihan | Catatan |
|---|---|---|
| Bahasa | Java 17+ | wajib |
| UI | JavaFX + FXML | desktop app |
| Build tool | Maven | manage dependency, `mvn clean install`, `mvn test` |
| Database | MySQL (lokal, bisa XAMPP/MySQL Workbench) | akses via JDBC murni (gak pakai ORM biar relasi OOP-nya keliatan) |
| QR Code | ZXing | generate + scan/parse token QR |
| Testing | JUnit 5 | minimal unit test tiap service/model penting |
| Version control | Git + GitHub | 1 repo, branch per fitur |
| Opsional | Weka / Smile | kalau sempat garap prediksi risiko & clustering |

Kenapa gini: semua "wajib" di proposal, jangan ganti-ganti stack di tengah jalan biar gak buang waktu re-setup.

---

## 2. Struktur Folder Project

```
src/main/java/id/ac/telkom/absensicerdas/
├── model/        -> Pengguna, Mahasiswa, Dosen, Admin, MataKuliah, KelasKuliah, SesiPerkuliahan, Absensi
├── service/      -> AutentikasiService, KelasService, AbsensiService, RekapService, NotifikasiService
├── attendance/   -> MetodeAbsensi (interface), AbsensiManual, AbsensiQRCode
├── analytics/    -> AnalisisKehadiran<T> (interface), AnalisisPersentaseKehadiran, AnalisisKeterlambatan, AnalisisRisikoKehadiran
├── repository/   -> Repository<T, ID> (generic interface), PenggunaRepository, KelasRepository, AbsensiRepository, dst
├── ui/           -> LoginController, DashboardController, AbsensiController, LaporanController
├── exception/    -> LoginException, SesiTidakAktifException, AbsensiDuplikatException
└── util/         -> helper umum (hash password, format tanggal, dll)

src/main/resources/
├── fxml/         -> layout tiap screen
├── css/          -> styling JavaFX
└── database/     -> script SQL (schema.sql, seed data dummy)

src/test/java/
├── service/
├── analytics/
└── repository/
```

Aturan sederhana: **jangan taruh logic bisnis di controller UI**. Controller cuma manggil service, service yang ngatur aturan, repository yang ngurus data.

---

## 3. Database (ERD lihat `erd.png`)

Tabel utama:

| Tabel | PK | FK penting | Isi |
|---|---|---|---|
| pengguna | id_pengguna | - | nama, email, password_hash, role, status_akun |
| mahasiswa | nim | id_pengguna | program_studi, angkatan |
| dosen | nip | id_pengguna | keahlian |
| mata_kuliah | kode_mk | - | nama_mk, sks |
| kelas_kuliah | id_kelas | kode_mk, nip | nama_kelas, semester |
| peserta_kelas | id_peserta | id_kelas, nim | tanggal_bergabung, status |
| jadwal_kuliah | id_jadwal | id_kelas | hari, jam_mulai, jam_selesai, ruang |
| sesi_perkuliahan | id_sesi | id_kelas | pertemuan_ke, waktu_mulai, waktu_selesai, status |
| absensi | id_absensi | id_sesi, nim | waktu_catat, status, metode, keterangan |
| notifikasi | id_notifikasi | id_pengguna | jenis, pesan, waktu_buat, sudah_dibaca |

Catatan penting buat yang bikin schema (Chavanraja + yang bantu repository):
- `pengguna.password_hash` jangan simpan plaintext, pakai BCrypt atau minimal SHA-256 + salt.
- `peserta_kelas` itu tabel pivot (many-to-many mahasiswa <-> kelas_kuliah), jangan dihapus walau keliatan "simple".
- `absensi` wajib ada **unique constraint** (`id_sesi`, `nim`) biar satu mahasiswa gak bisa absen dobel di sesi yang sama — ini jadi pencegahan utama, bukan cuma dicek di kode Java doang.
- Simpan `status` pakai ENUM atau VARCHAR terbatas (HADIR, TERLAMBAT, IZIN, SAKIT, ALPA), jangan bebas string.

---

## 4. Alur Fitur Inti (ringkas)

1. Dosen login -> pilih kelas yang diampu.
2. Dosen buka sesi -> sistem cek jadwal & status sesi.
3. Dosen pilih metode: **manual** atau **QR Code**.
   - QR: generate token sementara (terikat id_sesi + masa berlaku).
   - Manual: dosen pilih mahasiswa + status langsung.
4. Mahasiswa absen (scan/input token) -> validasi: akun valid, terdaftar di kelas, sesi masih aktif, token belum expired, belum absen di sesi itu.
5. Simpan ke `absensi` via `AbsensiRepository`.
6. `RekapService` update ringkasan, `NotifikasiService` cek ambang 75% -> kirim notifikasi kalau mepet.
7. Dosen/mahasiswa lihat hasil sesuai role masing-masing.

---

## 5. Pembagian Kerja per Minggu (6 minggu, sesuai proposal)

| Minggu | Fokus | PIC utama |
|---|---|---|
| 1 | Finalisasi fitur, class diagram, schema DB, setup repo + branch | Semua |
| 2 | Model, enum, exception, koneksi DB, repository dasar (CRUD) | Habibie, Alexander, Chavanraja |
| 3 | Autentikasi, hak akses, manajemen matkul/kelas/jadwal/peserta | Habibie, Alexander |
| 4 | Sesi perkuliahan, absensi manual + QR, validasi, anti-duplikat | Muflih, Indra |
| 5 | Rekap, analisis keterlambatan, notifikasi 75%, laporan, UI polish | Randi, Chavanraja, semua |
| 6 | Integrasi, testing, bugfix, dokumentasi, simulasi demo | Semua |

---

## 6. Setup Lingkungan Dev (praktis)

1. Install JDK 17+ (`java -version` buat cek).
2. Install MySQL lokal / XAMPP, bikin database `absensi_cerdas`.
3. Jalankan `src/main/resources/database/schema.sql` buat bikin tabel.
4. Clone repo, buka pakai IntelliJ / VS Code + extension Java.
5. `mvn clean install` buat download dependency (JavaFX, MySQL connector, ZXing, JUnit).
6. Run lewat Maven JavaFX plugin atau langsung run Main class dari IDE.
7. Simpan kredensial DB di file config terpisah (jangan hardcode password di kode, apalagi di-commit ke GitHub).

---

## 7. Konvensi Biar Gak Berantakan

- **Branch**: `fitur/nama-fitur` (contoh: `fitur/absensi-qr`), jangan push langsung ke `main`.
- **Commit message**: jelas, bukan "update" doang. Contoh: `feat: tambah validasi token QR expired`.
- **Pull Request**: minimal 1 orang lain review sebelum merge, biar semua paham kode satu sama lain (juga jadi bukti kontribusi pas demo).
- **Naming**: class PascalCase, method/variable camelCase, konstanta UPPER_SNAKE_CASE — standar Java biasa.
- **Jangan taruh logic bisnis di UI controller.**

---

## 8. Checklist Sebelum Demo/Submit

- [ ] Semua fitur inti jalan end-to-end (bukan cuma individual testing).
- [ ] Unit test jalan semua (`mvn test` hijau).
- [ ] Tidak ada password/API key ke-commit di repo.
- [ ] Setiap anggota bisa jelasin fitur, class, dan test punya dia sendiri.
- [ ] Database schema final gak berubah mendadak di minggu akhir.
- [ ] Dokumen (proposal revisi) & class diagram sinkron sama kode final.
