package id.ac.telkom.absensicerdas.attendance;

import id.ac.telkom.absensicerdas.exception.SesiTidakAktifException;
import id.ac.telkom.absensicerdas.model.Absensi;
import id.ac.telkom.absensicerdas.model.MetodeAbsensiType;
import id.ac.telkom.absensicerdas.model.SesiPerkuliahan;
import id.ac.telkom.absensicerdas.model.StatusAbsensi;
import java.time.LocalDateTime;
import java.util.UUID;

public class AbsensiManual implements MetodeAbsensi {
    @Override
    public Absensi catatKehadiran(SesiPerkuliahan sesi, String nim, StatusAbsensi status, String keterangan)
            throws SesiTidakAktifException {
        if (sesi == null || !sesi.isAktif()) {
            throw new SesiTidakAktifException("Sesi perkuliahan tidak aktif untuk pencatatan absensi manual.");
        }
        String id = "ABS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String ket = (keterangan == null || keterangan.trim().isEmpty()) ? "Dicatat manual oleh dosen" : keterangan.trim();
        return new Absensi(id, sesi.getIdSesi(), nim, LocalDateTime.now(), status, MetodeAbsensiType.MANUAL, ket);
    }
}
