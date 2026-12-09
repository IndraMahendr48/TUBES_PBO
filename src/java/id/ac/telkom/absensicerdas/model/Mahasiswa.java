package id.ac.telkom.absensicerdas.model;

public class Mahasiswa extends Pengguna {
    private String nim;
    private String programStudi;
    private int angkatan;

    public Mahasiswa(String idPengguna, String nama, String email, String passwordHash,
                     String nim, String programStudi, int angkatan) {
        super(idPengguna, nama, email, passwordHash, Role.MAHASISWA, true);
        this.nim = nim;
        this.programStudi = programStudi;
        this.angkatan = angkatan;
    }

    @Override
    public String getIdentitasUtama() {
        return nim;
    }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getProgramStudi() { return programStudi; }
    public void setProgramStudi(String programStudi) { this.programStudi = programStudi; }

    public int getAngkatan() { return angkatan; }
    public void setAngkatan(int angkatan) { this.angkatan = angkatan; }
}
