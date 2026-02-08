package com.godeltech.currency.exception;

/**
 * Exception thrown when attempting to add a currency that already exists.
 */
public class CurrencyAlreadyExistsException extends RuntimeException {

    public CurrencyAlreadyExistsException(String message) {
        super(message);
    }
}
