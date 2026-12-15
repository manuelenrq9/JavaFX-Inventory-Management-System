package com.inventory.app.view.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class RegisterView {
    private final VBox view;
    private final TextField nameField;
    private final TextField usernameField;
    private final TextField emailField;
    private final PasswordField passwordField;
    private final PasswordField confirmPasswordField;
    private final Button registerButton;
    private final Button backToLoginButton;
    private final Label messageLabel;

    public RegisterView() {
        view = new VBox(10);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(30));
        view.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Create Account");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        nameField = new TextField();
        nameField.setPromptText("Full name");
        nameField.setMaxWidth(280);

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(280);

        emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setMaxWidth(280);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(280);

        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm password");
        confirmPasswordField.setMaxWidth(280);

        registerButton = new Button("Register");
        registerButton.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; " +
                        "-fx-pref-width: 280; -fx-padding: 8;");

        backToLoginButton = new Button("Back to Login");
        backToLoginButton.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-cursor: hand;");

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");

        view.getChildren().addAll(
                title, nameField, usernameField, emailField, passwordField,
                confirmPasswordField, registerButton, messageLabel, backToLoginButton);
    }

    public VBox getView() { return view; }
    public TextField getNameField() { return nameField; }
    public TextField getUsernameField() { return usernameField; }
    public TextField getEmailField() { return emailField; }
    public PasswordField getPasswordField() { return passwordField; }
    public PasswordField getConfirmPasswordField() { return confirmPasswordField; }
    public Button getRegisterButton() { return registerButton; }
    public Button getBackToLoginButton() { return backToLoginButton; }

    public void setErrorMessage(String message) {
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");
        messageLabel.setText(message);
    }
}
