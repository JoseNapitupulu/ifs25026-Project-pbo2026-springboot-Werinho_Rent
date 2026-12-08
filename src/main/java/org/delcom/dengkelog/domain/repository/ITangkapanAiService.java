package org.delcom.dengkelog.domain.repository;

import java.util.List;

import org.delcom.dengkelog.domain.entity.AiGeneratedTangkapan;
import org.delcom.dengkelog.domain.exception.DomainException;

/**
 * Port layanan AI untuk mengekstrak daftar tangkapan ikan dari cerita pemancing.
 */
public interface ITangkapanAiService {

    List<AiGeneratedTangkapan> generateTangkapan(String prompt) throws DomainException;
}
