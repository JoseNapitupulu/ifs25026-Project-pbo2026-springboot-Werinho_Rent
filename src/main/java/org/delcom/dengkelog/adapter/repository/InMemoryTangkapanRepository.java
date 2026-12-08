package org.delcom.dengkelog.adapter.repository;

import java.util.List;

import org.delcom.dengkelog.domain.entity.Tangkapan;
import org.delcom.dengkelog.domain.repository.ITangkapanRepository;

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
