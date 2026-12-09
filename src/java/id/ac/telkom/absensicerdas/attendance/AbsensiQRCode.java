package id.ac.telkom.absensicerdas.attendance;

import id.ac.telkom.absensicerdas.exception.SesiTidakAktifException;
import id.ac.telkom.absensicerdas.model.Absensi;
import id.ac.telkom.absensicerdas.model.MetodeAbsensiType;
import id.ac.telkom.absensicerdas.model.SesiPerkuliahan;
import id.ac.telkom.absensicerdas.model.StatusAbsensi;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public class AbsensiQRCode implements MetodeAbsensi {

    public static String generateToken(String idSesi) {
        String rand = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "QR-" + idSesi + "-" + rand;
    }

    @Override
    public Absensi catatKehadiran(SesiPerkuliahan sesi, String nim, StatusAbsensi status, String tokenInput)
            throws SesiTidakAktifException {
        if (sesi == null || !sesi.isAktif()) {
            throw new SesiTidakAktifException("Sesi perkuliahan sudah ditutup atau belum aktif.");
        }
        if (!sesi.isTokenValid(tokenInput)) {
            throw new SesiTidakAktifException("Token QR tidak valid atau masa berlaku token sudah habis.");
        }
        LocalDateTime now = LocalDateTime.now();
        // Jika lewat >15 menit dari waktu mulai sesi, otomatis TERLAMBAT
        StatusAbsensi finalStatus = status;
        if (finalStatus == null) {
            long menitLewat = Duration.between(sesi.getWaktuMulai(), now).toMinutes();
            finalStatus = (menitLewat > 15) ? StatusAbsensi.TERLAMBAT : StatusAbsensi.HADIR;
        }
        String id = "ABS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Absensi(id, sesi.getIdSesi(), nim, now, finalStatus, MetodeAbsensiType.QR_CODE,
                "Scan/Input QR Token: " + tokenInput.trim());
    }
}
