package id.ac.telkom.absensicerdas.attendance;

import id.ac.telkom.absensicerdas.exception.SesiTidakAktifException;
import id.ac.telkom.absensicerdas.model.Absensi;
import id.ac.telkom.absensicerdas.model.SesiPerkuliahan;
import id.ac.telkom.absensicerdas.model.StatusAbsensi;

public interface MetodeAbsensi {
    Absensi catatKehadiran(SesiPerkuliahan sesi, String nim, StatusAbsensi status, String payload)
            throws SesiTidakAktifException;
}
