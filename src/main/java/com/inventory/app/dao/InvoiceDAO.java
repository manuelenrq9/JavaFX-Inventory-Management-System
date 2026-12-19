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
     * Updates an invoice's customer and line items inside an atomic transaction.
     * Restores stock for the old items, then deducts stock for the new items.
     * The invoice ID and creation date are preserved.
     */
    public void update(Invoice invoice) {
        String updateInvoiceSql = "UPDATE invoices SET customer_id = ?, total = ? WHERE id = ?";
        String findOldItemsSql = "SELECT item_id, quantity FROM invoice_items WHERE invoice_id = ?";
        String restoreStockSql = "UPDATE items SET stock = stock + ? WHERE id = ?";
        String deleteItemsSql = "DELETE FROM invoice_items WHERE invoice_id = ?";
        String insertItemSql = "INSERT INTO invoice_items (invoice_id, item_id, quantity, unit_price_at_sale) VALUES (?, ?, ?, ?)";
        String deductStockSql = "UPDATE items SET stock = stock - ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement updateInvoiceStmt = conn.prepareStatement(updateInvoiceSql);
                 PreparedStatement findOldStmt = conn.prepareStatement(findOldItemsSql);
                 PreparedStatement restoreStmt = conn.prepareStatement(restoreStockSql);
                 PreparedStatement deleteItemsStmt = conn.prepareStatement(deleteItemsSql);
                 PreparedStatement insertItemStmt = conn.prepareStatement(insertItemSql);
                 PreparedStatement deductStmt = conn.prepareStatement(deductStockSql)) {

                int invoiceId = invoice.getId();

                // 1. Restore stock for the old line items
                findOldStmt.setInt(1, invoiceId);
                List<InvoiceItem> oldItems = new ArrayList<>();
                try (ResultSet rs = findOldStmt.executeQuery()) {
                    while (rs.next()) {
                        oldItems.add(new InvoiceItem(
                                0, invoiceId, rs.getInt("item_id"),
                                rs.getInt("quantity"), 0));
                    }
                }
                for (InvoiceItem oldItem : oldItems) {
                    restoreStmt.setInt(1, oldItem.getQuantity());
                    restoreStmt.setInt(2, oldItem.getItemId());
                    restoreStmt.addBatch();
                }
                restoreStmt.executeBatch();

                // 2. Replace line items
                deleteItemsStmt.setInt(1, invoiceId);
                deleteItemsStmt.executeUpdate();

                for (InvoiceItem item : invoice.getItems()) {
                    insertItemStmt.setInt(1, invoiceId);
                    insertItemStmt.setInt(2, item.getItemId());
                    insertItemStmt.setInt(3, item.getQuantity());
                    insertItemStmt.setDouble(4, item.getUnitPriceAtSale());
                    insertItemStmt.addBatch();

                    deductStmt.setInt(1, item.getQuantity());
                    deductStmt.setInt(2, item.getItemId());
                    deductStmt.addBatch();
                }
                insertItemStmt.executeBatch();
                deductStmt.executeBatch();

                // 3. Update invoice header
                updateInvoiceStmt.setInt(1, invoice.getCustomerId());
                updateInvoiceStmt.setDouble(2, invoice.getTotal());
                updateInvoiceStmt.setInt(3, invoiceId);
                updateInvoiceStmt.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error updating invoice: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Could not update invoice: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes an invoice and its line items inside an atomic transaction,
     * while also restoring the stock levels of each purchased item.
     */
    public void delete(int invoiceId) {
        String findItemsSql = "SELECT item_id, quantity FROM invoice_items WHERE invoice_id = ?";
        String restoreStockSql = "UPDATE items SET stock = stock + ? WHERE id = ?";
        String deleteItemsSql = "DELETE FROM invoice_items WHERE invoice_id = ?";
        String deleteInvoiceSql = "DELETE FROM invoices WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement findStmt = conn.prepareStatement(findItemsSql);
                 PreparedStatement restoreStmt = conn.prepareStatement(restoreStockSql);
                 PreparedStatement deleteItemsStmt = conn.prepareStatement(deleteItemsSql);
                 PreparedStatement deleteInvoiceStmt = conn.prepareStatement(deleteInvoiceSql)) {

                // 1. Read line items so stock can be restored
                findStmt.setInt(1, invoiceId);
                List<InvoiceItem> items = new ArrayList<>();
                try (ResultSet rs = findStmt.executeQuery()) {
                    while (rs.next()) {
                        items.add(new InvoiceItem(
                                0,
                                invoiceId,
                                rs.getInt("item_id"),
                                rs.getInt("quantity"),
                                0
                        ));
                    }
                }

                // 2. Restore stock for each item
                for (InvoiceItem item : items) {
                    restoreStmt.setInt(1, item.getQuantity());
                    restoreStmt.setInt(2, item.getItemId());
                    restoreStmt.addBatch();
                }
                restoreStmt.executeBatch();

                // 3. Delete line items, then the invoice header
                deleteItemsStmt.setInt(1, invoiceId);
                deleteItemsStmt.executeUpdate();

                deleteInvoiceStmt.setInt(1, invoiceId);
                deleteInvoiceStmt.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error deleting invoice: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Could not delete invoice: " + e.getMessage(), e);
        }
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