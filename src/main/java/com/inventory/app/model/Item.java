package com.inventory.app.model;

public class Item {
    private int id;
    private String name;
    private int stock;
    private double price;
    private int userId;

    // Default constructor
    public Item() {}

    // Constructor for fetching from database (includes ID)
    public Item(int id, String name, int stock, double price, int userId) {
        this.id = id;
        this.name = name;
        this.stock = stock;
        this.price = price;
        this.userId = userId;
    }

    // Constructor for creating a new item before it has a database ID
    public Item(String name, int stock, double price, int userId) {
        this.name = name;
        this.stock = stock;
        this.price = price;
        this.userId = userId;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    // --- Domain Logic Methods ---

    /**
     * Adds quantity to the current stock.
     */
    public void addStock(int quantity) {
        if (quantity > 0) {
            this.stock += quantity;
        }
    }

    /**
     * Subtracts quantity from stock, preventing negative inventory.
     */
    public void subtractStock(int quantity) {
        if (quantity > 0 && this.stock >= quantity) {
            this.stock -= quantity;
        } else if (quantity > 0) {
            throw new IllegalArgumentException("Insufficient stock for item: " + name);
        }
    }

    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", stock=" + stock +
                ", price=" + price +
                '}';
    }
}