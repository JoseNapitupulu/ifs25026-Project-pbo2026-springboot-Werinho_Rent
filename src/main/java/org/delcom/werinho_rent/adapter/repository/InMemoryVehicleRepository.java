package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.repository.IVehicleRepository;

import java.util.List;

/**
 * Implementasi in-memory katalog kendaraan (unit test).
 */
public class InMemoryVehicleRepository extends InMemoryRepository<Vehicle>
        implements IVehicleRepository {

    @Override
    protected int idOf(Vehicle entity) {
        return entity.id();
    }

    @Override
    protected Vehicle withId(Vehicle entity, int id) {
        return entity.withId(id);
    }

    @Override
    public List<Vehicle> findByType(VehicleType type) {
        return findAll().stream().filter(v -> v.type() == type).toList();
    }

    @Override
    public List<Vehicle> findByAvailable(boolean available) {
        return findAll().stream().filter(v -> v.available() == available).toList();
    }
}
