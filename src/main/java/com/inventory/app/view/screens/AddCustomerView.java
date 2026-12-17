package com.inventory.app.view.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class AddCustomerView {
    private final VBox view;
    private final TextField nameField;
    private final TextField addressField;
    private final TextField emailField;
    private final TextField phoneField;
    private final Button saveButton;
    private final Button cancelButton;
    private final Label messageLabel;
    private final Label title;

    public AddCustomerView() {
        view = new VBox(12);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(30));
        view.setStyle("-fx-background-color: #f8fafc;");

        title = new Label("Add New Customer");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        nameField = new TextField();
        nameField.setPromptText("Customer name");
        nameField.setMaxWidth(280);

        addressField = new TextField();
        addressField.setPromptText("Address");
        addressField.setMaxWidth(280);

        emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setMaxWidth(280);

        phoneField = new TextField();
        phoneField.setPromptText("Phone");
        phoneField.setMaxWidth(280);

        saveButton = new Button("Save Customer");
        saveButton.setStyle(
                "-fx-background-color: #16a34a; -fx-text-fill: white; " +
                        "-fx-pref-width: 280; -fx-padding: 8;");

        cancelButton = new Button("Cancel");
        cancelButton.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-cursor: hand;");

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");

        view.getChildren().addAll(
                title, nameField, addressField, emailField, phoneField,
                saveButton, messageLabel, cancelButton);
    }

    public VBox getView() { return view; }
    public TextField getNameField() { return nameField; }
    public TextField getAddressField() { return addressField; }
    public TextField getEmailField() { return emailField; }
    public TextField getPhoneField() { return phoneField; }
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
