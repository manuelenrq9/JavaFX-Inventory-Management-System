package com.inventory.app.controller;

import com.inventory.app.model.Customer;
import com.inventory.app.model.Invoice;
import com.inventory.app.model.Item;
import com.inventory.app.model.User;
import com.inventory.app.service.CustomerService;
import com.inventory.app.service.InvoiceService;
import com.inventory.app.service.ItemService;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.AddCustomerView;
import com.inventory.app.view.screens.AddItemView;
import com.inventory.app.view.screens.DashboardView;
import com.inventory.app.view.screens.InvoiceDetailView;
import com.inventory.app.view.screens.LoginView;
import com.inventory.app.view.screens.NewInvoiceView;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class DashboardController {
    private final DashboardView dashboardView;
    private final User currentUser;
    private final ItemService itemService = new ItemService();
    private final CustomerService customerService = new CustomerService();
    private final InvoiceService invoiceService = new InvoiceService();

    public DashboardController(DashboardView dashboardView, User currentUser) {
        this.dashboardView = dashboardView;
        this.currentUser = currentUser;
        initEvents();
    }

    private void initEvents() {
        dashboardView.getAddItemBtn().setOnAction(event -> showAddItem());
        dashboardView.getEditItemBtn().setOnAction(event -> showEditItem());
        dashboardView.getDeleteItemBtn().setOnAction(event -> handleDeleteItem());
        dashboardView.getLogoutBtn().setOnAction(event -> handleLogout());
        dashboardView.getAddCustomerBtn().setOnAction(event -> showAddCustomer());
        dashboardView.getEditCustomerBtn().setOnAction(event -> showEditCustomer());
        dashboardView.getDeleteCustomerBtn().setOnAction(event -> handleDeleteCustomer());
        dashboardView.getNewInvoiceBtn().setOnAction(event -> showNewInvoice());
        dashboardView.getInvoiceDetailsBtn().setOnAction(event -> showInvoiceDetail());
        dashboardView.getDeleteInvoiceBtn().setOnAction(event -> handleDeleteInvoice());
        dashboardView.getEditInvoiceBtn().setOnAction(event -> showEditInvoice());
    }

    public void showDashboard() {
        ViewNavigator.loadView(dashboardView.getRoot());
    }

    public void refreshDashboard() {
        dashboardView.getItemTable().getItems()
                .setAll(itemService.getItemsForUser(currentUser.getId()));

        var customers = customerService.getCustomersForUser(currentUser.getId());
        dashboardView.getCustomerTable().getItems().setAll(customers);

        Map<Integer, String> customerNames = new HashMap<>();
        for (Customer customer : customers) {
            customerNames.put(customer.getId(), customer.getName());
        }
        dashboardView.setCustomerNames(customerNames);

        dashboardView.getInvoiceTable().getItems()
                .setAll(invoiceService.getInvoicesForUser(currentUser.getId()));

        var lowStockItems = itemService.getLowStockItemsForUser(currentUser.getId());
        if (lowStockItems.isEmpty()) {
            dashboardView.setLowStockAlert(null);
        } else {
            String details = lowStockItems.stream()
                    .map(item -> item.getName() + " (" + item.getStock() + ")")
                    .collect(java.util.stream.Collectors.joining(", "));
            dashboardView.setLowStockAlert(
                    "Low stock alert (threshold: " + ItemService.LOW_STOCK_THRESHOLD + "): " + details);
        }
    }

    private void showAddItem() {
        AddItemView addItemView = new AddItemView();
        new AddItemController(addItemView, currentUser, this).showAddItem();
    }

    private void showAddCustomer() {
        AddCustomerView addCustomerView = new AddCustomerView();
        new AddCustomerController(addCustomerView, currentUser, this).showAddCustomer();
    }

    private void showNewInvoice() {
        NewInvoiceView newInvoiceView = new NewInvoiceView();
        new NewInvoiceController(newInvoiceView, currentUser, this).showNewInvoice();
    }

    private void showInvoiceDetail() {
        Invoice selected = dashboardView.getInvoiceTable().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No invoice selected",
                    "Please select an invoice from the table first.");
            return;
        }

        InvoiceDetailView invoiceDetailView = new InvoiceDetailView();
        new InvoiceDetailController(invoiceDetailView, selected, currentUser.getId(), this)
                .showInvoiceDetail();
    }

    private void showEditItem() {
        Item selected = dashboardView.getItemTable().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No item selected",
                    "Please select an item from the table first.");
            return;
        }

        AddItemView addItemView = new AddItemView();
        new AddItemController(addItemView, currentUser, this, selected).showAddItem();
    }

    private void showEditCustomer() {
        Customer selected = dashboardView.getCustomerTable().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No customer selected",
                    "Please select a customer from the table first.");
            return;
        }

        AddCustomerView addCustomerView = new AddCustomerView();
        new AddCustomerController(addCustomerView, currentUser, this, selected).showAddCustomer();
    }

    private void handleDeleteItem() {
        Item selected = dashboardView.getItemTable().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No item selected",
                    "Please select an item from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Item");
        confirm.setHeaderText("Delete '" + selected.getName() + "'?");
        confirm.setContentText("This action cannot be undone.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            itemService.deleteItem(selected.getId());
            refreshDashboard();
        } catch (RuntimeException ex) {
            showAlert(Alert.AlertType.ERROR, "Delete failed", ex.getMessage());
        }
    }

    private void handleDeleteCustomer() {
        Customer selected = dashboardView.getCustomerTable().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No customer selected",
                    "Please select a customer from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Customer");
        confirm.setHeaderText("Delete '" + selected.getName() + "'?");
        confirm.setContentText("This action cannot be undone.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            customerService.deleteCustomer(selected.getId());
            refreshDashboard();
        } catch (RuntimeException ex) {
            showAlert(Alert.AlertType.ERROR, "Delete failed", ex.getMessage());
        }
    }

    private void showEditInvoice() {
        Invoice selected = dashboardView.getInvoiceTable().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No invoice selected",
                    "Please select an invoice from the table first.");
            return;
        }

        NewInvoiceView newInvoiceView = new NewInvoiceView();
        new NewInvoiceController(newInvoiceView, currentUser, this, selected).showNewInvoice();
    }

    private void handleDeleteInvoice() {
        Invoice selected = dashboardView.getInvoiceTable().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No invoice selected",
                    "Please select an invoice from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Invoice");
        confirm.setHeaderText("Delete invoice #" + selected.getId() + "?");
        confirm.setContentText("Stock for its items will be restored. This action cannot be undone.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            invoiceService.deleteInvoice(selected.getId());
            refreshDashboard();
        } catch (RuntimeException ex) {
            showAlert(Alert.AlertType.ERROR, "Delete failed", ex.getMessage());
        }
    }

    private void handleLogout() {
        LoginController loginController = new LoginController(new LoginView());
        loginController.showLogin();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
