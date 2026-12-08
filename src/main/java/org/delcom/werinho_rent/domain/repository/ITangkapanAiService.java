package org.delcom.werinho_rent.domain.repository;

import org.delcom.werinho_rent.domain.entity.AiGeneratedTangkapan;
import org.delcom.werinho_rent.domain.exception.DomainException;

import java.util.List;

/**
 * Port layanan AI untuk mengekstrak daftar tangkapan ikan dari cerita pemancing.
 */
public interface ITangkapanAiService {

    List<AiGeneratedTangkapan> generateTangkapan(String prompt) throws DomainException;
}
