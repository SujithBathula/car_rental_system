package com.carrental.exception;

/**
 * Thrown when input data fails a business validation rule
 * (e.g. duplicate email, invalid date range, missing fields, unknown id).
 */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
