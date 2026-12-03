package org.delcom.werinho_rent.domain.repository;

import org.delcom.werinho_rent.domain.entity.AiGeneratedRental;
import org.delcom.werinho_rent.domain.exception.DomainException;

import java.util.List;

/**
 * Port AI: menghasilkan rekomendasi rental dari prompt teks bebas.
 */
public interface IRentalAiService {

    List<AiGeneratedRental> generateRentals(String prompt) throws DomainException;
}
