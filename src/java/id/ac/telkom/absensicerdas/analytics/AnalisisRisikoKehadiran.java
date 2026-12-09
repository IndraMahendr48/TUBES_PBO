package id.ac.telkom.absensicerdas.analytics;

import id.ac.telkom.absensicerdas.model.Absensi;
import java.util.List;

public class AnalisisRisikoKehadiran implements AnalisisKehadiran<String> {
    public static final double AMBANG_MINIMAL = 75.0;
    private final AnalisisPersentaseKehadiran persentaseAnalyzer = new AnalisisPersentaseKehadiran();

    @Override
    public String hitung(List<Absensi> daftarAbsensi, int totalSesi) {
        double persen = persentaseAnalyzer.hitung(daftarAbsensi, totalSesi);
        if (persen < AMBANG_MINIMAL) {
            return "BERISIKO (<75%)";
        } else if (persen < 85.0) {
            return "WASPADA";
        }
        return "AMAN";
    }
}
