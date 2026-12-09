package id.ac.telkom.absensicerdas.repository;

import id.ac.telkom.absensicerdas.model.KelasKuliah;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class KelasRepository implements Repository<KelasKuliah, String> {
    private final DataStore store = DataStore.getInstance();

    @Override
    public void save(KelasKuliah entity) {
        store.kelasMap.put(entity.getIdKelas(), entity);
    }

    @Override
    public Optional<KelasKuliah> findById(String id) {
        return Optional.ofNullable(store.kelasMap.get(id));
    }

    @Override
    public List<KelasKuliah> findAll() {
        return store.kelasMap.values().stream()
                .sorted(Comparator.comparing(KelasKuliah::getIdKelas))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(String id) {
        store.kelasMap.remove(id);
    }

    public List<KelasKuliah> findByDosenNip(String nip) {
        return findAll().stream()
                .filter(k -> k.getDosenPengampu().getNip().equals(nip))
                .collect(Collectors.toList());
    }

    public List<KelasKuliah> findByMahasiswaNim(String nim) {
        return findAll().stream()
                .filter(k -> k.isPeserta(nim))
                .collect(Collectors.toList());
    }
}
