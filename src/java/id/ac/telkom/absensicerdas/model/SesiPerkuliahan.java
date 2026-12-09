package id.ac.telkom.absensicerdas.model;

import java.time.LocalDateTime;

public class SesiPerkuliahan {
    private String idSesi;
    private String idKelas;
    private int pertemuanKe;
    private String topik;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;
    private StatusSesi status;
    private MetodeAbsensiType metode;
    private String qrToken;
    private LocalDateTime qrExpiredAt;

    public SesiPerkuliahan(String idSesi, String idKelas, int pertemuanKe, String topik,
                           LocalDateTime waktuMulai, LocalDateTime waktuSelesai,
                           StatusSesi status, MetodeAbsensiType metode) {
        this.idSesi = idSesi;
        this.idKelas = idKelas;
        this.pertemuanKe = pertemuanKe;
        this.topik = topik;
        this.waktuMulai = waktuMulai;
        this.waktuSelesai = waktuSelesai;
        this.status = status;
        this.metode = metode;
    }

    public boolean isAktif() {
        return status == StatusSesi.AKTIF;
    }

    public boolean isTokenValid(String token) {
        if (qrToken == null || token == null) return false;
        if (!qrToken.equalsIgnoreCase(token.trim())) return false;
        return qrExpiredAt == null || LocalDateTime.now().isBefore(qrExpiredAt);
    }

    public String getIdSesi() { return idSesi; }
    public String getIdKelas() { return idKelas; }
    public int getPertemuanKe() { return pertemuanKe; }
    public String getTopik() { return topik; }
    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public StatusSesi getStatus() { return status; }
    public void setStatus(StatusSesi status) { this.status = status; }
    public MetodeAbsensiType getMetode() { return metode; }
    public void setMetode(MetodeAbsensiType metode) { this.metode = metode; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public LocalDateTime getQrExpiredAt() { return qrExpiredAt; }
    public void setQrExpiredAt(LocalDateTime qrExpiredAt) { this.qrExpiredAt = qrExpiredAt; }
}
