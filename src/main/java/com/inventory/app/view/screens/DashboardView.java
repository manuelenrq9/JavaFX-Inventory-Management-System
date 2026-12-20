package com.inventory.app.view.screens;

import com.inventory.app.model.Customer;
import com.inventory.app.model.Invoice;
import com.inventory.app.model.Item;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

public class DashboardView {
    private BorderPane root;

    // Inventory Table & Controls
    private TableView<Item> itemTable;
    private Button addItemBtn;
    private Button editItemBtn;
    private Button deleteItemBtn;

    // Customer Table & Controls
    private TableView<Customer> customerTable;
    private Button addCustomerBtn;
    private Button editCustomerBtn;
    private Button deleteCustomerBtn;
    private Button logoutBtn;
    private Label lowStockLabel;

    // Invoices Tab
    private TableView<Invoice> invoiceTable;
    private Button newInvoiceBtn;
    private Button invoiceDetailsBtn;
    private Button deleteInvoiceBtn;
    private Button editInvoiceBtn;
    private Map<Integer, String> customerNames = new HashMap<>();

    @SuppressWarnings("unchecked")
    public DashboardView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        // Top Header Banner
        HBox header = new HBox(15);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: #1e293b;");
        Label titleLabel = new Label("Inventory & Invoicing Management System");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white;");

        Region spacer = new Region();
        javafx.scene.layout.HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        header.getChildren().addAll(titleLabel, spacer, logoutBtn);
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        root.setTop(header);

        // Tab Pane for Modules
        TabPane tabPane = new TabPane();

        // --- Tab 1: Inventory Management ---
        Tab inventoryTab = new Tab("Inventory Items");
        inventoryTab.setClosable(false);

        itemTable = new TableView<>();
        TableColumn<Item, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Item, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Item, Double> priceCol = new TableColumn<>("Price ($)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<Item, Integer> stockCol = new TableColumn<>("Stock Qty");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));

        itemTable.getColumns().addAll(idCol, nameCol, priceCol, stockCol);
        itemTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        addItemBtn = new Button("New Item");
        addItemBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");
        editItemBtn = new Button("Edit Selected");
        editItemBtn.setStyle("-fx-background-color: #d97706; -fx-text-fill: white;");
        deleteItemBtn = new Button("Delete Selected");
        deleteItemBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white;");

        HBox itemToolbar = new HBox(10, addItemBtn, editItemBtn, deleteItemBtn);
        itemToolbar.setPadding(new Insets(10, 0, 10, 0));

        lowStockLabel = new Label();
        lowStockLabel.setStyle(
                "-fx-background-color: #fef3c7; -fx-text-fill: #92400e; " +
                "-fx-padding: 8px 12px; -fx-font-weight: bold; -fx-background-radius: 6px;");
        lowStockLabel.setVisible(false);
        lowStockLabel.setManaged(false);

        VBox inventoryLayout = new VBox(10, itemToolbar, lowStockLabel, itemTable);
        inventoryLayout.setPadding(new Insets(15));
        inventoryTab.setContent(inventoryLayout);

        // --- Tab 2: Customer Management ---
        Tab customerTab = new Tab("Customers");
        customerTab.setClosable(false);

        customerTable = new TableView<>();
        TableColumn<Customer, Integer> custIdCol = new TableColumn<>("ID");
        custIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Customer, String> custNameCol = new TableColumn<>("Name");
        custNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Customer, String> custEmailCol = new TableColumn<>("Email");
        custEmailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Customer, String> custPhoneCol = new TableColumn<>("Phone");
        custPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        customerTable.getColumns().addAll(custIdCol, custNameCol, custEmailCol, custPhoneCol);
        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        addCustomerBtn = new Button("New Customer");
        addCustomerBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white;");
        editCustomerBtn = new Button("Edit Selected");
        editCustomerBtn.setStyle("-fx-background-color: #d97706; -fx-text-fill: white;");
        deleteCustomerBtn = new Button("Delete Selected");
        deleteCustomerBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white;");

        HBox customerToolbar = new HBox(10, addCustomerBtn, editCustomerBtn, deleteCustomerBtn);
        customerToolbar.setPadding(new Insets(10, 0, 10, 0));

        VBox customerLayout = new VBox(10, customerToolbar, customerTable);
        customerLayout.setPadding(new Insets(15));
        customerTab.setContent(customerLayout);

        // --- Tab 3: Invoices ---
        Tab invoicesTab = new Tab("Invoices");
        invoicesTab.setClosable(false);

        invoiceTable = new TableView<>();
        TableColumn<Invoice, Integer> invIdCol = new TableColumn<>("ID");
        invIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Invoice, String> invCustomerCol = new TableColumn<>("Customer");
        invCustomerCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        customerNames.getOrDefault(cellData.getValue().getCustomerId(),
                                "Customer #" + cellData.getValue().getCustomerId())));

        TableColumn<Invoice, Double> invTotalCol = new TableColumn<>("Total ($)");
        invTotalCol.setCellValueFactory(new PropertyValueFactory<>("total"));

        TableColumn<Invoice, String> invDateCol = new TableColumn<>("Date");
        invDateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        invoiceTable.getColumns().addAll(invIdCol, invCustomerCol, invTotalCol, invDateCol);
        invoiceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        newInvoiceBtn = new Button("New Invoice");
        newInvoiceBtn.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white;");
        invoiceDetailsBtn = new Button("View Details");
        invoiceDetailsBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");
        deleteInvoiceBtn = new Button("Delete Invoice");
        deleteInvoiceBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white;");
        editInvoiceBtn = new Button("Edit Invoice");
        editInvoiceBtn.setStyle("-fx-background-color: #ea580c; -fx-text-fill: white;");

        HBox invoiceToolbar = new HBox(10, newInvoiceBtn, invoiceDetailsBtn, editInvoiceBtn, deleteInvoiceBtn);
        invoiceToolbar.setPadding(new Insets(10, 0, 10, 0));

        VBox invoiceLayout = new VBox(10, invoiceToolbar, invoiceTable);
        invoiceLayout.setPadding(new Insets(15));
        invoicesTab.setContent(invoiceLayout);

        tabPane.getTabs().addAll(inventoryTab, customerTab, invoicesTab);
        root.setCenter(tabPane);
    }

    public BorderPane getRoot() { return root; }
    public TableView<Item> getItemTable() { return itemTable; }
    public TableView<Customer> getCustomerTable() { return customerTable; }
    public Button getAddItemBtn() { return addItemBtn; }
    public Button getEditItemBtn() { return editItemBtn; }
    public Button getDeleteItemBtn() { return deleteItemBtn; }
    public Button getAddCustomerBtn() { return addCustomerBtn; }
    public Button getEditCustomerBtn() { return editCustomerBtn; }
    public Button getDeleteCustomerBtn() { return deleteCustomerBtn; }
    public Button getLogoutBtn() { return logoutBtn; }
    public TableView<Invoice> getInvoiceTable() { return invoiceTable; }
    public Button getNewInvoiceBtn() { return newInvoiceBtn; }
    public Button getInvoiceDetailsBtn() { return invoiceDetailsBtn; }
    public Button getDeleteInvoiceBtn() { return deleteInvoiceBtn; }
    public Button getEditInvoiceBtn() { return editInvoiceBtn; }

    public void setCustomerNames(Map<Integer, String> names) {
        this.customerNames = names;
        invoiceTable.refresh();
    }

    public void setLowStockAlert(String message) {
        if (message == null || message.isEmpty()) {
            lowStockLabel.setVisible(false);
            lowStockLabel.setManaged(false);
        } else {
            lowStockLabel.setText(message);
            lowStockLabel.setVisible(true);
            lowStockLabel.setManaged(true);
        }
    }
}