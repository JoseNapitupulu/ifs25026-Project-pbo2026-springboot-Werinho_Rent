package org.delcom.werinho_rent.domain.exception;

/**
 * Checked exception dasar untuk seluruh kegagalan domain.
 */
public class DomainException extends Exception {

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
