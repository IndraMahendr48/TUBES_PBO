package id.ac.telkom.absensicerdas.model;

public abstract class Pengguna {
    private String idPengguna;
    private String nama;
    private String email;
    private String passwordHash;
    private Role role;
    private boolean aktif;

    public Pengguna(String idPengguna, String nama, String email, String passwordHash, Role role, boolean aktif) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.aktif = aktif;
    }

    public abstract String getIdentitasUtama();

    public String getIdPengguna() { return idPengguna; }
    public void setIdPengguna(String idPengguna) { this.idPengguna = idPengguna; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
}
