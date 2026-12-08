package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.repository.InMemoryTangkapanRepository;
import org.delcom.werinho_rent.domain.entity.MetodeFilter;
import org.delcom.werinho_rent.domain.entity.MetodeTangkap;
import org.delcom.werinho_rent.domain.entity.SortOption;
import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.domain.exception.EntityNotFoundException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.usecase.TangkapanSummary;
import org.delcom.werinho_rent.usecase.TangkapanUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TangkapanUseCaseTest {

    private InMemoryTangkapanRepository repository;
    private TangkapanUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTangkapanRepository();
        useCase = new TangkapanUseCase(repository);
    }

    @Test
    void addUpdateDeleteOwnCatch() throws Exception {
        Tangkapan saved = useCase.add(1, " Ikan Mas ", "1250", MetodeTangkap.PANCING, " Balige ", " ");
        assertEquals("Ikan Mas", saved.jenisIkan());
        assertEquals(1250L, saved.beratGram());
        assertNull(saved.photoPath());
        assertEquals("foto.jpg", saved.withPhotoPath("foto.jpg").photoPath());

        Tangkapan updated = useCase.update(1, saved.id(), "Mujair", 400L,
                MetodeTangkap.JARING, "Lumban Silintong", "mujair.jpg");
        assertEquals("Mujair", updated.jenisIkan());
        assertEquals("mujair.jpg", updated.photoPath());

        useCase.delete(1, saved.id());
        assertEquals(0, repository.findAll().size());
    }

    @Test
    void validationRulesRejectInvalidInputs() {
        assertThrows(ValidationException.class, () -> useCase.parseBeratGram(null));
        assertThrows(ValidationException.class, () -> useCase.parseBeratGram(" "));
        assertThrows(ValidationException.class, () -> useCase.parseBeratGram("abc"));

        assertThrows(ValidationException.class, () ->
                useCase.add(0, "Mujair", 300L, MetodeTangkap.PANCING, "Balige", null));
        assertThrows(ValidationException.class, () ->
                useCase.add(1, null, 300L, MetodeTangkap.PANCING, "Balige", null));
        assertThrows(ValidationException.class, () ->
                useCase.add(1, " ", 300L, MetodeTangkap.PANCING, "Balige", null));
        assertThrows(ValidationException.class, () ->
                useCase.add(1, "Mujair", 0L, MetodeTangkap.PANCING, "Balige", null));
        assertThrows(ValidationException.class, () ->
                useCase.add(1, "Mujair", -50L, MetodeTangkap.PANCING, "Balige", null));
        assertThrows(ValidationException.class, () ->
                useCase.add(1, "Ikan Raksasa", 30_001L, MetodeTangkap.PANCING, "Balige", null));
        assertThrows(ValidationException.class, () ->
                useCase.add(1, "Mujair", 300L, null, "Balige", null));
        assertThrows(ValidationException.class, () ->
                useCase.add(1, "Mujair", 300L, MetodeTangkap.PANCING, null, null));
        assertThrows(ValidationException.class, () ->
                useCase.add(1, "Mujair", 300L, MetodeTangkap.PANCING, " ", null));
    }

    @Test
    void ownershipAndIdChecksOnUpdateAndDelete() throws Exception {
        Tangkapan saved = useCase.add(1, "Mujair", 300L, MetodeTangkap.PANCING, "Balige", null);

        assertThrows(ValidationException.class, () ->
                useCase.update(1, 0, "Mujair", 300L, MetodeTangkap.PANCING, "Balige", null));
        assertThrows(EntityNotFoundException.class, () ->
                useCase.update(1, 999, "Mujair", 300L, MetodeTangkap.PANCING, "Balige", null));
        assertThrows(ValidationException.class, () ->
                useCase.update(2, saved.id(), "Mujair", 300L, MetodeTangkap.PANCING, "Balige", null));

        assertThrows(ValidationException.class, () -> useCase.delete(1, 0));
        assertThrows(EntityNotFoundException.class, () -> useCase.delete(1, 999));
        assertThrows(ValidationException.class, () -> useCase.delete(2, saved.id()));
    }

    @Test
    void filterSearchSortAndSummaryWork() {
        LocalDateTime t1 = LocalDateTime.of(2026, 5, 1, 7, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 5, 1, 9, 0);
        LocalDateTime t3 = LocalDateTime.of(2026, 5, 1, 16, 0);

        repository.save(new Tangkapan(10, 1, "Mujair", 300L, MetodeTangkap.PANCING, "Dermaga Balige", null, t1));
        repository.save(new Tangkapan(11, 1, "Ikan Mas", 1250L, MetodeTangkap.JARING, "Porsea", null, t2));
        repository.save(new Tangkapan(12, 1, "Pora-pora", 500L, MetodeTangkap.BUBU, "Lumban Silintong", null, t3));
        repository.save(new Tangkapan(13, 2, "Nila", 700L, MetodeTangkap.PANCING, "Samosir", null, t3));

        // Default null filter & sort -> ALL + NEWEST_FIRST
        List<Tangkapan> all = useCase.listForUser(1, null, null, null);
        assertEquals(3, all.size());
        assertEquals("Pora-pora", all.get(0).jenisIkan());

        // Search by jenisIkan & by lokasi
        assertEquals(1, useCase.listForUser(1, "mujair", MetodeFilter.ALL, SortOption.NEWEST_FIRST).size());
        assertEquals(1, useCase.listForUser(1, "porsea", MetodeFilter.ALL, SortOption.NEWEST_FIRST).size());
        assertEquals(0, useCase.listForUser(1, "tidak-ada", MetodeFilter.ALL, SortOption.NEWEST_FIRST).size());

        // MetodeFilter checks & labels
        assertEquals("Semua Metode", MetodeFilter.ALL.label());
        assertEquals(1, useCase.listForUser(1, "", MetodeFilter.PANCING, SortOption.NEWEST_FIRST).size());
        assertEquals(1, useCase.listForUser(1, "", MetodeFilter.JARING, SortOption.NEWEST_FIRST).size());
        assertEquals(1, useCase.listForUser(1, "", MetodeFilter.BUBU, SortOption.NEWEST_FIRST).size());

        // SortOption checks & labels
        assertEquals("Terbaru", SortOption.NEWEST_FIRST.label());
        assertEquals("Mujair", useCase.listForUser(1, "", MetodeFilter.ALL, SortOption.OLDEST_FIRST).get(0).jenisIkan());
        assertEquals("Ikan Mas", useCase.listForUser(1, "", MetodeFilter.ALL, SortOption.HEAVIEST_FIRST).get(0).jenisIkan());
        assertEquals("Mujair", useCase.listForUser(1, "", MetodeFilter.ALL, SortOption.LIGHTEST_FIRST).get(0).jenisIkan());
        assertEquals("Ikan Mas", useCase.listForUser(1, "", MetodeFilter.ALL, SortOption.NAME_ASC).get(0).jenisIkan());
        assertEquals("Pora-pora", useCase.listForUser(1, "", MetodeFilter.ALL, SortOption.NAME_DESC).get(0).jenisIkan());

        // Summary
        TangkapanSummary empty = useCase.summarize(List.of());
        assertEquals(0, empty.totalCount());
        assertNull(empty.terberat());
        assertEquals(0, useCase.summarize(null).totalCount());

        TangkapanSummary summary = useCase.summarize(all);
        assertEquals(3, summary.totalCount());
        assertEquals(2050L, summary.totalBeratGram());
        assertEquals("Ikan Mas", summary.terberat().jenisIkan());
        assertEquals(1L, summary.pancingCount());
        assertEquals(1L, summary.jaringCount());
        assertEquals(1L, summary.bubuCount());
    }
}
