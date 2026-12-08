package org.delcom.dengkelog.domain.repository;

import java.util.List;

import org.delcom.dengkelog.domain.entity.Tangkapan;

/**
 * Port repositori untuk catatan tangkapan ikan.
 */
public interface ITangkapanRepository extends IRepository<Tangkapan, Integer> {

    List<Tangkapan> findByUserId(int userId);
}
