package id.ac.telkom.absensicerdas.model;

public class Admin extends Pengguna {
    private String kodeAdmin;

    public Admin(String idPengguna, String nama, String email, String passwordHash, String kodeAdmin) {
        super(idPengguna, nama, email, passwordHash, Role.ADMIN, true);
        this.kodeAdmin = kodeAdmin;
    }

    @Override
    public String getIdentitasUtama() {
        return kodeAdmin;
    }

    public String getKodeAdmin() { return kodeAdmin; }
    public void setKodeAdmin(String kodeAdmin) { this.kodeAdmin = kodeAdmin; }
}
