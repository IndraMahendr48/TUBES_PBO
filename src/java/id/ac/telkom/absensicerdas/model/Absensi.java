package id.ac.telkom.absensicerdas.model;

import java.time.LocalDateTime;

public class Absensi {
    private String idAbsensi;
    private String idSesi;
    private String nim;
    private LocalDateTime waktuCatat;
    private StatusAbsensi status;
    private MetodeAbsensiType metode;
    private String keterangan;

    public Absensi(String idAbsensi, String idSesi, String nim, LocalDateTime waktuCatat,
                   StatusAbsensi status, MetodeAbsensiType metode, String keterangan) {
        this.idAbsensi = idAbsensi;
        this.idSesi = idSesi;
        this.nim = nim;
        this.waktuCatat = waktuCatat;
        this.status = status;
        this.metode = metode;
        this.keterangan = keterangan;
    }

    public String getIdAbsensi() { return idAbsensi; }
    public String getIdSesi() { return idSesi; }
    public String getNim() { return nim; }
    public LocalDateTime getWaktuCatat() { return waktuCatat; }
    public StatusAbsensi getStatus() { return status; }
    public void setStatus(StatusAbsensi status) { this.status = status; }
    public MetodeAbsensiType getMetode() { return metode; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}
