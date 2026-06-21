package com.carrental.service;

import com.carrental.util.DateUtil;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the pure scheduling/pricing logic. These do not touch the
 * database - run with `mvn test` (Maven will download JUnit automatically).
 */
class BookingServiceTest {

    @Test
    void detectsOverlappingDateRanges() {
        LocalDate existingStart = LocalDate.of(2026, 7, 1);
        LocalDate existingEnd = LocalDate.of(2026, 7, 10);

        // New range starts inside the existing one and extends past it
        assertTrue(DateUtil.isOverlapping(existingStart, existingEnd,
                LocalDate.of(2026, 7, 5), LocalDate.of(2026, 7, 15)));

        // New range ends inside the existing one
        assertTrue(DateUtil.isOverlapping(existingStart, existingEnd,
                LocalDate.of(2026, 6, 25), LocalDate.of(2026, 7, 2)));

        // New range is fully contained within the existing one
        assertTrue(DateUtil.isOverlapping(existingStart, existingEnd,
                LocalDate.of(2026, 7, 3), LocalDate.of(2026, 7, 6)));
    }

    @Test
    void allowsNonOverlappingBackToBackBookings() {
        LocalDate existingStart = LocalDate.of(2026, 7, 1);
        LocalDate existingEnd = LocalDate.of(2026, 7, 10);

        // Starting the day after the previous rental returns is fine
        assertFalse(DateUtil.isOverlapping(existingStart, existingEnd,
                LocalDate.of(2026, 7, 11), LocalDate.of(2026, 7, 15)));

        // Ending the day before the previous rental starts is also fine
        assertFalse(DateUtil.isOverlapping(existingStart, existingEnd,
                LocalDate.of(2026, 6, 20), LocalDate.of(2026, 6, 30)));
    }

    @Test
    void calculatesTotalAmountByNumberOfRentalDays() {
        double dailyRate = 50.0;
        LocalDate start = LocalDate.of(2026, 7, 1);
        LocalDate end = LocalDate.of(2026, 7, 5); // 4 rental days

        assertEquals(200.0, BookingService.calculateTotalAmount(dailyRate, start, end), 0.001);
    }

    @Test
    void sameDayRentalIsBilledAsOneDayMinimum() {
        double dailyRate = 80.0;
        LocalDate sameDay = LocalDate.of(2026, 7, 1);

        assertEquals(80.0, BookingService.calculateTotalAmount(dailyRate, sameDay, sameDay), 0.001);
    }
}
