package org.delcom.dengkelog.domain.exception;

/**
 * Validasi input bisnis gagal.
 */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(message);
    }
}
