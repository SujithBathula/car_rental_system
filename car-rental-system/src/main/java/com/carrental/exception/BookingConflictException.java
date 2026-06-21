package com.carrental.exception;

/**
 * Thrown when a requested booking date range overlaps with an existing
 * CONFIRMED booking for the same vehicle.
 */
public class BookingConflictException extends Exception {

    public BookingConflictException(String message) {
        super(message);
    }
}
