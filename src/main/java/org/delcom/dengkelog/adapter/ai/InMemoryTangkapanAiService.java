package org.delcom.dengkelog.adapter.ai;

import java.util.List;

import org.delcom.dengkelog.domain.entity.AiGeneratedTangkapan;
import org.delcom.dengkelog.domain.entity.MetodeTangkap;
import org.delcom.dengkelog.domain.exception.DomainException;
import org.delcom.dengkelog.domain.exception.ValidationException;
import org.delcom.dengkelog.domain.repository.ITangkapanAiService;

/**
 * Implementasi stub AI deterministik untuk pengujian unit tanpa jaringan.
 */
public class InMemoryTangkapanAiService implements ITangkapanAiService {

    private final List<AiGeneratedTangkapan> cannedResponse;

    public InMemoryTangkapanAiService() {
        this(List.of(
                new AiGeneratedTangkapan("Mujair", 300L, MetodeTangkap.PANCING, "Dermaga Balige"),
                new AiGeneratedTangkapan("Ikan Mas", 950L, MetodeTangkap.PANCING, "Dermaga Balige"),
                new AiGeneratedTangkapan("Pora-pora", 500L, MetodeTangkap.BUBU, "Lumban Silintong")
        ));
    }

    public InMemoryTangkapanAiService(List<AiGeneratedTangkapan> cannedResponse) {
        this.cannedResponse = cannedResponse;
    }

    @Override
    public List<AiGeneratedTangkapan> generateTangkapan(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Cerita memancing wajib diisi.");
        }
        return cannedResponse;
    }
}
