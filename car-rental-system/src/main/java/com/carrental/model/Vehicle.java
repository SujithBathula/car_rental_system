package com.carrental.model;

import java.time.LocalDateTime;

/**
 * Represents a single vehicle in the rental fleet.
 */
public class Vehicle {

    private int vehicleId;
    private VehicleType vehicleType;
    private String brand;
    private String model;
    private String registrationNumber;
    private double dailyRate;
    private VehicleStatus status;
    private LocalDateTime createdAt;

    public Vehicle() {
    }

    public Vehicle(VehicleType vehicleType, String brand, String model,
                   String registrationNumber, double dailyRate, VehicleStatus status) {
        this.vehicleType = vehicleType;
        this.brand = brand;
        this.model = model;
        this.registrationNumber = registrationNumber;
        this.dailyRate = dailyRate;
        this.status = status;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Vehicle#%d [%s %s %s, %s, Rs.%.2f/day, %s]",
                vehicleId, brand, model, vehicleType, registrationNumber, dailyRate, status);
    }
}
