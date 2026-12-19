package com.inventory.app.service;

import com.inventory.app.dao.InvoiceDAO;
import com.inventory.app.model.Invoice;
import com.inventory.app.model.InvoiceItem;

import java.util.List;

public class InvoiceService {
    private final InvoiceDAO invoiceDAO;

    public InvoiceService() {
        this.invoiceDAO = new InvoiceDAO();
    }

    /**
     * Creates and processes a new invoice checkout after validating business logic.
     */
    public void createInvoice(int customerId, int userId, List<InvoiceItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Cannot create an invoice with no items.");
        }
        if (customerId <= 0) {
            throw new IllegalArgumentException("A valid customer must be selected for the invoice.");
        }

        double calculatedTotal = 0.0;
        for (InvoiceItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Item quantity must be greater than zero.");
            }
            if (item.getUnitPriceAtSale() < 0) {
                throw new IllegalArgumentException("Item unit price cannot be negative.");
            }
            calculatedTotal += item.getSubtotal();
        }

        Invoice invoice = new Invoice(customerId, calculatedTotal, userId, items);
        invoiceDAO.save(invoice);
    }

    /**
     * Retrieves all invoices belonging to a specific user.
     */
    public List<Invoice> getInvoicesForUser(int userId) {
        return invoiceDAO.findByUserId(userId);
    }

    /**
     * Deletes an invoice and restores the stock of its items.
     */
    public void deleteInvoice(int invoiceId) {
        if (invoiceId <= 0) {
            throw new IllegalArgumentException("Invalid invoice ID.");
        }
        invoiceDAO.delete(invoiceId);
    }
}