package id.ac.telkom.absensicerdas.analytics;

import id.ac.telkom.absensicerdas.model.Absensi;
import id.ac.telkom.absensicerdas.model.StatusAbsensi;
import java.util.List;

public class AnalisisPersentaseKehadiran implements AnalisisKehadiran<Double> {
    @Override
    public Double hitung(List<Absensi> daftarAbsensi, int totalSesi) {
        if (totalSesi <= 0) return 100.0;
        long hadir = daftarAbsensi.stream()
                .filter(a -> a.getStatus() == StatusAbsensi.HADIR || a.getStatus() == StatusAbsensi.TERLAMBAT)
                .count();
        return Math.round(((double) hadir / totalSesi) * 1000.0) / 10.0;
    }
}
