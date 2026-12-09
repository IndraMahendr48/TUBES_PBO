package id.ac.telkom.absensicerdas.service;

import id.ac.telkom.absensicerdas.attendance.AbsensiManual;
import id.ac.telkom.absensicerdas.attendance.AbsensiQRCode;
import id.ac.telkom.absensicerdas.attendance.MetodeAbsensi;
import id.ac.telkom.absensicerdas.exception.AbsensiDuplikatException;
import id.ac.telkom.absensicerdas.exception.SesiTidakAktifException;
import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.repository.AbsensiRepository;
import id.ac.telkom.absensicerdas.repository.KelasRepository;
import id.ac.telkom.absensicerdas.repository.SesiRepository;
import java.util.List;

public class AbsensiService {
    private final AbsensiRepository absensiRepo = new AbsensiRepository();
    private final SesiRepository sesiRepo = new SesiRepository();
    private final KelasRepository kelasRepo = new KelasRepository();
    private final RekapService rekapService = new RekapService();
    private final NotifikasiService notifikasiService = new NotifikasiService();

    private final MetodeAbsensi manualHandler = new AbsensiManual();
    private final MetodeAbsensi qrHandler = new AbsensiQRCode();

    public Absensi catatAbsensiManual(String idSesi, String nim, StatusAbsensi status, String keterangan)
            throws SesiTidakAktifException, AbsensiDuplikatException {
        SesiPerkuliahan sesi = sesiRepo.findById(idSesi)
                .orElseThrow(() -> new SesiTidakAktifException("Sesi tidak ditemukan."));
        KelasKuliah kelas = kelasRepo.findById(sesi.getIdKelas())
                .orElseThrow(() -> new SesiTidakAktifException("Kelas tidak ditemukan."));

        if (!kelas.isPeserta(nim)) {
            throw new SesiTidakAktifException("Mahasiswa dengan NIM " + nim + " tidak terdaftar di kelas ini.");
        }
        if (absensiRepo.existsBySesiAndNim(idSesi, nim)) {
            throw new AbsensiDuplikatException("Mahasiswa NIM " + nim + " sudah tercatat absensinya pada sesi ini.");
        }

        Absensi absensi = manualHandler.catatKehadiran(sesi, nim, status, keterangan);
        absensiRepo.save(absensi);

        double persen = rekapService.hitungPersentaseMahasiswaDiKelas(nim, kelas.getIdKelas());
        notifikasiService.kirimPeringatanJikaBerisiko(nim, kelas, persen);
        return absensi;
    }

    public Absensi catatAbsensiQR(String idSesi, String nim, String tokenInput)
            throws SesiTidakAktifException, AbsensiDuplikatException {
        SesiPerkuliahan sesi = sesiRepo.findById(idSesi)
                .orElseThrow(() -> new SesiTidakAktifException("Sesi tidak ditemukan."));
        KelasKuliah kelas = kelasRepo.findById(sesi.getIdKelas())
                .orElseThrow(() -> new SesiTidakAktifException("Kelas tidak ditemukan."));

        if (!kelas.isPeserta(nim)) {
            throw new SesiTidakAktifException("Anda tidak terdaftar sebagai peserta di kelas ini.");
        }
        if (absensiRepo.existsBySesiAndNim(idSesi, nim)) {
            throw new AbsensiDuplikatException("Anda sudah melakukan absensi pada sesi ini (anti-duplikat).");
        }

        Absensi absensi = qrHandler.catatKehadiran(sesi, nim, null, tokenInput);
        absensiRepo.save(absensi);

        double persen = rekapService.hitungPersentaseMahasiswaDiKelas(nim, kelas.getIdKelas());
        notifikasiService.kirimPeringatanJikaBerisiko(nim, kelas, persen);
        return absensi;
    }

    public List<Absensi> getAbsensiBySesi(String idSesi) {
        return absensiRepo.findBySesi(idSesi);
    }

    public List<Absensi> getAbsensiByNim(String nim) {
        return absensiRepo.findByNim(nim);
    }

    public List<Absensi> getSemuaAbsensi() {
        return absensiRepo.findAll();
    }
}
