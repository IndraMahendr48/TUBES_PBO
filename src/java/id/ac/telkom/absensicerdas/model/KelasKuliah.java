package id.ac.telkom.absensicerdas.model;

import java.util.ArrayList;
import java.util.List;

public class KelasKuliah {
    private String idKelas;
    private MataKuliah mataKuliah;
    private Dosen dosenPengampu;
    private String namaKelas;
    private String semester;
    private String jadwalRingkas;
    private String ruang;
    private List<String> daftarNimPeserta;

    public KelasKuliah(String idKelas, MataKuliah mataKuliah, Dosen dosenPengampu,
                       String namaKelas, String semester, String jadwalRingkas, String ruang) {
        this.idKelas = idKelas;
        this.mataKuliah = mataKuliah;
        this.dosenPengampu = dosenPengampu;
        this.namaKelas = namaKelas;
        this.semester = semester;
        this.jadwalRingkas = jadwalRingkas;
        this.ruang = ruang;
        this.daftarNimPeserta = new ArrayList<>();
    }

    public void tambahPeserta(String nim) {
        if (!daftarNimPeserta.contains(nim)) {
            daftarNimPeserta.add(nim);
        }
    }

    public boolean isPeserta(String nim) {
        return daftarNimPeserta.contains(nim);
    }

    public String getIdKelas() { return idKelas; }
    public MataKuliah getMataKuliah() { return mataKuliah; }
    public Dosen getDosenPengampu() { return dosenPengampu; }
    public String getNamaKelas() { return namaKelas; }
    public String getSemester() { return semester; }
    public String getJadwalRingkas() { return jadwalRingkas; }
    public String getRuang() { return ruang; }
    public List<String> getDaftarNimPeserta() { return daftarNimPeserta; }
}
