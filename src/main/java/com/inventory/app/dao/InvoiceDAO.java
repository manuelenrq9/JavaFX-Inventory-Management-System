package com.inventory.app.dao;

import com.inventory.app.model.Invoice;
import com.inventory.app.model.InvoiceItem;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    /**
     * Saves an invoice and its line items inside an atomic transaction,
     * while also automatically reducing stock levels for each purchased item.
     */
    public void save(Invoice invoice) {
        String insertInvoiceSql = "INSERT INTO invoices (customer_id, total, user_id, created_at) VALUES (?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO invoice_items (invoice_id, item_id, quantity, unit_price_at_sale) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE items SET stock = stock - ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start Transaction

            try (PreparedStatement invoiceStmt = conn.prepareStatement(insertInvoiceSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement itemStmt = conn.prepareStatement(insertItemSql);
                 PreparedStatement stockStmt = conn.prepareStatement(updateStockSql)) {

                // 1. Insert Invoice Header
                invoiceStmt.setInt(1, invoice.getCustomerId());
                invoiceStmt.setDouble(2, invoice.getTotal());
                invoiceStmt.setInt(3, invoice.getUserId());
                invoiceStmt.setString(4, LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                invoiceStmt.executeUpdate();

                int invoiceId;
                try (ResultSet keys = invoiceStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        invoiceId = keys.getInt(1);
                        invoice.setId(invoiceId);
                    } else {
                        throw new SQLException("Failed to retrieve generated invoice ID.");
                    }
                }

                // 2. Insert Line Items and Deduct Stock
                for (InvoiceItem item : invoice.getItems()) {
                    itemStmt.setInt(1, invoiceId);
                    itemStmt.setInt(2, item.getItemId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setDouble(4, item.getUnitPriceAtSale());
                    itemStmt.addBatch();

                    stockStmt.setInt(1, item.getQuantity());
                    stockStmt.setInt(2, item.getItemId());
                    stockStmt.addBatch();
                }

                itemStmt.executeBatch();
                stockStmt.executeBatch();

                conn.commit(); // Commit transaction if all steps succeed
            } catch (SQLException e) {
                conn.rollback(); // Rollback changes if any error occurs
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error saving invoice transaction: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Retrieves all invoices for a specific user, including their line items.
     */
    public List<Invoice> findByUserId(int userId) {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT id, customer_id, total, user_id, created_at FROM invoices WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Invoice inv = new Invoice(
                            rs.getInt("id"),
                            rs.getInt("customer_id"),
                            rs.getDouble("total"),
                            rs.getInt("user_id"),
                            rs.getString("created_at")
                    );
                    inv.setItems(findItemsForInvoice(inv.getId(), conn));
                    invoices.add(inv);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching invoices: " + e.getMessage());
            e.printStackTrace();
        }
        return invoices;
    }

    /**
     * Helper method to fetch line items for a specific invoice ID.
     */
    private List<InvoiceItem> findItemsForInvoice(int invoiceId, Connection conn) throws SQLException {
        List<InvoiceItem> items = new ArrayList<>();
        String sql = "SELECT id, invoice_id, item_id, quantity, unit_price_at_sale FROM invoice_items WHERE invoice_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, invoiceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new InvoiceItem(
                            rs.getInt("id"),
                            rs.getInt("invoice_id"),
                            rs.getInt("item_id"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price_at_sale")
                    ));
                }
            }
        }
        return items;
    }
}