package org.delcom.werinho_rent.usecase;

import org.delcom.werinho_rent.domain.entity.AiGeneratedTangkapan;
import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.repository.ITangkapanAiService;

import java.util.ArrayList;
import java.util.List;

/**
 * Proses bisnis ekstraksi catatan tangkapan ikan dari cerita pemancing berbasis AI.
 * Seluruh hasil AI melewati validasi domain yang sama sebelum ditampilkan/disimpan.
 */
public class TangkapanAiUseCase {

    private final ITangkapanAiService aiService;
    private final TangkapanUseCase tangkapanUseCase;

    public TangkapanAiUseCase(ITangkapanAiService aiService, TangkapanUseCase tangkapanUseCase) {
        this.aiService = aiService;
        this.tangkapanUseCase = tangkapanUseCase;
    }

    public List<AiGeneratedTangkapan> generatePreview(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Cerita memancing wajib diisi.");
        }
        List<AiGeneratedTangkapan> generated = aiService.generateTangkapan(prompt.trim());
        if (generated == null || generated.isEmpty()) {
            throw new ValidationException("AI tidak menemukan catatan tangkapan ikan dari cerita tersebut.");
        }
        validateAll(generated);
        return generated;
    }

    public List<Tangkapan> saveAll(int userId, List<AiGeneratedTangkapan> items) throws DomainException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Tidak ada hasil AI untuk disimpan.");
        }
        validateAll(items);
        List<Tangkapan> saved = new ArrayList<>();
        for (AiGeneratedTangkapan item : items) {
            saved.add(tangkapanUseCase.add(
                    userId,
                    item.jenisIkan(),
                    item.beratGram(),
                    item.metode(),
                    item.lokasi(),
                    null));
        }
        return saved;
    }

    private void validateAll(List<AiGeneratedTangkapan> items) throws ValidationException {
        for (AiGeneratedTangkapan item : items) {
            if (item == null) {
                throw new ValidationException("Item hasil AI tidak valid.");
            }
            tangkapanUseCase.validateInput(
                    item.jenisIkan(),
                    item.beratGram(),
                    item.metode(),
                    item.lokasi());
        }
    }
}
