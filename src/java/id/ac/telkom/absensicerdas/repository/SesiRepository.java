package id.ac.telkom.absensicerdas.repository;

import id.ac.telkom.absensicerdas.model.SesiPerkuliahan;
import id.ac.telkom.absensicerdas.model.StatusSesi;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SesiRepository implements Repository<SesiPerkuliahan, String> {
    private final DataStore store = DataStore.getInstance();

    @Override
    public void save(SesiPerkuliahan entity) {
        store.sesiMap.put(entity.getIdSesi(), entity);
    }

    @Override
    public Optional<SesiPerkuliahan> findById(String id) {
        return Optional.ofNullable(store.sesiMap.get(id));
    }

    @Override
    public List<SesiPerkuliahan> findAll() {
        return store.sesiMap.values().stream()
                .sorted(Comparator.comparing(SesiPerkuliahan::getWaktuMulai).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(String id) {
        store.sesiMap.remove(id);
    }

    public List<SesiPerkuliahan> findByKelas(String idKelas) {
        return store.sesiMap.values().stream()
                .filter(s -> s.getIdKelas().equals(idKelas))
                .sorted(Comparator.comparingInt(SesiPerkuliahan::getPertemuanKe))
                .collect(Collectors.toList());
    }

    public List<SesiPerkuliahan> findAktif() {
        return findAll().stream()
                .filter(s -> s.getStatus() == StatusSesi.AKTIF)
                .collect(Collectors.toList());
    }
}
