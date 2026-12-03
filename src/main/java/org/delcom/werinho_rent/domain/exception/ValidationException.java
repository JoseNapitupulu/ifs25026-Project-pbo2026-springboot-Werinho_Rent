package org.delcom.werinho_rent.domain.exception;

/**
 * Validasi input bisnis gagal.
 */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(message);
    }
}
