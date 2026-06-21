package com.carrental.model;

import java.time.LocalDateTime;

/**
 * Represents a registered customer who can make vehicle bookings.
 */
public class Customer {

    private int customerId;
    private String fullName;
    private String email;
    private String phone;
    private String licenseNumber;
    private String address;
    private LocalDateTime createdAt;

    public Customer() {
    }

    public Customer(String fullName, String email, String phone, String licenseNumber, String address) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
        this.address = address;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Customer#%d [%s, %s, %s]", customerId, fullName, email, phone);
    }
}
