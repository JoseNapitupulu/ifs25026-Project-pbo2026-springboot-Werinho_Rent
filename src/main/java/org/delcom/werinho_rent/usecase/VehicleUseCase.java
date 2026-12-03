package org.delcom.werinho_rent.usecase;

import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.entity.VehicleSortOption;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.entity.VehicleTypeFilter;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.EntityNotFoundException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.repository.IVehicleRepository;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

/**
 * Proses bisnis katalog kendaraan (master data).
 */
public class VehicleUseCase {

    private final IVehicleRepository vehicleRepository;

    public VehicleUseCase(IVehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<Vehicle> list(String keyword, VehicleTypeFilter filter, VehicleSortOption sort) {
        VehicleTypeFilter effectiveFilter = filter == null ? VehicleTypeFilter.ALL : filter;
        VehicleSortOption effectiveSort = sort == null ? VehicleSortOption.NEWEST_FIRST : sort;
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return vehicleRepository.findAll().stream()
                .filter(effectiveFilter::matches)
                .filter(v -> needle.isEmpty() || matchesKeyword(v, needle))
                .sorted(effectiveSort.comparator())
                .toList();
    }

    public List<Vehicle> listAvailable() {
        return vehicleRepository.findByAvailable(true);
    }

    public Vehicle get(int id) throws DomainException {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kendaraan tidak ditemukan."));
    }

    public Vehicle create(String name, VehicleType type, String brand, String plateNumber,
                          long pricePerDay, String photoPath) throws DomainException {
        validate(name, type, pricePerDay);
        Vehicle vehicle = new Vehicle(0, name.trim(), type, trimOrNull(brand),
                trimOrNull(plateNumber), pricePerDay, photoPath, true, Instant.now());
        return vehicleRepository.save(vehicle);
    }

    public Vehicle update(int id, String name, VehicleType type, String brand,
                          String plateNumber, long pricePerDay, boolean available,
                          String photoPath) throws DomainException {
        validate(name, type, pricePerDay);
        Vehicle existing = get(id);
        Vehicle updated = new Vehicle(existing.id(), name.trim(), type, trimOrNull(brand),
                trimOrNull(plateNumber), pricePerDay,
                photoPath != null ? photoPath : existing.photoPath(),
                available, existing.createdAt());
        return vehicleRepository.save(updated);
    }

    public void delete(int id) throws DomainException {
        get(id);
        vehicleRepository.deleteById(id);
    }

    public Vehicle setAvailable(int id, boolean available) throws DomainException {
        Vehicle vehicle = get(id);
        return vehicleRepository.save(vehicle.withAvailable(available));
    }

    private void validate(String name, VehicleType type, long pricePerDay) throws ValidationException {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Nama kendaraan wajib diisi.");
        }
        if (type == null) {
            throw new ValidationException("Tipe kendaraan wajib dipilih.");
        }
        if (pricePerDay <= 0) {
            throw new ValidationException("Harga sewa per hari harus lebih dari 0.");
        }
    }

    private boolean matchesKeyword(Vehicle vehicle, String needle) {
        return contains(vehicle.name(), needle)
                || contains(vehicle.brand(), needle)
                || contains(vehicle.plateNumber(), needle);
    }

    private boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private String trimOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
