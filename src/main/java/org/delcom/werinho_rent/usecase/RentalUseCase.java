package org.delcom.werinho_rent.usecase;

import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.RentalStatus;
import org.delcom.werinho_rent.domain.entity.RentalStatusFilter;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.SortOption;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.EntityNotFoundException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.repository.IRentalRepository;
import org.delcom.werinho_rent.domain.repository.IVehicleRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/**
 * Proses bisnis transaksi penyewaan kendaraan.
 */
public class RentalUseCase {

    private final IRentalRepository rentalRepository;
    private final IVehicleRepository vehicleRepository;

    public RentalUseCase(IRentalRepository rentalRepository, IVehicleRepository vehicleRepository) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<Rental> listForUser(int userId, String keyword,
                                    RentalStatusFilter filter, SortOption sort) {
        return apply(list -> list.stream()
                .filter(r -> r.userId() == userId)
                .toList(), keyword, filter, sort);
    }

    public List<Rental> listAll(String keyword, RentalStatusFilter filter, SortOption sort) {
        return apply(list -> list, keyword, filter, sort);
    }

    private List<Rental> apply(java.util.function.UnaryOperator<List<Rental>> scoper,
                               String keyword, RentalStatusFilter filter, SortOption sort) {
        RentalStatusFilter effectiveFilter = filter == null ? RentalStatusFilter.ALL : filter;
        SortOption effectiveSort = sort == null ? SortOption.NEWEST_FIRST : sort;
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return scoper.apply(rentalRepository.findAll()).stream()
                .filter(effectiveFilter::matches)
                .filter(r -> needle.isEmpty() || matchesKeyword(r, needle))
                .sorted(effectiveSort.comparator())
                .toList();
    }

    public Rental get(int id) throws DomainException {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Transaksi rental tidak ditemukan."));
    }

    public Rental create(User actor, int vehicleId, LocalDate startDate, LocalDate endDate,
                         String proofPath) throws DomainException {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new EntityNotFoundException("Kendaraan tidak ditemukan."));
        if (!vehicle.available()) {
            throw new ValidationException("Kendaraan sedang tidak tersedia untuk disewa.");
        }
        int duration = validateAndDuration(startDate, endDate);
        long totalPrice = vehicle.pricePerDay() * duration;
        Rental rental = new Rental(0, actor.id(), actor.username(), vehicle.id(), vehicle.name(),
                vehicle.type(), startDate, endDate, duration, totalPrice,
                RentalStatus.ACTIVE, proofPath, Instant.now());
        Rental saved = rentalRepository.save(rental);
        vehicleRepository.save(vehicle.withAvailable(false));
        return saved;
    }

    public Rental complete(User actor, int rentalId) throws DomainException {
        Rental rental = get(rentalId);
        requireOwnerOrAdmin(actor, rental);
        Rental updated = rentalRepository.save(rental.withStatus(RentalStatus.COMPLETED));
        vehicleRepository.findById(rental.vehicleId())
                .ifPresent(v -> vehicleRepository.save(v.withAvailable(true)));
        return updated;
    }

    public Rental cancel(User actor, int rentalId) throws DomainException {
        Rental rental = get(rentalId);
        requireOwnerOrAdmin(actor, rental);
        Rental updated = rentalRepository.save(rental.withStatus(RentalStatus.CANCELLED));
        vehicleRepository.findById(rental.vehicleId())
                .ifPresent(v -> vehicleRepository.save(v.withAvailable(true)));
        return updated;
    }

    public Rental updateProof(User actor, int rentalId, String proofPath) throws DomainException {
        Rental rental = get(rentalId);
        requireOwnerOrAdmin(actor, rental);
        return rentalRepository.save(rental.withProofPath(proofPath));
    }

    public RentalSummary summarize(List<Rental> rentals) {
        long active = rentals.stream().filter(r -> r.status() == RentalStatus.ACTIVE).count();
        long completed = rentals.stream().filter(r -> r.status() == RentalStatus.COMPLETED).count();
        long income = rentals.stream()
                .filter(r -> r.status() != RentalStatus.CANCELLED)
                .mapToLong(Rental::totalPrice)
                .sum();
        return new RentalSummary(rentals.size(), active, completed, income);
    }

    private void requireOwnerOrAdmin(User actor, Rental rental) throws ValidationException {
        if (actor.role() != Role.ADMIN && rental.userId() != actor.id()) {
            throw new ValidationException("Anda tidak berhak mengubah transaksi ini.");
        }
    }

    private int validateAndDuration(LocalDate startDate, LocalDate endDate) throws ValidationException {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Tanggal mulai dan selesai wajib diisi.");
        }
        if (endDate.isBefore(startDate)) {
            throw new ValidationException("Tanggal selesai tidak boleh sebelum tanggal mulai.");
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (days > 365) {
            throw new ValidationException("Durasi sewa maksimal 365 hari.");
        }
        return (int) days;
    }

    private boolean matchesKeyword(Rental rental, String needle) {
        return contains(rental.vehicleName(), needle)
                || contains(rental.username(), needle)
                || contains(rental.status().label(), needle);
    }

    private boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}
