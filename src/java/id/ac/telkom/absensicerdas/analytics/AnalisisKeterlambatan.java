package id.ac.telkom.absensicerdas.analytics;

import id.ac.telkom.absensicerdas.model.Absensi;
import id.ac.telkom.absensicerdas.model.StatusAbsensi;
import java.util.List;

public class AnalisisKeterlambatan implements AnalisisKehadiran<Integer> {
    @Override
    public Integer hitung(List<Absensi> daftarAbsensi, int totalSesi) {
        return (int) daftarAbsensi.stream()
                .filter(a -> a.getStatus() == StatusAbsensi.TERLAMBAT)
                .count();
    }
}
