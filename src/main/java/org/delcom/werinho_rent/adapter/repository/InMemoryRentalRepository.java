package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.repository.IRentalRepository;

import java.util.List;

/**
 * Implementasi in-memory transaksi rental (unit test).
 */
public class InMemoryRentalRepository extends InMemoryRepository<Rental>
        implements IRentalRepository {

    @Override
    protected int idOf(Rental entity) {
        return entity.id();
    }

    @Override
    protected Rental withId(Rental entity, int id) {
        return entity.withId(id);
    }

    @Override
    public List<Rental> findByUserId(int userId) {
        return findAll().stream().filter(r -> r.userId() == userId).toList();
    }
}
