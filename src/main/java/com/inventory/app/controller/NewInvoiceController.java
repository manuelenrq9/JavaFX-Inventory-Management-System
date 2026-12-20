package com.inventory.app.controller;

import com.inventory.app.model.Customer;
import com.inventory.app.model.Invoice;
import com.inventory.app.model.InvoiceItem;
import com.inventory.app.model.Item;
import com.inventory.app.model.User;
import com.inventory.app.service.CustomerService;
import com.inventory.app.service.InvoiceService;
import com.inventory.app.service.ItemService;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.NewInvoiceView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewInvoiceController {
    private final NewInvoiceView newInvoiceView;
    private final User currentUser;
    private final DashboardController dashboardController;
    private final ItemService itemService = new ItemService();
    private final CustomerService customerService = new CustomerService();
    private final InvoiceService invoiceService = new InvoiceService();
    private final Invoice editingInvoice;

    public NewInvoiceController(NewInvoiceView newInvoiceView, User currentUser,
                                DashboardController dashboardController) {
        this(newInvoiceView, currentUser, dashboardController, null);
    }

    public NewInvoiceController(NewInvoiceView newInvoiceView, User currentUser,
                                DashboardController dashboardController, Invoice editingInvoice) {
        this.newInvoiceView = newInvoiceView;
        this.currentUser = currentUser;
        this.dashboardController = dashboardController;
        this.editingInvoice = editingInvoice;
        initEvents();
    }

    private void initEvents() {
        newInvoiceView.getAddLineBtn().setOnAction(event -> handleAddLine());
        newInvoiceView.getRemoveLineBtn().setOnAction(event -> handleRemoveLine());
        newInvoiceView.getSaveButton().setOnAction(event -> handleSave());
        newInvoiceView.getCancelButton().setOnAction(event -> handleCancel());
        newInvoiceView.getQuantityField().setOnAction(event -> handleAddLine());
    }

    public void showNewInvoice() {
        List<Customer> customers = customerService.getCustomersForUser(currentUser.getId());
        List<Item> items = itemService.getItemsForUser(currentUser.getId());

        newInvoiceView.getCustomerCombo().getItems().setAll(customers);
        newInvoiceView.getItemCombo().getItems().setAll(items);

        Map<Integer, String> itemNames = new HashMap<>();
        for (Item item : items) {
            itemNames.put(item.getId(), item.getName());
        }
        newInvoiceView.setItemNames(itemNames);

        if (editingInvoice != null) {
            newInvoiceView.setTitle("Edit Invoice #" + editingInvoice.getId());
            customers.stream()
                    .filter(c -> c.getId() == editingInvoice.getCustomerId())
                    .findFirst()
                    .ifPresent(newInvoiceView.getCustomerCombo()::setValue);
            newInvoiceView.getLineItems().addAll(editingInvoice.getItems());
            updateTotal();
        }

        ViewNavigator.loadView(newInvoiceView.getView());
    }

    private void handleAddLine() {
        Item selectedItem = newInvoiceView.getItemCombo().getValue();
        String qtyText = newInvoiceView.getQuantityField().getText().trim();

        if (selectedItem == null) {
            newInvoiceView.setErrorMessage("Please select an item.");
            return;
        }
        if (qtyText.isEmpty()) {
            newInvoiceView.setErrorMessage("Please enter a quantity.");
            return;
        }

        try {
            int quantity = Integer.parseInt(qtyText);

            if (quantity <= 0) {
                newInvoiceView.setErrorMessage("Quantity must be greater than zero.");
                return;
            }

            int available = availableStockFor(selectedItem.getId(), selectedItem.getStock());
            if (quantity > available) {
                newInvoiceView.setErrorMessage(
                        "Not enough stock. Available: " + available);
                return;
            }

            InvoiceItem existing = newInvoiceView.getLineItems().stream()
                    .filter(line -> line.getItemId() == selectedItem.getId())
                    .findFirst()
                    .orElse(null);

            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + quantity);
                newInvoiceView.getLineTable().refresh();
            } else {
                InvoiceItem line = new InvoiceItem(selectedItem.getId(), quantity, selectedItem.getPrice());
                newInvoiceView.getLineItems().add(line);
            }

            newInvoiceView.getQuantityField().clear();
            newInvoiceView.setErrorMessage("");
            updateTotal();
        } catch (NumberFormatException ex) {
            newInvoiceView.setErrorMessage("Quantity must be a valid number.");
        }
    }

    /**
     * Stock available for adding more of an item: current stock minus what is
     * already on this invoice's lines. When editing, the old invoice's quantity
     * for that item is added back since it will be restored on save.
     */
    private int availableStockFor(int itemId, int currentStock) {
        int pending = newInvoiceView.getLineItems().stream()
                .filter(line -> line.getItemId() == itemId)
                .mapToInt(InvoiceItem::getQuantity)
                .sum();

        int restored = 0;
        if (editingInvoice != null) {
            restored = editingInvoice.getItems().stream()
                    .filter(line -> line.getItemId() == itemId)
                    .mapToInt(InvoiceItem::getQuantity)
                    .sum();
        }

        return currentStock - pending + restored;
    }

    private void handleRemoveLine() {
        InvoiceItem selected = newInvoiceView.getLineTable().getSelectionModel().getSelectedItem();
        if (selected != null) {
            newInvoiceView.getLineItems().remove(selected);
            updateTotal();
        }
    }

    private void handleSave() {
        Customer selectedCustomer = newInvoiceView.getCustomerCombo().getValue();

        if (selectedCustomer == null) {
            newInvoiceView.setErrorMessage("Please select a customer.");
            return;
        }
        if (newInvoiceView.getLineItems().isEmpty()) {
            newInvoiceView.setErrorMessage("Please add at least one item to the invoice.");
            return;
        }

        try {
            if (editingInvoice != null) {
                invoiceService.updateInvoice(
                        editingInvoice.getId(),
                        selectedCustomer.getId(),
                        currentUser.getId(),
                        List.copyOf(newInvoiceView.getLineItems()));
            } else {
                invoiceService.createInvoice(
                        selectedCustomer.getId(),
                        currentUser.getId(),
                        List.copyOf(newInvoiceView.getLineItems()));
            }

            dashboardController.refreshDashboard();
            dashboardController.showDashboard();
        } catch (IllegalArgumentException ex) {
            newInvoiceView.setErrorMessage(ex.getMessage());
        } catch (RuntimeException ex) {
            newInvoiceView.setErrorMessage("Could not save invoice: " + ex.getMessage());
        }
    }

    private void handleCancel() {
        dashboardController.showDashboard();
    }

    private void updateTotal() {
        double total = newInvoiceView.getLineItems().stream()
                .mapToDouble(InvoiceItem::getSubtotal)
                .sum();
        newInvoiceView.getTotalLabel().setText(String.format("Total: $%.2f", total));
    }
}
