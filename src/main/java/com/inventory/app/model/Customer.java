package com.inventory.app.model;

public class Customer {
    private int id;
    private String name;
    private String address;
    private String email;
    private String phone;
    private int userId;

    // Default constructor
    public Customer() {}

    // Constructor with ID (for database retrieval)
    public Customer(int id, String name, String address, String email, String phone, int userId) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.userId = userId;
    }

    // Constructor without ID (for new entries)
    public Customer(String name, String address, String email, String phone, int userId) {
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.userId = userId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}