package com.carrental.service;

import com.carrental.dao.CustomerDAO;
import com.carrental.exception.ValidationException;
import com.carrental.model.Customer;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Business logic for registering and looking up customers.
 */
public class CustomerService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private final CustomerDAO customerDAO = new CustomerDAO();

    public Customer registerCustomer(String fullName, String email, String phone,
                                      String licenseNumber, String address)
            throws ValidationException, SQLException {

        if (isBlank(fullName)) {
            throw new ValidationException("Full name is required.");
        }
        if (isBlank(email) || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("A valid email address is required.");
        }
        if (isBlank(phone)) {
            throw new ValidationException("Phone number is required.");
        }
        if (isBlank(licenseNumber)) {
            throw new ValidationException("Driving license number is required.");
        }
        if (customerDAO.emailExists(email.trim())) {
            throw new ValidationException("A customer with this email already exists.");
        }
        if (customerDAO.licenseExists(licenseNumber.trim())) {
            throw new ValidationException("A customer with this license number already exists.");
        }

        Customer customer = new Customer(
                fullName.trim(),
                email.trim(),
                phone.trim(),
                licenseNumber.trim(),
                address == null ? "" : address.trim());
        return customerDAO.addCustomer(customer);
    }

    public Customer getCustomerById(int customerId) throws SQLException {
        return customerDAO.getCustomerById(customerId);
    }

    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.getAllCustomers();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
