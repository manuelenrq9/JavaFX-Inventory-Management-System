package com.inventory.app.view.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class AddItemView {
    private final VBox view;
    private final TextField nameField;
    private final TextField priceField;
    private final TextField stockField;
    private final Button saveButton;
    private final Button cancelButton;
    private final Label messageLabel;
    private final Label title;

    public AddItemView() {
        view = new VBox(12);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(30));
        view.setStyle("-fx-background-color: #f8fafc;");

        title = new Label("Add New Item");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        nameField = new TextField();
        nameField.setPromptText("Item name");
        nameField.setMaxWidth(280);

        priceField = new TextField();
        priceField.setPromptText("Price ($)");
        priceField.setMaxWidth(280);

        stockField = new TextField();
        stockField.setPromptText("Stock quantity");
        stockField.setMaxWidth(280);

        saveButton = new Button("Save Item");
        saveButton.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; " +
                        "-fx-pref-width: 280; -fx-padding: 8;");

        cancelButton = new Button("Cancel");
        cancelButton.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-cursor: hand;");

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");

        view.getChildren().addAll(
                title, nameField, priceField, stockField, saveButton, messageLabel, cancelButton);
    }

    public VBox getView() { return view; }
    public TextField getNameField() { return nameField; }
    public TextField getPriceField() { return priceField; }
    public TextField getStockField() { return stockField; }
    public Button getSaveButton() { return saveButton; }
    public Button getCancelButton() { return cancelButton; }

    public void setErrorMessage(String message) {
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");
        messageLabel.setText(message);
    }

    public void setTitle(String text) {
        title.setText(text);
    }
}
