package id.ac.telkom.absensicerdas.repository;

import id.ac.telkom.absensicerdas.model.Notifikasi;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class NotifikasiRepository implements Repository<Notifikasi, String> {
    private final DataStore store = DataStore.getInstance();

    @Override
    public void save(Notifikasi entity) {
        store.notifikasiMap.put(entity.getIdNotifikasi(), entity);
    }

    @Override
    public Optional<Notifikasi> findById(String id) {
        return Optional.ofNullable(store.notifikasiMap.get(id));
    }

    @Override
    public List<Notifikasi> findAll() {
        return store.notifikasiMap.values().stream()
                .sorted(Comparator.comparing(Notifikasi::getWaktuBuat).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(String id) {
        store.notifikasiMap.remove(id);
    }

    public List<Notifikasi> findByPengguna(String idPengguna) {
        return findAll().stream()
                .filter(n -> n.getIdPengguna().equals(idPengguna))
                .collect(Collectors.toList());
    }
}
