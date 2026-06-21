package com.carrental.model;

/**
 * Operational status of a vehicle in the fleet, independent of any specific
 * booking dates. A vehicle can only be booked while its status is AVAILABLE.
 */
public enum VehicleStatus {
    AVAILABLE,
    MAINTENANCE,
    RETIRED
}
