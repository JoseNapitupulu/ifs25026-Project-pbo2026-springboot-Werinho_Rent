package org.delcom.werinho_rent.domain.repository;

import org.delcom.werinho_rent.domain.entity.Rental;

import java.util.List;

/**
 * Port penyimpanan transaksi rental.
 */
public interface IRentalRepository extends IRepository<Rental, Integer> {

    List<Rental> findByUserId(int userId);
}
