package id.ac.telkom.absensicerdas.service;

import id.ac.telkom.absensicerdas.exception.LoginException;
import id.ac.telkom.absensicerdas.model.Pengguna;
import id.ac.telkom.absensicerdas.repository.PenggunaRepository;
import id.ac.telkom.absensicerdas.util.AppUtil;

public class AutentikasiService {
    private final PenggunaRepository penggunaRepo = new PenggunaRepository();

    public Pengguna login(String email, String rawPassword) throws LoginException {
        if (email == null || email.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new LoginException("Email dan password wajib diisi.");
        }
        Pengguna pengguna = penggunaRepo.findByEmail(email)
                .orElseThrow(() -> new LoginException("Akun dengan email tersebut tidak ditemukan."));
        if (!pengguna.isAktif()) {
            throw new LoginException("Akun Anda sedang dinonaktifkan. Hubungi admin.");
        }
        if (!AppUtil.verifyPassword(rawPassword, pengguna.getPasswordHash())) {
            throw new LoginException("Password yang Anda masukkan salah.");
        }
        return pengguna;
    }
}
