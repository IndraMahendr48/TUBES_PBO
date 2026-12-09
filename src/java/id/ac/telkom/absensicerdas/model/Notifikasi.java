package id.ac.telkom.absensicerdas.model;

import java.time.LocalDateTime;

public class Notifikasi {
    private String idNotifikasi;
    private String idPengguna;
    private String jenis;
    private String pesan;
    private LocalDateTime waktuBuat;
    private boolean sudahDibaca;

    public Notifikasi(String idNotifikasi, String idPengguna, String jenis, String pesan, LocalDateTime waktuBuat) {
        this.idNotifikasi = idNotifikasi;
        this.idPengguna = idPengguna;
        this.jenis = jenis;
        this.pesan = pesan;
        this.waktuBuat = waktuBuat;
        this.sudahDibaca = false;
    }

    public String getIdNotifikasi() { return idNotifikasi; }
    public String getIdPengguna() { return idPengguna; }
    public String getJenis() { return jenis; }
    public String getPesan() { return pesan; }
    public LocalDateTime getWaktuBuat() { return waktuBuat; }
    public boolean isSudahDibaca() { return sudahDibaca; }
    public void setSudahDibaca(boolean sudahDibaca) { this.sudahDibaca = sudahDibaca; }
}
