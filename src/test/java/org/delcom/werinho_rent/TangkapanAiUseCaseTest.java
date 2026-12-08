package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.ai.InMemoryTangkapanAiService;
import org.delcom.werinho_rent.adapter.repository.InMemoryTangkapanRepository;
import org.delcom.werinho_rent.domain.entity.AiGeneratedTangkapan;
import org.delcom.werinho_rent.domain.entity.MetodeTangkap;
import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.usecase.TangkapanAiUseCase;
import org.delcom.werinho_rent.usecase.TangkapanUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TangkapanAiUseCaseTest {

    private InMemoryTangkapanRepository repository;
    private TangkapanUseCase tangkapanUseCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTangkapanRepository();
        tangkapanUseCase = new TangkapanUseCase(repository);
    }

    @Test
    void generatePreviewAndSaveAll() throws Exception {
        InMemoryTangkapanAiService aiService = new InMemoryTangkapanAiService();
        TangkapanAiUseCase aiUseCase = new TangkapanAiUseCase(aiService, tangkapanUseCase);

        List<AiGeneratedTangkapan> preview = aiUseCase.generatePreview(
                "Pagi mancing di Dermaga Balige dapat mujair dan ikan mas, sore bubu di Lumban Silintong.");
        assertEquals(3, preview.size());

        List<Tangkapan> saved = aiUseCase.saveAll(1, preview);
        assertEquals(3, saved.size());
        assertEquals(3, repository.findByUserId(1).size());
    }

    @Test
    void rejectsBlankPromptAndInvalidAiHallucinations() {
        InMemoryTangkapanAiService defaultAi = new InMemoryTangkapanAiService();
        TangkapanAiUseCase aiUseCase = new TangkapanAiUseCase(defaultAi, tangkapanUseCase);

        assertThrows(ValidationException.class, () -> aiUseCase.generatePreview(null));
        assertThrows(ValidationException.class, () -> aiUseCase.generatePreview("  "));
        assertThrows(ValidationException.class, () -> defaultAi.generateTangkapan(null));
        assertThrows(ValidationException.class, () -> defaultAi.generateTangkapan(" "));

        assertThrows(ValidationException.class, () -> aiUseCase.saveAll(1, null));
        assertThrows(ValidationException.class, () -> aiUseCase.saveAll(1, List.of()));

        TangkapanAiUseCase emptyAi = new TangkapanAiUseCase(
                new InMemoryTangkapanAiService(List.of()), tangkapanUseCase);
        assertThrows(ValidationException.class, () -> emptyAi.generatePreview("cerita"));

        TangkapanAiUseCase nullListAi = new TangkapanAiUseCase(
                new InMemoryTangkapanAiService(null), tangkapanUseCase);
        assertThrows(ValidationException.class, () -> nullListAi.generatePreview("cerita"));

        TangkapanAiUseCase nullItemAi = new TangkapanAiUseCase(
                new InMemoryTangkapanAiService(Collections.singletonList(null)), tangkapanUseCase);
        assertThrows(ValidationException.class, () -> nullItemAi.generatePreview("cerita"));

        TangkapanAiUseCase hallucinatedWeightAi = new TangkapanAiUseCase(
                new InMemoryTangkapanAiService(List.of(
                        new AiGeneratedTangkapan("Ikan Paus Toba", 99_000L, MetodeTangkap.PANCING, "Balige"))),
                tangkapanUseCase);
        assertThrows(ValidationException.class, () -> hallucinatedWeightAi.generatePreview("cerita"));
    }
}
