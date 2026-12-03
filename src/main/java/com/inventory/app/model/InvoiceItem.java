package com.inventory.app.model;

public class InvoiceItem {
    private int id;
    private int invoiceId;
    private int itemId;
    private int quantity;
    private double unitPriceAtSale;

    public InvoiceItem() {}

    public InvoiceItem(int id, int invoiceId, int itemId, int quantity, double unitPriceAtSale) {
        this.id = id;
        this.invoiceId = invoiceId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.unitPriceAtSale = unitPriceAtSale;
    }

    public InvoiceItem(int itemId, int quantity, double unitPriceAtSale) {
        this.itemId = itemId;
        this.quantity = quantity;
        this.unitPriceAtSale = unitPriceAtSale;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPriceAtSale() { return unitPriceAtSale; }
    public void setUnitPriceAtSale(double unitPriceAtSale) { this.unitPriceAtSale = unitPriceAtSale; }

    public double getSubtotal() {
        return this.quantity * this.unitPriceAtSale;
    }
}