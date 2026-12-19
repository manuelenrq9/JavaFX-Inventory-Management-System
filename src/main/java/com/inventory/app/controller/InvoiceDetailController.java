package com.inventory.app.controller;

import com.inventory.app.model.Invoice;
import com.inventory.app.model.Item;
import com.inventory.app.service.CustomerService;
import com.inventory.app.service.ItemService;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.InvoiceDetailView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InvoiceDetailController {
    private final InvoiceDetailView invoiceDetailView;
    private final Invoice invoice;
    private final int userId;
    private final DashboardController dashboardController;
    private final ItemService itemService = new ItemService();
    private final CustomerService customerService = new CustomerService();

    public InvoiceDetailController(InvoiceDetailView invoiceDetailView, Invoice invoice,
                                   int userId, DashboardController dashboardController) {
        this.invoiceDetailView = invoiceDetailView;
        this.invoice = invoice;
        this.userId = userId;
        this.dashboardController = dashboardController;
        initEvents();
    }

    private void initEvents() {
        invoiceDetailView.getBackButton().setOnAction(event -> handleBack());
    }

    public void showInvoiceDetail() {
        invoiceDetailView.getInvoiceIdLabel().setText("Invoice #" + invoice.getId());

        String customerName = customerService.getCustomersForUser(userId).stream()
                .filter(c -> c.getId() == invoice.getCustomerId())
                .map(c -> c.getName())
                .findFirst()
                .orElse("Customer #" + invoice.getCustomerId());
        invoiceDetailView.getCustomerLabel().setText("Customer: " + customerName);
        invoiceDetailView.getDateLabel().setText("Date: " + invoice.getCreatedAt());
        invoiceDetailView.getTotalLabel().setText(String.format("Total: $%.2f", invoice.getTotal()));

        List<Item> items = itemService.getItemsForUser(userId);
        Map<Integer, String> itemNames = new HashMap<>();
        for (Item item : items) {
            itemNames.put(item.getId(), item.getName());
        }
        invoiceDetailView.setItemNames(itemNames);

        invoiceDetailView.getItems().setAll(invoice.getItems());

        ViewNavigator.loadView(invoiceDetailView.getView());
    }

    private void handleBack() {
        dashboardController.showDashboard();
    }
}
