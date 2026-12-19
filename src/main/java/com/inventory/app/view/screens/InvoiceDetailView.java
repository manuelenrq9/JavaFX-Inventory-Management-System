package com.inventory.app.view.screens;

import com.inventory.app.model.InvoiceItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

public class InvoiceDetailView {
    private final VBox view;
    private final Label invoiceIdLabel;
    private final Label customerLabel;
    private final Label dateLabel;
    private final Label totalLabel;
    private final TableView<InvoiceItem> itemsTable;
    private final ObservableList<InvoiceItem> items;
    private final Button backButton;
    private Map<Integer, String> itemNames = new HashMap<>();

    @SuppressWarnings("unchecked")
    public InvoiceDetailView() {
        view = new VBox(12);
        view.setAlignment(Pos.TOP_CENTER);
        view.setPadding(new Insets(30));
        view.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Invoice Details");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        invoiceIdLabel = new Label();
        invoiceIdLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        customerLabel = new Label();
        customerLabel.setStyle("-fx-font-size: 13px;");

        dateLabel = new Label();
        dateLabel.setStyle("-fx-font-size: 13px;");

        totalLabel = new Label();
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        items = FXCollections.observableArrayList();
        itemsTable = new TableView<>(items);
        itemsTable.setPrefHeight(250);
        itemsTable.setMaxWidth(520);

        TableColumn<InvoiceItem, String> itemCol = new TableColumn<>("Item");
        itemCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        itemNames.getOrDefault(cellData.getValue().getItemId(),
                                "Item #" + cellData.getValue().getItemId())));
        itemCol.setPrefWidth(180);

        TableColumn<InvoiceItem, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(60);

        TableColumn<InvoiceItem, Double> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("unitPriceAtSale"));
        priceCol.setPrefWidth(100);

        TableColumn<InvoiceItem, Double> subtotalCol = new TableColumn<>("Subtotal");
        subtotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        subtotalCol.setPrefWidth(100);

        itemsTable.getColumns().addAll(itemCol, qtyCol, priceCol, subtotalCol);

        backButton = new Button("Back to Dashboard");
        backButton.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-cursor: hand;");

        view.getChildren().addAll(
                title, invoiceIdLabel, customerLabel, dateLabel,
                itemsTable, totalLabel, backButton);
    }

    public VBox getView() { return view; }
    public Label getInvoiceIdLabel() { return invoiceIdLabel; }
    public Label getCustomerLabel() { return customerLabel; }
    public Label getDateLabel() { return dateLabel; }
    public Label getTotalLabel() { return totalLabel; }
    public TableView<InvoiceItem> getItemsTable() { return itemsTable; }
    public ObservableList<InvoiceItem> getItems() { return items; }
    public Button getBackButton() { return backButton; }

    public void setItemNames(Map<Integer, String> names) {
        this.itemNames = names;
        itemsTable.refresh();
    }
}
