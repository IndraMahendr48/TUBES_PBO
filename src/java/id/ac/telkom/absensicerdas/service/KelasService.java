package id.ac.telkom.absensicerdas.service;

import id.ac.telkom.absensicerdas.attendance.AbsensiQRCode;
import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.repository.KelasRepository;
import id.ac.telkom.absensicerdas.repository.PenggunaRepository;
import id.ac.telkom.absensicerdas.repository.SesiRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class KelasService {
    private final KelasRepository kelasRepo = new KelasRepository();
    private final SesiRepository sesiRepo = new SesiRepository();
    private final PenggunaRepository penggunaRepo = new PenggunaRepository();

    public List<KelasKuliah> getKelasUntukPengguna(Pengguna pengguna) {
        if (pengguna instanceof Dosen) {
            return kelasRepo.findByDosenNip(((Dosen) pengguna).getNip());
        } else if (pengguna instanceof Mahasiswa) {
            return kelasRepo.findByMahasiswaNim(((Mahasiswa) pengguna).getNim());
        }
        return kelasRepo.findAll();
    }

    public Optional<KelasKuliah> findKelasById(String idKelas) {
        return kelasRepo.findById(idKelas);
    }

    public List<SesiPerkuliahan> getSesiByKelas(String idKelas) {
        return sesiRepo.findByKelas(idKelas);
    }

    public List<SesiPerkuliahan> getSemuaSesi() {
        return sesiRepo.findAll();
    }

    public List<SesiPerkuliahan> getSesiAktif() {
        return sesiRepo.findAktif();
    }

    public Optional<SesiPerkuliahan> findSesiById(String idSesi) {
        return sesiRepo.findById(idSesi);
    }

    public List<Mahasiswa> getPesertaKelas(String idKelas) {
        Optional<KelasKuliah> kelasOpt = kelasRepo.findById(idKelas);
        if (kelasOpt.isEmpty()) return List.of();
        List<String> nims = kelasOpt.get().getDaftarNimPeserta();
        return penggunaRepo.findAllMahasiswa().stream()
                .filter(m -> nims.contains(m.getNim()))
                .collect(Collectors.toList());
    }

    public SesiPerkuliahan bukaSesiBaru(String idKelas, String topik, MetodeAbsensiType metode, int durasiMenit) {
        List<SesiPerkuliahan> existing = sesiRepo.findByKelas(idKelas);
        int pertemuanBaru = existing.size() + 1;
        String idSesi = "SES-" + String.format("%02d", sesiRepo.findAll().size() + 1);
        LocalDateTime now = LocalDateTime.now();
        SesiPerkuliahan sesi = new SesiPerkuliahan(
                idSesi, idKelas, pertemuanBaru,
                (topik == null || topik.trim().isEmpty()) ? "Pertemuan " + pertemuanBaru : topik.trim(),
                now, now.plusMinutes(Math.max(15, durasiMenit)),
                StatusSesi.AKTIF, metode
        );
        if (metode == MetodeAbsensiType.QR_CODE) {
            sesi.setQrToken(AbsensiQRCode.generateToken(idSesi));
            sesi.setQrExpiredAt(now.plusMinutes(Math.max(5, durasiMenit)));
        }
        sesiRepo.save(sesi);
        return sesi;
    }

    public void tutupSesi(String idSesi) {
        sesiRepo.findById(idSesi).ifPresent(s -> {
            s.setStatus(StatusSesi.SELESAI);
            sesiRepo.save(s);
        });
    }
}
