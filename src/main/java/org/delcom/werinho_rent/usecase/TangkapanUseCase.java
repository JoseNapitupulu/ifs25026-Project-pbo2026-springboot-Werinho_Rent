package org.delcom.werinho_rent.usecase;

import org.delcom.werinho_rent.domain.entity.MetodeFilter;
import org.delcom.werinho_rent.domain.entity.MetodeTangkap;
import org.delcom.werinho_rent.domain.entity.SortOption;
import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.EntityNotFoundException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.repository.ITangkapanRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Proses bisnis logbook tangkapan ikan Danau Toba (tanpa dependensi Vaadin/Spring UI).
 */
public class TangkapanUseCase {

    public static final long MAX_BERAT_GRAM = 30_000L;

    private final ITangkapanRepository repository;

    public TangkapanUseCase(ITangkapanRepository repository) {
        this.repository = repository;
    }

    public long parseBeratGram(String raw) throws ValidationException {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Berat ikan wajib diisi.");
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Berat ikan harus berupa angka bulat (gram).");
        }
    }

    public void validateInput(String jenisIkan, long beratGram, MetodeTangkap metode, String lokasi)
            throws ValidationException {
        if (jenisIkan == null || jenisIkan.isBlank()) {
            throw new ValidationException("Jenis ikan wajib diisi.");
        }
        if (beratGram <= 0) {
            throw new ValidationException("Berat ikan harus lebih dari 0 gram.");
        }
        if (beratGram > MAX_BERAT_GRAM) {
            throw new ValidationException("Berat ikan tidak masuk akal (maksimal 30.000 gram).");
        }
        if (metode == null) {
            throw new ValidationException("Metode tangkap wajib dipilih.");
        }
        if (lokasi == null || lokasi.isBlank()) {
            throw new ValidationException("Lokasi penangkapan wajib diisi.");
        }
    }

    public Tangkapan add(int userId, String jenisIkan, String beratGramText,
                         MetodeTangkap metode, String lokasi, String photoPath) throws DomainException {
        long beratGram = parseBeratGram(beratGramText);
        return add(userId, jenisIkan, beratGram, metode, lokasi, photoPath);
    }

    public Tangkapan add(int userId, String jenisIkan, long beratGram,
                         MetodeTangkap metode, String lokasi, String photoPath) throws DomainException {
        if (userId <= 0) {
            throw new ValidationException("ID pengguna tidak valid.");
        }
        validateInput(jenisIkan, beratGram, metode, lokasi);
        Tangkapan entity = new Tangkapan(
                0,
                userId,
                jenisIkan.trim(),
                beratGram,
                metode,
                lokasi.trim(),
                normalizeOptional(photoPath),
                LocalDateTime.now());
        return repository.save(entity);
    }

    public Tangkapan update(int userId, int id, String jenisIkan, long beratGram,
                            MetodeTangkap metode, String lokasi, String photoPath) throws DomainException {
        if (id <= 0) {
            throw new ValidationException("ID tangkapan tidak valid.");
        }
        Tangkapan existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Catatan tangkapan tidak ditemukan."));
        if (existing.userId() != userId) {
            throw new ValidationException("Anda hanya dapat mengubah catatan tangkapan milik sendiri.");
        }
        validateInput(jenisIkan, beratGram, metode, lokasi);
        Tangkapan updated = existing.withDetails(
                jenisIkan.trim(),
                beratGram,
                metode,
                lokasi.trim(),
                normalizeOptional(photoPath));
        return repository.save(updated);
    }

    public void delete(int userId, int id) throws DomainException {
        if (id <= 0) {
            throw new ValidationException("ID tangkapan tidak valid.");
        }
        Tangkapan existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Catatan tangkapan tidak ditemukan."));
        if (existing.userId() != userId) {
            throw new ValidationException("Anda hanya dapat menghapus catatan tangkapan milik sendiri.");
        }
        repository.deleteById(id);
    }

    public List<Tangkapan> listForUser(int userId, String query, MetodeFilter filter, SortOption sort) {
        MetodeFilter activeFilter = filter == null ? MetodeFilter.ALL : filter;
        SortOption activeSort = sort == null ? SortOption.NEWEST_FIRST : sort;
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        return repository.findByUserId(userId).stream()
                .filter(activeFilter::matches)
                .filter(item -> needle.isEmpty()
                        || item.jenisIkan().toLowerCase(Locale.ROOT).contains(needle)
                        || item.lokasi().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(activeSort.comparator())
                .toList();
    }

    public TangkapanSummary summarize(List<Tangkapan> items) {
        if (items == null || items.isEmpty()) {
            return new TangkapanSummary(0, 0L, 0.0, null, 0L, 0L, 0L);
        }
        long totalBerat = 0L;
        long pancing = 0L;
        long jaring = 0L;
        long bubu = 0L;
        Tangkapan terberat = null;

        for (Tangkapan item : items) {
            totalBerat += item.beratGram();
            if (terberat == null || Comparator.comparingLong(Tangkapan::beratGram).compare(item, terberat) > 0) {
                terberat = item;
            }
            if (item.metode() == MetodeTangkap.PANCING) {
                pancing++;
            } else if (item.metode() == MetodeTangkap.JARING) {
                jaring++;
            } else {
                bubu++;
            }
        }
        double rataRata = (double) totalBerat / items.size();
        return new TangkapanSummary(items.size(), totalBerat, rataRata, terberat, pancing, jaring, bubu);
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
