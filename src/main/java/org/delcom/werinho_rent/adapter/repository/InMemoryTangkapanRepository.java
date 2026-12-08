package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.domain.repository.ITangkapanRepository;

import java.util.List;

/**
 * Implementasi in-memory repositori tangkapan untuk unit test.
 */
public class InMemoryTangkapanRepository extends InMemoryRepository<Tangkapan>
        implements ITangkapanRepository {

    @Override
    protected int idOf(Tangkapan entity) {
        return entity.id();
    }

    @Override
    protected Tangkapan withId(Tangkapan entity, int id) {
        return entity.withId(id);
    }

    @Override
    public synchronized List<Tangkapan> findByUserId(int userId) {
        return store.values().stream()
                .filter(item -> item.userId() == userId)
                .toList();
    }
}
