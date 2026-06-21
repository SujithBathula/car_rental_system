package com.carrental.service;

import com.carrental.dao.BookingDAO;
import com.carrental.dao.CustomerDAO;
import com.carrental.dao.VehicleDAO;
import com.carrental.exception.BookingConflictException;
import com.carrental.exception.ValidationException;
import com.carrental.model.Booking;
import com.carrental.model.BookingStatus;
import com.carrental.model.Customer;
import com.carrental.model.Vehicle;
import com.carrental.model.VehicleStatus;
import com.carrental.util.DateUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Core booking workflow: validates the request, confirms the vehicle's
 * operational status, and prevents overlapping reservations before
 * persisting a new booking.
 */
public class BookingService {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    public Booking bookVehicle(int customerId, int vehicleId, LocalDate startDate, LocalDate endDate)
            throws ValidationException, BookingConflictException, SQLException {

        if (startDate == null || endDate == null) {
            throw new ValidationException("Pickup and return dates are required.");
        }
        if (endDate.isBefore(startDate)) {
            throw new ValidationException("Return date cannot be before the pickup date.");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Pickup date cannot be in the past.");
        }

        Customer customer = customerDAO.getCustomerById(customerId);
        if (customer == null) {
            throw new ValidationException("Customer #" + customerId + " was not found.");
        }

        Vehicle vehicle = vehicleDAO.getVehicleById(vehicleId);
        if (vehicle == null) {
            throw new ValidationException("Vehicle #" + vehicleId + " was not found.");
        }
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new ValidationException(
                    "Vehicle #" + vehicleId + " is currently " + vehicle.getStatus() + " and cannot be booked.");
        }

        // Fast pre-check so an obviously conflicting request fails immediately
        // with a clear message, without needing to open a transaction.
        if (!bookingDAO.isVehicleAvailable(vehicleId, startDate, endDate)) {
            throw new BookingConflictException(
                    "Vehicle #" + vehicleId + " is already reserved for an overlapping date range.");
        }

        double totalAmount = calculateTotalAmount(vehicle.getDailyRate(), startDate, endDate);

        Booking booking = new Booking();
        booking.setCustomerId(customerId);
        booking.setVehicleId(vehicleId);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.CONFIRMED);

        // Authoritative check-and-insert, done atomically inside a transaction
        // so two simultaneous requests can never both succeed for the same dates.
        return bookingDAO.createBooking(booking);
    }

    public void cancelBooking(int bookingId) throws ValidationException, SQLException {
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            throw new ValidationException("Booking #" + bookingId + " was not found.");
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ValidationException("Booking #" + bookingId + " is already " + booking.getStatus() + ".");
        }
        bookingDAO.cancelBooking(bookingId);
    }

    public List<Booking> getBookingsByCustomer(int customerId) throws SQLException {
        return bookingDAO.getBookingsByCustomer(customerId);
    }

    public List<Booking> getAllBookings() throws SQLException {
        return bookingDAO.getAllBookings();
    }

    /** Total rental cost: daily rate x number of rental days (1-day minimum). */
    public static double calculateTotalAmount(double dailyRate, LocalDate startDate, LocalDate endDate) {
        return dailyRate * DateUtil.rentalDays(startDate, endDate);
    }
}
