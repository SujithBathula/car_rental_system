package com.carrental.dao;

import com.carrental.exception.BookingConflictException;
import com.carrental.model.Booking;
import com.carrental.model.BookingStatus;
import com.carrental.util.DBConnectionUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access methods for the {@code bookings} table.
 * <p>
 * {@link #createBooking(Booking)} contains the conflict-free scheduling logic:
 * it locks the target vehicle row, re-checks for any overlapping CONFIRMED
 * booking, and only then inserts the new row - all inside a single
 * transaction. This guarantees that two requests racing to book the same
 * vehicle for overlapping dates can never both succeed, which a simple
 * "check then insert" without locking would not guarantee.
 */
public class BookingDAO {

    /**
     * Fast, non-locking availability check. Useful for showing the user an
     * immediate answer before attempting the authoritative transactional
     * insert in {@link #createBooking(Booking)}.
     */
    public boolean isVehicleAvailable(int vehicleId, LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT 1 FROM bookings " +
                "WHERE vehicle_id = ? AND status = 'CONFIRMED' AND start_date <= ? AND end_date >= ? LIMIT 1";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vehicleId);
            stmt.setDate(2, Date.valueOf(endDate));
            stmt.setDate(3, Date.valueOf(startDate));
            try (ResultSet rs = stmt.executeQuery()) {
                return !rs.next();
            }
        }
    }

    /**
     * Authoritative, concurrency-safe booking creation.
     *
     * @throws BookingConflictException if the vehicle is already CONFIRMED
     *                                   for an overlapping date range
     */
    public Booking createBooking(Booking booking) throws SQLException, BookingConflictException {
        Connection conn = null;
        try {
            conn = DBConnectionUtil.getConnection();
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            // 1. Lock the vehicle row so concurrent booking attempts for the
            //    same vehicle are serialized rather than racing each other.
            try (PreparedStatement lockStmt =
                         conn.prepareStatement("SELECT vehicle_id FROM vehicles WHERE vehicle_id = ? FOR UPDATE")) {
                lockStmt.setInt(1, booking.getVehicleId());
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        throw new SQLException("Vehicle #" + booking.getVehicleId() + " does not exist.");
                    }
                }
            }

            // 2. Re-check for an overlapping CONFIRMED booking, now that the
            //    vehicle row is locked for the duration of this transaction.
            String checkSql = "SELECT start_date, end_date FROM bookings " +
                    "WHERE vehicle_id = ? AND status = 'CONFIRMED' AND start_date <= ? AND end_date >= ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, booking.getVehicleId());
                checkStmt.setDate(2, Date.valueOf(booking.getEndDate()));
                checkStmt.setDate(3, Date.valueOf(booking.getStartDate()));
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        throw new BookingConflictException(
                                "Vehicle #" + booking.getVehicleId() + " is already booked from " +
                                        rs.getDate("start_date") + " to " + rs.getDate("end_date") + ".");
                    }
                }
            }

            // 3. No conflict found - safe to insert.
            String insertSql = "INSERT INTO bookings (customer_id, vehicle_id, start_date, end_date, total_amount, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setInt(1, booking.getCustomerId());
                insertStmt.setInt(2, booking.getVehicleId());
                insertStmt.setDate(3, Date.valueOf(booking.getStartDate()));
                insertStmt.setDate(4, Date.valueOf(booking.getEndDate()));
                insertStmt.setDouble(5, booking.getTotalAmount());
                insertStmt.setString(6, booking.getStatus().name());
                insertStmt.executeUpdate();

                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        booking.setBookingId(keys.getInt(1));
                    }
                }
            }

            conn.commit();
            return booking;

        } catch (BookingConflictException e) {
            throw e;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public Booking getBookingById(int bookingId) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Booking> getBookingsByCustomer(int customerId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE customer_id = ? ORDER BY start_date DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapRow(rs));
                }
            }
        }
        return bookings;
    }

    public List<Booking> getBookingsByVehicle(int vehicleId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE vehicle_id = ? ORDER BY start_date DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vehicleId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapRow(rs));
                }
            }
        }
        return bookings;
    }

    public List<Booking> getAllBookings() throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                bookings.add(mapRow(rs));
            }
        }
        return bookings;
    }

    public void cancelBooking(int bookingId) throws SQLException {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookingId);
            stmt.executeUpdate();
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setCustomerId(rs.getInt("customer_id"));
        booking.setVehicleId(rs.getInt("vehicle_id"));
        booking.setStartDate(rs.getDate("start_date").toLocalDate());
        booking.setEndDate(rs.getDate("end_date").toLocalDate());
        booking.setTotalAmount(rs.getDouble("total_amount"));
        booking.setStatus(BookingStatus.valueOf(rs.getString("status")));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            booking.setCreatedAt(createdAt.toLocalDateTime());
        }
        return booking;
    }
}
