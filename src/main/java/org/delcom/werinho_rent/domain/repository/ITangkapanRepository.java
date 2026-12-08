package org.delcom.werinho_rent.domain.repository;

import org.delcom.werinho_rent.domain.entity.Tangkapan;

import java.util.List;

/**
 * Port repositori untuk catatan tangkapan ikan.
 */
public interface ITangkapanRepository extends IRepository<Tangkapan, Integer> {

    List<Tangkapan> findByUserId(int userId);
}
