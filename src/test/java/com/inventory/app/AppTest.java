package com.inventory.app;

import com.inventory.app.dao.DatabaseConnection;
import com.inventory.app.model.Customer;
import com.inventory.app.model.InvoiceItem;
import com.inventory.app.model.Item;
import com.inventory.app.model.User;
import com.inventory.app.services.CustomerService;
import com.inventory.app.services.InvoiceService;
import com.inventory.app.services.ItemService;
import com.inventory.app.services.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    @BeforeAll
    public static void setupDatabase() {
        DatabaseConnection.initializeDatabase();
    }

    @Test
    public void testFullInventoryWorkflow() {
        // 1. User Registration & Login
        UserService userService = new UserService();
        String username = "testuser_" + System.currentTimeMillis();
        userService.registerUser("Test Manager", username, "password123", "test@example.com");

        User user = userService.login(username, "password123");
        assertNotNull(user, "User should be logged in successfully");

        // 2. Add Items
        ItemService itemService = new ItemService();
        itemService.addItem("Test Laptop", 10, 999.99, user.getId());
        List<Item> items = itemService.getItemsForUser(user.getId());
        assertFalse(items.isEmpty(), "Item list should not be empty");
        Item item = items.get(0);

        // 3. Add Customer
        CustomerService customerService = new CustomerService();
        customerService.addCustomer("Test Client", "123 Main St", "client@test.com", "555-0100", user.getId());
        List<Customer> customers = customerService.getCustomersForUser(user.getId());
        assertFalse(customers.isEmpty(), "Customer list should not be empty");
        Customer customer = customers.get(0);

        // 4. Create Invoice & Check Stock Deduction
        InvoiceService invoiceService = new InvoiceService();
        InvoiceItem lineItem = new InvoiceItem(item.getId(), 2, item.getPrice());

        assertDoesNotThrow(() -> {
            invoiceService.createInvoice(customer.getId(), user.getId(), List.of(lineItem));
        }, "Invoice creation should execute without throwing exceptions");

        Item updatedItem = itemService.getItem(item.getId());
        assertEquals(8, updatedItem.getStock(), "Stock should decrease from 10 to 8 after selling 2 items");
    }
}