package org.delcom.dengkelog.domain.exception;

/**
 * Entitas tidak ditemukan berdasarkan ID.
 */
public class EntityNotFoundException extends DomainException {

    public EntityNotFoundException(String message) {
        super(message);
    }
}
