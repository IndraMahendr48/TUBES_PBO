package id.ac.telkom.absensicerdas.analytics;

import id.ac.telkom.absensicerdas.model.Absensi;
import java.util.List;

public interface AnalisisKehadiran<T> {
    T hitung(List<Absensi> daftarAbsensi, int totalSesi);
}
