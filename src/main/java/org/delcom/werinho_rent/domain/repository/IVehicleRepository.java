package org.delcom.werinho_rent.domain.repository;

import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.entity.VehicleType;

import java.util.List;

/**
 * Port penyimpanan katalog kendaraan (master data).
 */
public interface IVehicleRepository extends IRepository<Vehicle, Integer> {

    List<Vehicle> findByType(VehicleType type);

    List<Vehicle> findByAvailable(boolean available);
}
