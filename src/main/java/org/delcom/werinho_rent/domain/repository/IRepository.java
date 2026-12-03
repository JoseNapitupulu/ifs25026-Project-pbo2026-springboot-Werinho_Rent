package org.delcom.werinho_rent.domain.repository;

import java.util.List;
import java.util.Optional;

/**
 * Port generik CRUD.
 */
public interface IRepository<T, ID> {

    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);
}
