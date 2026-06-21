-- =====================================================================
-- Car Rental System - Database Schema
-- Run this script in MySQL (e.g. `mysql -u root -p < database/schema.sql`)
-- before starting the application.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS car_rental_system;
USE car_rental_system;

DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS customers;

-- ---------------------------------------------------------------------
-- Customers
-- ---------------------------------------------------------------------
CREATE TABLE customers (
    customer_id     INT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    license_number  VARCHAR(30)  NOT NULL,
    address         VARCHAR(255),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_customers_email (email),
    UNIQUE KEY uq_customers_license (license_number)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Vehicles
-- ---------------------------------------------------------------------
CREATE TABLE vehicles (
    vehicle_id           INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_type         ENUM('HATCHBACK', 'SEDAN', 'SUV', 'LUXURY', 'VAN', 'TRUCK') NOT NULL,
    brand                VARCHAR(50)   NOT NULL,
    model                VARCHAR(50)   NOT NULL,
    registration_number  VARCHAR(20)   NOT NULL,
    daily_rate           DECIMAL(10,2) NOT NULL,
    status               ENUM('AVAILABLE', 'MAINTENANCE', 'RETIRED') NOT NULL DEFAULT 'AVAILABLE',
    created_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_vehicles_registration (registration_number),
    INDEX idx_vehicles_type (vehicle_type)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Bookings
-- ---------------------------------------------------------------------
CREATE TABLE bookings (
    booking_id     INT AUTO_INCREMENT PRIMARY KEY,
    customer_id    INT NOT NULL,
    vehicle_id     INT NOT NULL,
    start_date     DATE NOT NULL,
    end_date       DATE NOT NULL,
    total_amount   DECIMAL(10,2) NOT NULL,
    status         ENUM('CONFIRMED', 'CANCELLED', 'COMPLETED') NOT NULL DEFAULT 'CONFIRMED',
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bookings_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    CONSTRAINT fk_bookings_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id),
    CONSTRAINT chk_bookings_dates CHECK (end_date >= start_date),
    INDEX idx_bookings_vehicle_dates (vehicle_id, start_date, end_date),
    INDEX idx_bookings_status (status)
) ENGINE=InnoDB;
