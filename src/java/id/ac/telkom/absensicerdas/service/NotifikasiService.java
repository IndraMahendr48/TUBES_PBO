package id.ac.telkom.absensicerdas.service;

import id.ac.telkom.absensicerdas.analytics.AnalisisRisikoKehadiran;
import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.repository.NotifikasiRepository;
import id.ac.telkom.absensicerdas.repository.PenggunaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class NotifikasiService {
    private final NotifikasiRepository notifikasiRepo = new NotifikasiRepository();
    private final PenggunaRepository penggunaRepo = new PenggunaRepository();

    public List<Notifikasi> getNotifikasiPengguna(String idPengguna) {
        return notifikasiRepo.findByPengguna(idPengguna);
    }

    public List<Notifikasi> getSemuaNotifikasi() {
        return notifikasiRepo.findAll();
    }

    public void kirimPeringatanJikaBerisiko(String nim, KelasKuliah kelas, double persentase) {
        if (persentase < AnalisisRisikoKehadiran.AMBANG_MINIMAL) {
            penggunaRepo.findMahasiswaByNim(nim).ifPresent(m -> {
                String id = "NTF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                String pesan = String.format(
                        "Peringatan: Persentase kehadiran Anda di %s (%s) saat ini %.1f%% (< 75%%).",
                        kelas.getMataKuliah().getNamaMk(), kelas.getNamaKelas(), persentase
                );
                notifikasiRepo.save(new Notifikasi(id, m.getIdPengguna(), "PERINGATAN_KEHADIRAN", pesan, LocalDateTime.now()));
            });
        }
    }
}
