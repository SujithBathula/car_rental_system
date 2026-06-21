package com.carrental.service;

import com.carrental.dao.VehicleDAO;
import com.carrental.exception.ValidationException;
import com.carrental.model.Vehicle;
import com.carrental.model.VehicleStatus;
import com.carrental.model.VehicleType;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for managing the vehicle fleet and searching availability.
 */
public class VehicleService {

    private final VehicleDAO vehicleDAO = new VehicleDAO();

    public Vehicle addVehicle(VehicleType type, String brand, String model,
                               String registrationNumber, double dailyRate)
            throws ValidationException, SQLException {

        if (type == null) {
            throw new ValidationException("Vehicle type is required.");
        }
        if (isBlank(brand) || isBlank(model)) {
            throw new ValidationException("Brand and model are required.");
        }
        if (isBlank(registrationNumber)) {
            throw new ValidationException("Registration number is required.");
        }
        if (dailyRate <= 0) {
            throw new ValidationException("Daily rate must be greater than zero.");
        }
        if (vehicleDAO.registrationExists(registrationNumber.trim())) {
            throw new ValidationException("A vehicle with this registration number already exists.");
        }

        Vehicle vehicle = new Vehicle(type, brand.trim(), model.trim(),
                registrationNumber.trim(), dailyRate, VehicleStatus.AVAILABLE);
        return vehicleDAO.addVehicle(vehicle);
    }

    public Vehicle getVehicleById(int vehicleId) throws SQLException {
        return vehicleDAO.getVehicleById(vehicleId);
    }

    public List<Vehicle> getAllVehicles() throws SQLException {
        return vehicleDAO.getAllVehicles();
    }

    /** Vehicles of the given type that are free for the entire [startDate, endDate] range. */
    public List<Vehicle> findAvailableVehicles(VehicleType type, LocalDate startDate, LocalDate endDate)
            throws ValidationException, SQLException {

        if (type == null) {
            throw new ValidationException("Vehicle type is required.");
        }
        if (startDate == null || endDate == null) {
            throw new ValidationException("Pickup and return dates are required.");
        }
        if (endDate.isBefore(startDate)) {
            throw new ValidationException("Return date cannot be before the pickup date.");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Pickup date cannot be in the past.");
        }

        return vehicleDAO.getAvailableVehiclesByType(type, startDate, endDate);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
