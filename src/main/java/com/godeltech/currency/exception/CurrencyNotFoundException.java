package com.godeltech.currency.exception;

/**
 * Exception thrown when a requested currency is not found.
 */
public class CurrencyNotFoundException extends RuntimeException {

    public CurrencyNotFoundException(String message) {
        super(message);
    }
}
