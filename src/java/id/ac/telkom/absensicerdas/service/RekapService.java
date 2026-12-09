package id.ac.telkom.absensicerdas.service;

import id.ac.telkom.absensicerdas.analytics.AnalisisKeterlambatan;
import id.ac.telkom.absensicerdas.analytics.AnalisisPersentaseKehadiran;
import id.ac.telkom.absensicerdas.analytics.AnalisisRisikoKehadiran;
import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.repository.AbsensiRepository;
import id.ac.telkom.absensicerdas.repository.KelasRepository;
import id.ac.telkom.absensicerdas.repository.PenggunaRepository;
import id.ac.telkom.absensicerdas.repository.SesiRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RekapService {
    private final AbsensiRepository absensiRepo = new AbsensiRepository();
    private final SesiRepository sesiRepo = new SesiRepository();
    private final KelasRepository kelasRepo = new KelasRepository();
    private final PenggunaRepository penggunaRepo = new PenggunaRepository();

    private final AnalisisPersentaseKehadiran persentaseAnalyzer = new AnalisisPersentaseKehadiran();
    private final AnalisisKeterlambatan terlambatAnalyzer = new AnalisisKeterlambatan();
    private final AnalisisRisikoKehadiran risikoAnalyzer = new AnalisisRisikoKehadiran();

    public static class RekapMahasiswa {
        public final String nim;
        public final String nama;
        public final String namaKelas;
        public final int totalSesi;
        public final int jumlahHadir;
        public final int jumlahTerlambat;
        public final int jumlahIzinSakit;
        public final int jumlahAlpa;
        public final double persentase;
        public final String statusRisiko;

        public RekapMahasiswa(String nim, String nama, String namaKelas, int totalSesi,
                              int jumlahHadir, int jumlahTerlambat, int jumlahIzinSakit,
                              int jumlahAlpa, double persentase, String statusRisiko) {
            this.nim = nim;
            this.nama = nama;
            this.namaKelas = namaKelas;
            this.totalSesi = totalSesi;
            this.jumlahHadir = jumlahHadir;
            this.jumlahTerlambat = jumlahTerlambat;
            this.jumlahIzinSakit = jumlahIzinSakit;
            this.jumlahAlpa = jumlahAlpa;
            this.persentase = persentase;
            this.statusRisiko = statusRisiko;
        }
    }

    public List<RekapMahasiswa> getRekapKelas(String idKelas) {
        KelasKuliah kelas = kelasRepo.findById(idKelas).orElse(null);
        if (kelas == null) return List.of();

        List<SesiPerkuliahan> sesiKelas = sesiRepo.findByKelas(idKelas);
        Set<String> sesiIds = sesiKelas.stream().map(SesiPerkuliahan::getIdSesi).collect(Collectors.toSet());
        // Hitung total sesi yang sudah berjalan (SELESAI atau sudah ada absensinya)
        int totalSesi = (int) sesiKelas.stream()
                .filter(s -> s.getStatus() == StatusSesi.SELESAI || !absensiRepo.findBySesi(s.getIdSesi()).isEmpty())
                .count();

        List<RekapMahasiswa> hasil = new ArrayList<>();
        for (String nim : kelas.getDaftarNimPeserta()) {
            Mahasiswa m = penggunaRepo.findMahasiswaByNim(nim).orElse(null);
            if (m == null) continue;

            List<Absensi> absMhs = absensiRepo.findByNim(nim).stream()
                    .filter(a -> sesiIds.contains(a.getIdSesi()))
                    .collect(Collectors.toList());

            int hadir = (int) absMhs.stream().filter(a -> a.getStatus() == StatusAbsensi.HADIR).count();
            int terlambat = terlambatAnalyzer.hitung(absMhs, totalSesi);
            int izinSakit = (int) absMhs.stream()
                    .filter(a -> a.getStatus() == StatusAbsensi.IZIN || a.getStatus() == StatusAbsensi.SAKIT)
                    .count();
            int alpa = Math.max(0, totalSesi - (hadir + terlambat + izinSakit));
            double persen = persentaseAnalyzer.hitung(absMhs, totalSesi);
            String risiko = risikoAnalyzer.hitung(absMhs, totalSesi);

            hasil.add(new RekapMahasiswa(
                    m.getNim(), m.getNama(),
                    kelas.getMataKuliah().getNamaMk() + " (" + kelas.getNamaKelas() + ")",
                    totalSesi, hadir, terlambat, izinSakit, alpa, persen, risiko
            ));
        }
        return hasil;
    }

    public double hitungPersentaseMahasiswaDiKelas(String nim, String idKelas) {
        List<SesiPerkuliahan> sesiKelas = sesiRepo.findByKelas(idKelas);
        Set<String> sesiIds = sesiKelas.stream().map(SesiPerkuliahan::getIdSesi).collect(Collectors.toSet());
        int totalSesi = (int) sesiKelas.stream()
                .filter(s -> s.getStatus() == StatusSesi.SELESAI || !absensiRepo.findBySesi(s.getIdSesi()).isEmpty())
                .count();
        List<Absensi> absMhs = absensiRepo.findByNim(nim).stream()
                .filter(a -> sesiIds.contains(a.getIdSesi()))
                .collect(Collectors.toList());
        return persentaseAnalyzer.hitung(absMhs, totalSesi);
    }
}
