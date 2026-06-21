package com.carrental.dao;

import com.carrental.model.Vehicle;
import com.carrental.model.VehicleStatus;
import com.carrental.model.VehicleType;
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
 * Data access methods for the {@code vehicles} table.
 */
public class VehicleDAO {

    public Vehicle addVehicle(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO vehicles (vehicle_type, brand, model, registration_number, daily_rate, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, vehicle.getVehicleType().name());
            stmt.setString(2, vehicle.getBrand());
            stmt.setString(3, vehicle.getModel());
            stmt.setString(4, vehicle.getRegistrationNumber());
            stmt.setDouble(5, vehicle.getDailyRate());
            stmt.setString(6, vehicle.getStatus().name());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    vehicle.setVehicleId(keys.getInt(1));
                }
            }
        }
        return vehicle;
    }

    public Vehicle getVehicleById(int vehicleId) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vehicleId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean registrationExists(String registrationNumber) throws SQLException {
        String sql = "SELECT 1 FROM vehicles WHERE registration_number = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, registrationNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles ORDER BY vehicle_id";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                vehicles.add(mapRow(rs));
            }
        }
        return vehicles;
    }

    public List<Vehicle> getVehiclesByType(VehicleType type) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE vehicle_type = ? ORDER BY vehicle_id";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, type.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(mapRow(rs));
                }
            }
        }
        return vehicles;
    }

    /**
     * Vehicles of the given type that are operationally AVAILABLE and have no
     * CONFIRMED booking overlapping [startDate, endDate]. This is the query
     * behind "book vehicles by type and duration with conflict-free scheduling".
     */
    public List<Vehicle> getAvailableVehiclesByType(VehicleType type, LocalDate startDate, LocalDate endDate)
            throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles " +
                "WHERE vehicle_type = ? AND status = 'AVAILABLE' " +
                "AND vehicle_id NOT IN ( " +
                "    SELECT vehicle_id FROM bookings " +
                "    WHERE status = 'CONFIRMED' AND start_date <= ? AND end_date >= ? " +
                ") " +
                "ORDER BY daily_rate";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, type.name());
            stmt.setDate(2, Date.valueOf(endDate));
            stmt.setDate(3, Date.valueOf(startDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(mapRow(rs));
                }
            }
        }
        return vehicles;
    }

    public void updateVehicleStatus(int vehicleId, VehicleStatus status) throws SQLException {
        String sql = "UPDATE vehicles SET status = ? WHERE vehicle_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setInt(2, vehicleId);
            stmt.executeUpdate();
        }
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleId(rs.getInt("vehicle_id"));
        vehicle.setVehicleType(VehicleType.valueOf(rs.getString("vehicle_type")));
        vehicle.setBrand(rs.getString("brand"));
        vehicle.setModel(rs.getString("model"));
        vehicle.setRegistrationNumber(rs.getString("registration_number"));
        vehicle.setDailyRate(rs.getDouble("daily_rate"));
        vehicle.setStatus(VehicleStatus.valueOf(rs.getString("status")));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            vehicle.setCreatedAt(createdAt.toLocalDateTime());
        }
        return vehicle;
    }
}
