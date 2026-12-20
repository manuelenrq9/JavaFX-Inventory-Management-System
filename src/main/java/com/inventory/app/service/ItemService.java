package com.inventory.app.service;

import com.inventory.app.dao.ItemDAO;
import com.inventory.app.model.Item;

import java.util.List;

public class ItemService {
    public static final int LOW_STOCK_THRESHOLD = 5;

    private final ItemDAO itemDAO;

    public ItemService() {
        this.itemDAO = new ItemDAO();
    }

    /**
     * Creates and saves a new item after validating business rules.
     */
    public void addItem(String name, int stock, double price, int userId) {
        validateItemInput(name, stock, price);

        Item item = new Item(name.trim(), stock, price, userId);
        itemDAO.save(item);
    }

    /**
     * Retrieves a single item by its ID.
     */
    public Item getItem(int id) {
        return itemDAO.findById(id);
    }

    /**
     * Retrieves all items belonging to a specific user.
     */
    public List<Item> getItemsForUser(int userId) {
        return itemDAO.findByUserId(userId);
    }

    /**
     * Retrieves items whose stock is at or below the low-stock threshold.
     */
    public List<Item> getLowStockItemsForUser(int userId) {
        return itemDAO.findByUserId(userId).stream()
                .filter(item -> item.getStock() <= LOW_STOCK_THRESHOLD)
                .toList();
    }

    /**
     * Updates an existing item after validating inputs.
     */
    public void updateItem(int id, String name, int stock, double price, int userId) {
        validateItemInput(name, stock, price);

        Item item = new Item(id, name.trim(), stock, price, userId);
        itemDAO.update(item);
    }

    /**
     * Deletes an item by its ID.
     */
    public void deleteItem(int id) {
        itemDAO.delete(id);
    }

    /**
     * Centralized validation helper enforcing business rules.
     */
    private void validateItemInput(String name, int stock, double price) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be null or empty.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        if (price < 0.0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
    }
}