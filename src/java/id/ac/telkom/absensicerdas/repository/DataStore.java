package id.ac.telkom.absensicerdas.repository;

import id.ac.telkom.absensicerdas.attendance.AbsensiQRCode;
import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.util.AppUtil;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Penyimpanan data statis/in-memory (singleton) untuk implementasi Java MVC
 * sebelum integrasi penuh ke MySQL JDBC.
 */
public class DataStore {
    private static final DataStore INSTANCE = new DataStore();

    public final Map<String, Pengguna> penggunaMap = new ConcurrentHashMap<>();
    public final Map<String, MataKuliah> mataKuliahMap = new ConcurrentHashMap<>();
    public final Map<String, KelasKuliah> kelasMap = new ConcurrentHashMap<>();
    public final Map<String, SesiPerkuliahan> sesiMap = new ConcurrentHashMap<>();
    public final Map<String, Absensi> absensiMap = new ConcurrentHashMap<>();
    public final Map<String, Notifikasi> notifikasiMap = new ConcurrentHashMap<>();

    private DataStore() {
        seedData();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    private void seedData() {
        String passHash = AppUtil.hashPassword("123456");

        // 1. Pengguna (Admin, Dosen, Mahasiswa)
        Admin admin = new Admin("USR-ADM1", "Admin Akademik", "admin@telkomuniversity.ac.id", passHash, "ADM-01");
        Dosen dosen1 = new Dosen("USR-DSN1", "Dr. Budi Santoso, M.T.", "dosen@telkomuniversity.ac.id", passHash, "198501012010", "Rekayasa Perangkat Lunak");
        Dosen dosen2 = new Dosen("USR-DSN2", "Siti Rahmawati, M.Kom.", "siti@telkomuniversity.ac.id", passHash, "198803122014", "Sains Data");

        Mahasiswa m1 = new Mahasiswa("USR-MHS1", "Indra Mahendra", "indra@student.telkomuniversity.ac.id", passHash, "103052400090", "S1 Sains Data", 2024);
        Mahasiswa m2 = new Mahasiswa("USR-MHS2", "Habibie Pratama", "habibie@student.telkomuniversity.ac.id", passHash, "103052400091", "S1 Sains Data", 2024);
        Mahasiswa m3 = new Mahasiswa("USR-MHS3", "Alexander Wijaya", "alexander@student.telkomuniversity.ac.id", passHash, "103052400092", "S1 Sains Data", 2024);
        Mahasiswa m4 = new Mahasiswa("USR-MHS4", "Chavanraja Putra", "chavanraja@student.telkomuniversity.ac.id", passHash, "103052400093", "S1 Sains Data", 2024);
        Mahasiswa m5 = new Mahasiswa("USR-MHS5", "Muflih Ramadhan", "muflih@student.telkomuniversity.ac.id", passHash, "103052400094", "S1 Sains Data", 2024);
        Mahasiswa m6 = new Mahasiswa("USR-MHS6", "Randi Saputra", "randi@student.telkomuniversity.ac.id", passHash, "103052400095", "S1 Sains Data", 2024);

        for (Pengguna p : new Pengguna[]{admin, dosen1, dosen2, m1, m2, m3, m4, m5, m6}) {
            penggunaMap.put(p.getIdPengguna(), p);
        }

        // 2. Mata Kuliah
        MataKuliah mk1 = new MataKuliah("CSH301", "Pemrograman Berorientasi Objek", 4);
        MataKuliah mk2 = new MataKuliah("DSH305", "Rekayasa Sistem Informasi", 3);
        mataKuliahMap.put(mk1.getKodeMk(), mk1);
        mataKuliahMap.put(mk2.getKodeMk(), mk2);

        // 3. Kelas Kuliah
        KelasKuliah k1 = new KelasKuliah("KLS-PBO1", mk1, dosen1, "DS-48-02", "Ganjil 2026/2027", "Senin, 08:30 - 11:30", "TULT-0704");
        KelasKuliah k2 = new KelasKuliah("KLS-RSI1", mk2, dosen2, "DS-48-02", "Ganjil 2026/2027", "Rabu, 13:30 - 16:00", "TULT-0602");

        for (Mahasiswa m : new Mahasiswa[]{m1, m2, m3, m4, m5, m6}) {
            k1.tambahPeserta(m.getNim());
            k2.tambahPeserta(m.getNim());
        }
        kelasMap.put(k1.getIdKelas(), k1);
        kelasMap.put(k2.getIdKelas(), k2);

        // 4. Sesi Perkuliahan (3 sesi selesai + 1 sesi aktif QR Code untuk demo langsung)
        LocalDateTime now = LocalDateTime.now();
        SesiPerkuliahan s1 = new SesiPerkuliahan("SES-01", k1.getIdKelas(), 1, "Konsep Dasar OOP & Enkapsulasi",
                now.minusDays(21), now.minusDays(21).plusHours(3), StatusSesi.SELESAI, MetodeAbsensiType.MANUAL);
        SesiPerkuliahan s2 = new SesiPerkuliahan("SES-02", k1.getIdKelas(), 2, "Inheritance, Polymorphism & Interface",
                now.minusDays(14), now.minusDays(14).plusHours(3), StatusSesi.SELESAI, MetodeAbsensiType.QR_CODE);
        SesiPerkuliahan s3 = new SesiPerkuliahan("SES-03", k1.getIdKelas(), 3, "Arsitektur Java MVC (Servlet & JSP)",
                now.minusDays(7), now.minusDays(7).plusHours(3), StatusSesi.SELESAI, MetodeAbsensiType.QR_CODE);
        SesiPerkuliahan s4 = new SesiPerkuliahan("SES-04", k1.getIdKelas(), 4, "Implementasi Sistem Absensi Cerdas",
                now.minusMinutes(5), now.plusHours(2), StatusSesi.AKTIF, MetodeAbsensiType.QR_CODE);
        s4.setQrToken(AbsensiQRCode.generateToken(s4.getIdSesi()));
        s4.setQrExpiredAt(now.plusMinutes(45));

        SesiPerkuliahan s5 = new SesiPerkuliahan("SES-05", k2.getIdKelas(), 1, "Analisis Kebutuhan & Pemodelan ERD",
                now.minusDays(5), now.minusDays(5).plusHours(2), StatusSesi.SELESAI, MetodeAbsensiType.MANUAL);

        for (SesiPerkuliahan s : new SesiPerkuliahan[]{s1, s2, s3, s4, s5}) {
            sesiMap.put(s.getIdSesi(), s);
        }

        // 5. Absensi Dummy (biar terlihat variasi AMAN, WASPADA, dan BERISIKO <75%)
        addAbs("ABS-001", "SES-01", m1.getNim(), s1.getWaktuMulai().plusMinutes(3), StatusAbsensi.HADIR, MetodeAbsensiType.MANUAL, "Hadir tepat waktu");
        addAbs("ABS-002", "SES-02", m1.getNim(), s2.getWaktuMulai().plusMinutes(5), StatusAbsensi.HADIR, MetodeAbsensiType.QR_CODE, "Scan QR");
        addAbs("ABS-003", "SES-03", m1.getNim(), s3.getWaktuMulai().plusMinutes(18), StatusAbsensi.TERLAMBAT, MetodeAbsensiType.QR_CODE, "Terlambat 18 menit");

        addAbs("ABS-004", "SES-01", m2.getNim(), s1.getWaktuMulai().plusMinutes(2), StatusAbsensi.HADIR, MetodeAbsensiType.MANUAL, "Hadir");
        addAbs("ABS-005", "SES-02", m2.getNim(), s2.getWaktuMulai().plusMinutes(4), StatusAbsensi.HADIR, MetodeAbsensiType.QR_CODE, "Scan QR");
        addAbs("ABS-006", "SES-03", m2.getNim(), s3.getWaktuMulai().plusMinutes(1), StatusAbsensi.HADIR, MetodeAbsensiType.QR_CODE, "Scan QR");

        addAbs("ABS-007", "SES-01", m3.getNim(), s1.getWaktuMulai().plusMinutes(5), StatusAbsensi.HADIR, MetodeAbsensiType.MANUAL, "Hadir");
        addAbs("ABS-008", "SES-02", m3.getNim(), s2.getWaktuMulai().plusMinutes(20), StatusAbsensi.TERLAMBAT, MetodeAbsensiType.QR_CODE, "Terlambat");
        addAbs("ABS-009", "SES-03", m3.getNim(), s3.getWaktuMulai().plusMinutes(2), StatusAbsensi.IZIN, MetodeAbsensiType.MANUAL, "Izin kegiatan lomba");

        // Chavanraja sengaja dibuat <75% (1 hadir dari 3 sesi selesai) untuk memicu peringatan risiko!
        addAbs("ABS-010", "SES-01", m4.getNim(), s1.getWaktuMulai().plusMinutes(4), StatusAbsensi.HADIR, MetodeAbsensiType.MANUAL, "Hadir");
        addAbs("ABS-011", "SES-02", m4.getNim(), s2.getWaktuMulai(), StatusAbsensi.ALPA, MetodeAbsensiType.MANUAL, "Tanpa keterangan");
        addAbs("ABS-012", "SES-03", m4.getNim(), s3.getWaktuMulai(), StatusAbsensi.ALPA, MetodeAbsensiType.MANUAL, "Tanpa keterangan");

        addAbs("ABS-013", "SES-01", m5.getNim(), s1.getWaktuMulai().plusMinutes(1), StatusAbsensi.HADIR, MetodeAbsensiType.MANUAL, "Hadir");
        addAbs("ABS-014", "SES-02", m5.getNim(), s2.getWaktuMulai().plusMinutes(3), StatusAbsensi.HADIR, MetodeAbsensiType.QR_CODE, "Scan QR");
        addAbs("ABS-015", "SES-03", m5.getNim(), s3.getWaktuMulai().plusMinutes(2), StatusAbsensi.SAKIT, MetodeAbsensiType.MANUAL, "Surat dokter");

        addAbs("ABS-016", "SES-01", m6.getNim(), s1.getWaktuMulai().plusMinutes(2), StatusAbsensi.HADIR, MetodeAbsensiType.MANUAL, "Hadir");
        addAbs("ABS-017", "SES-02", m6.getNim(), s2.getWaktuMulai().plusMinutes(6), StatusAbsensi.HADIR, MetodeAbsensiType.QR_CODE, "Scan QR");
        addAbs("ABS-018", "SES-03", m6.getNim(), s3.getWaktuMulai().plusMinutes(4), StatusAbsensi.HADIR, MetodeAbsensiType.QR_CODE, "Scan QR");

        // 6. Notifikasi awal
        Notifikasi n1 = new Notifikasi("NTF-001", m4.getIdPengguna(), "PERINGATAN_KEHADIRAN",
                "Kehadiran Anda di kelas Pemrograman Berorientasi Objek (DS-48-02) berada di bawah 75%. Segera tingkatkan kehadiran agar tetap memenuhi syarat UAS.",
                now.minusHours(3));
        Notifikasi n2 = new Notifikasi("NTF-002", m1.getIdPengguna(), "SESI_AKTIF",
                "Sesi Pertemuan 4 Pemrograman Berorientasi Objek telah dibuka oleh Dr. Budi Santoso, M.T. Gunakan token QR untuk melakukan presensi.",
                now.minusMinutes(5));
        notifikasiMap.put(n1.getIdNotifikasi(), n1);
        notifikasiMap.put(n2.getIdNotifikasi(), n2);
    }

    private void addAbs(String id, String idSesi, String nim, LocalDateTime waktu,
                        StatusAbsensi status, MetodeAbsensiType metode, String ket) {
        absensiMap.put(id, new Absensi(id, idSesi, nim, waktu, status, metode, ket));
    }
}
