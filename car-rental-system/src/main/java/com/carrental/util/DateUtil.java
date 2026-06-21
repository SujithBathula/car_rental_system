package com.carrental.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Helper methods for parsing and comparing rental dates.
 */
public final class DateUtil {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtil() {
    }

    /** Parses a yyyy-MM-dd string into a LocalDate. */
    public static LocalDate parse(String text) throws DateTimeParseException {
        return LocalDate.parse(text.trim(), DATE_FORMAT);
    }

    /** Number of rental days between pickup and return, with a 1-day minimum. */
    public static long rentalDays(LocalDate startDate, LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        return Math.max(days, 1);
    }

    /**
     * True if the [newStart, newEnd] range overlaps the [existingStart, existingEnd] range.
     * <p>
     * Both ranges are treated as inclusive on both ends, because the vehicle is
     * considered "in use" for the entirety of the rental period, including the
     * pickup and return days. As a result, a new rental may start the day
     * <em>after</em> a previous one ends, but not on the same day.
     */
    public static boolean isOverlapping(LocalDate existingStart, LocalDate existingEnd,
                                         LocalDate newStart, LocalDate newEnd) {
        return !newStart.isAfter(existingEnd) && !newEnd.isBefore(existingStart);
    }
}
