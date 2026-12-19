package com.inventory.app.view.screens;

import com.inventory.app.model.Customer;
import com.inventory.app.model.InvoiceItem;
import com.inventory.app.model.Item;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

public class NewInvoiceView {
    private final VBox view;
    private final ComboBox<Customer> customerCombo;
    private final ComboBox<Item> itemCombo;
    private final TextField quantityField;
    private final Button addLineBtn;
    private final TableView<InvoiceItem> lineTable;
    private final ObservableList<InvoiceItem> lineItems;
    private final Button removeLineBtn;
    private final Label totalLabel;
    private final Button saveButton;
    private final Button cancelButton;
    private final Label messageLabel;
    private final Label title;
    private Map<Integer, String> itemNames = new HashMap<>();

    @SuppressWarnings("unchecked")
    public NewInvoiceView() {
        view = new VBox(12);
        view.setAlignment(Pos.TOP_CENTER);
        view.setPadding(new Insets(30));
        view.setStyle("-fx-background-color: #f8fafc;");

        title = new Label("New Invoice");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        // Customer selection
        customerCombo = new ComboBox<>();
        customerCombo.setPromptText("Select customer");
        customerCombo.setMaxWidth(280);
        customerCombo.setCellFactory(lv -> customerCell());
        customerCombo.setButtonCell(customerCell());

        // Item selection row
        itemCombo = new ComboBox<>();
        itemCombo.setPromptText("Select item");
        itemCombo.setMaxWidth(200);
        itemCombo.setCellFactory(lv -> itemCell());
        itemCombo.setButtonCell(itemCell());

        quantityField = new TextField();
        quantityField.setPromptText("Qty");
        quantityField.setMaxWidth(80);

        addLineBtn = new Button("Add");
        addLineBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");

        HBox itemRow = new HBox(10, itemCombo, quantityField, addLineBtn);
        itemRow.setAlignment(Pos.CENTER_LEFT);

        // Line items table
        lineItems = FXCollections.observableArrayList();
        lineTable = new TableView<>(lineItems);
        lineTable.setPrefHeight(200);
        lineTable.setMaxWidth(520);

        TableColumn<InvoiceItem, String> itemCol = new TableColumn<>("Item");
        itemCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        itemNames.getOrDefault(cellData.getValue().getItemId(),
                                "Item #" + cellData.getValue().getItemId())));
        itemCol.setPrefWidth(160);

        TableColumn<InvoiceItem, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(60);

        TableColumn<InvoiceItem, Double> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("unitPriceAtSale"));
        priceCol.setPrefWidth(100);

        TableColumn<InvoiceItem, Double> subtotalCol = new TableColumn<>("Subtotal");
        subtotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        subtotalCol.setPrefWidth(100);

        lineTable.getColumns().addAll(itemCol, qtyCol, priceCol, subtotalCol);

        removeLineBtn = new Button("Remove Selected");
        removeLineBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white;");

        totalLabel = new Label("Total: $0.00");
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        saveButton = new Button("Save Invoice");
        saveButton.setStyle(
                "-fx-background-color: #16a34a; -fx-text-fill: white; " +
                        "-fx-pref-width: 280; -fx-padding: 8;");

        cancelButton = new Button("Cancel");
        cancelButton.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-cursor: hand;");

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");

        view.getChildren().addAll(
                title, customerCombo, itemRow, lineTable, removeLineBtn,
                totalLabel, saveButton, messageLabel, cancelButton);
    }

    private ListCell<Customer> customerCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                setText(empty || customer == null ? null : customer.getName());
            }
        };
    }

    private ListCell<Item> itemCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " — $" + item.getPrice() + " (stock: " + item.getStock() + ")");
                }
            }
        };
    }

    public VBox getView() { return view; }
    public ComboBox<Customer> getCustomerCombo() { return customerCombo; }
    public ComboBox<Item> getItemCombo() { return itemCombo; }
    public TextField getQuantityField() { return quantityField; }
    public Button getAddLineBtn() { return addLineBtn; }
    public TableView<InvoiceItem> getLineTable() { return lineTable; }
    public ObservableList<InvoiceItem> getLineItems() { return lineItems; }
    public Button getRemoveLineBtn() { return removeLineBtn; }
    public Label getTotalLabel() { return totalLabel; }
    public Button getSaveButton() { return saveButton; }
    public Button getCancelButton() { return cancelButton; }

    public void setTitle(String text) {
        title.setText(text);
    }

    public void setItemNames(Map<Integer, String> names) {
        this.itemNames = names;
        lineTable.refresh();
    }

    public void setErrorMessage(String message) {
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");
        messageLabel.setText(message);
    }
}
