package id.ac.telkom.absensicerdas.model;

public class Dosen extends Pengguna {
    private String nip;
    private String keahlian;

    public Dosen(String idPengguna, String nama, String email, String passwordHash,
                 String nip, String keahlian) {
        super(idPengguna, nama, email, passwordHash, Role.DOSEN, true);
        this.nip = nip;
        this.keahlian = keahlian;
    }

    @Override
    public String getIdentitasUtama() {
        return nip;
    }

    public String getNip() { return nip; }
    public void setNip(String nip) { this.nip = nip; }

    public String getKeahlian() { return keahlian; }
    public void setKeahlian(String keahlian) { this.keahlian = keahlian; }
}
