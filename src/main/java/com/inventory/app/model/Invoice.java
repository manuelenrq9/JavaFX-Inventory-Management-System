package com.inventory.app.model;

import java.util.ArrayList;
import java.util.List;

public class Invoice {
    private int id;
    private int customerId;
    private double total;
    private int userId;
    private String createdAt;
    private List<InvoiceItem> items;

    public Invoice() {
        this.items = new ArrayList<>();
    }

    public Invoice(int id, int customerId, double total, int userId, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.total = total;
        this.userId = userId;
        this.createdAt = createdAt;
        this.items = new ArrayList<>();
    }

    public Invoice(int customerId, double total, int userId, List<InvoiceItem> items) {
        this.customerId = customerId;
        this.total = total;
        this.userId = userId;
        this.items = items != null ? items : new ArrayList<>();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public List<InvoiceItem> getItems() { return items; }
    public void setItems(List<InvoiceItem> items) { this.items = items; }
}