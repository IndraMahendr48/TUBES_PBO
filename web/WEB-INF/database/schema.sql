-- Schema Database Sistem Absensi Cerdas (sesuai plan_pengerjaan_tim.md)
CREATE DATABASE IF NOT EXISTS absensi_cerdas;
USE absensi_cerdas;

CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'DOSEN', 'MAHASISWA') NOT NULL,
    status_akun BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS mahasiswa (
    nim VARCHAR(20) PRIMARY KEY,
    id_pengguna VARCHAR(20) NOT NULL UNIQUE,
    program_studi VARCHAR(80) NOT NULL,
    angkatan INT NOT NULL,
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

CREATE TABLE IF NOT EXISTS dosen (
    nip VARCHAR(30) PRIMARY KEY,
    id_pengguna VARCHAR(20) NOT NULL UNIQUE,
    keahlian VARCHAR(100),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

CREATE TABLE IF NOT EXISTS mata_kuliah (
    kode_mk VARCHAR(20) PRIMARY KEY,
    nama_mk VARCHAR(120) NOT NULL,
    sks INT NOT NULL
);

CREATE TABLE IF NOT EXISTS kelas_kuliah (
    id_kelas VARCHAR(20) PRIMARY KEY,
    kode_mk VARCHAR(20) NOT NULL,
    nip VARCHAR(30) NOT NULL,
    nama_kelas VARCHAR(30) NOT NULL,
    semester VARCHAR(30) NOT NULL,
    FOREIGN KEY (kode_mk) REFERENCES mata_kuliah(kode_mk),
    FOREIGN KEY (nip) REFERENCES dosen(nip)
);

CREATE TABLE IF NOT EXISTS peserta_kelas (
    id_peserta INT AUTO_INCREMENT PRIMARY KEY,
    id_kelas VARCHAR(20) NOT NULL,
    nim VARCHAR(20) NOT NULL,
    tanggal_bergabung DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'AKTIF',
    UNIQUE KEY uq_peserta_kelas (id_kelas, nim),
    FOREIGN KEY (id_kelas) REFERENCES kelas_kuliah(id_kelas),
    FOREIGN KEY (nim) REFERENCES mahasiswa(nim)
);

CREATE TABLE IF NOT EXISTS jadwal_kuliah (
    id_jadwal INT AUTO_INCREMENT PRIMARY KEY,
    id_kelas VARCHAR(20) NOT NULL,
    hari VARCHAR(20) NOT NULL,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL,
    ruang VARCHAR(30) NOT NULL,
    FOREIGN KEY (id_kelas) REFERENCES kelas_kuliah(id_kelas)
);

CREATE TABLE IF NOT EXISTS sesi_perkuliahan (
    id_sesi VARCHAR(20) PRIMARY KEY,
    id_kelas VARCHAR(20) NOT NULL,
    pertemuan_ke INT NOT NULL,
    topik VARCHAR(150),
    waktu_mulai DATETIME NOT NULL,
    waktu_selesai DATETIME NOT NULL,
    status ENUM('TERJADWAL', 'AKTIF', 'SELESAI') NOT NULL,
    metode ENUM('MANUAL', 'QR_CODE') NOT NULL,
    qr_token VARCHAR(64),
    qr_expired_at DATETIME,
    FOREIGN KEY (id_kelas) REFERENCES kelas_kuliah(id_kelas)
);

CREATE TABLE IF NOT EXISTS absensi (
    id_absensi VARCHAR(20) PRIMARY KEY,
    id_sesi VARCHAR(20) NOT NULL,
    nim VARCHAR(20) NOT NULL,
    waktu_catat DATETIME NOT NULL,
    status ENUM('HADIR', 'TERLAMBAT', 'IZIN', 'SAKIT', 'ALPA') NOT NULL,
    metode ENUM('MANUAL', 'QR_CODE') NOT NULL,
    keterangan VARCHAR(255),
    UNIQUE KEY uq_absensi_sesi_nim (id_sesi, nim),
    FOREIGN KEY (id_sesi) REFERENCES sesi_perkuliahan(id_sesi),
    FOREIGN KEY (nim) REFERENCES mahasiswa(nim)
);

CREATE TABLE IF NOT EXISTS notifikasi (
    id_notifikasi VARCHAR(20) PRIMARY KEY,
    id_pengguna VARCHAR(20) NOT NULL,
    jenis VARCHAR(50) NOT NULL,
    pesan TEXT NOT NULL,
    waktu_buat DATETIME NOT NULL,
    sudah_dibaca BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);
