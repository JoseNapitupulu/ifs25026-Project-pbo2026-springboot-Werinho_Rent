package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.repository.IRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi in-memory generik untuk unit test.
 */
public abstract class InMemoryRepository<T> implements IRepository<T, Integer> {

    protected final Map<Integer, T> store = new LinkedHashMap<>();
    private int sequence = 0;

    protected abstract int idOf(T entity);

    protected abstract T withId(T entity, int id);

    @Override
    public synchronized T save(T entity) {
        int id = idOf(entity);
        if (id <= 0) {
            id = ++sequence;
            entity = withId(entity, id);
        } else {
            sequence = Math.max(sequence, id);
        }
        store.put(id, entity);
        return entity;
    }

    @Override
    public synchronized Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized void deleteById(Integer id) {
        store.remove(id);
    }
}
