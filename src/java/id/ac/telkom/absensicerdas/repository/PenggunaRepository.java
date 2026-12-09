package id.ac.telkom.absensicerdas.repository;

import id.ac.telkom.absensicerdas.model.Mahasiswa;
import id.ac.telkom.absensicerdas.model.Pengguna;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PenggunaRepository implements Repository<Pengguna, String> {
    private final DataStore store = DataStore.getInstance();

    @Override
    public void save(Pengguna entity) {
        store.penggunaMap.put(entity.getIdPengguna(), entity);
    }

    @Override
    public Optional<Pengguna> findById(String id) {
        return Optional.ofNullable(store.penggunaMap.get(id));
    }

    @Override
    public List<Pengguna> findAll() {
        return new ArrayList<>(store.penggunaMap.values());
    }

    @Override
    public void deleteById(String id) {
        store.penggunaMap.remove(id);
    }

    public Optional<Pengguna> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return store.penggunaMap.values().stream()
                .filter(p -> p.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    public Optional<Mahasiswa> findMahasiswaByNim(String nim) {
        return store.penggunaMap.values().stream()
                .filter(p -> p instanceof Mahasiswa)
                .map(p -> (Mahasiswa) p)
                .filter(m -> m.getNim().equalsIgnoreCase(nim))
                .findFirst();
    }

    public List<Mahasiswa> findAllMahasiswa() {
        return store.penggunaMap.values().stream()
                .filter(p -> p instanceof Mahasiswa)
                .map(p -> (Mahasiswa) p)
                .sorted((a, b) -> a.getNim().compareTo(b.getNim()))
                .collect(Collectors.toList());
    }
}
