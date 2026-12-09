package id.ac.telkom.absensicerdas.repository;

import id.ac.telkom.absensicerdas.model.Absensi;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AbsensiRepository implements Repository<Absensi, String> {
    private final DataStore store = DataStore.getInstance();

    @Override
    public void save(Absensi entity) {
        store.absensiMap.put(entity.getIdAbsensi(), entity);
    }

    @Override
    public Optional<Absensi> findById(String id) {
        return Optional.ofNullable(store.absensiMap.get(id));
    }

    @Override
    public List<Absensi> findAll() {
        return store.absensiMap.values().stream()
                .sorted(Comparator.comparing(Absensi::getWaktuCatat).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(String id) {
        store.absensiMap.remove(id);
    }

    public boolean existsBySesiAndNim(String idSesi, String nim) {
        return store.absensiMap.values().stream()
                .anyMatch(a -> a.getIdSesi().equals(idSesi) && a.getNim().equalsIgnoreCase(nim));
    }

    public List<Absensi> findBySesi(String idSesi) {
        return findAll().stream()
                .filter(a -> a.getIdSesi().equals(idSesi))
                .collect(Collectors.toList());
    }

    public List<Absensi> findByNim(String nim) {
        return findAll().stream()
                .filter(a -> a.getNim().equalsIgnoreCase(nim))
                .collect(Collectors.toList());
    }
}
