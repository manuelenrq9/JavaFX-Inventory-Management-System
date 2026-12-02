package com.inventory.app.services;

import com.inventory.app.dao.CustomerDAO;
import com.inventory.app.model.Customer;

import java.util.List;

public class CustomerService {
    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    /**
     * Creates and saves a new customer after validating business rules.
     */
    public void addCustomer(String name, String address, String email, String phone, int userId) {
        validateCustomerInput(name, email);

        Customer customer = new Customer(
                name.trim(),
                address != null ? address.trim() : "",
                email != null ? email.trim() : "",
                phone != null ? phone.trim() : "",
                userId
        );
        customerDAO.save(customer);
    }

    /**
     * Retrieves all customers belonging to a specific user.
     */
    public List<Customer> getCustomersForUser(int userId) {
        return customerDAO.findByUserId(userId);
    }

    /**
     * Updates an existing customer after validating inputs.
     */
    public void updateCustomer(int id, String name, String address, String email, String phone, int userId) {
        validateCustomerInput(name, email);

        Customer customer = new Customer(
                id,
                name.trim(),
                address != null ? address.trim() : "",
                email != null ? email.trim() : "",
                phone != null ? phone.trim() : "",
                userId
        );
        customerDAO.update(customer);
    }

    /**
     * Deletes a customer by their ID.
     */
    public void deleteCustomer(int id) {
        customerDAO.delete(id);
    }

    /**
     * Centralized validation helper enforcing business rules for customers.
     */
    private void validateCustomerInput(String name, String email) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be null or empty.");
        }
        if (email != null && !email.trim().isEmpty() && !email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address containing '@'.");
        }
    }
}