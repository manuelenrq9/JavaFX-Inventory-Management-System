package com.inventory.app.view.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginView {
    private final VBox view;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Button loginButton;
    private final Button registerButton;
    private final Label messageLabel;

    public LoginView() {
        view = new VBox(12);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(30));
        view.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("System Login");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(250);

        loginButton = new Button("Sign In");
        loginButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-pref-width: 250; -fx-padding: 8;");

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");

        registerButton = new Button("Create an account");
        registerButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563eb; -fx-cursor: hand;");

        view.getChildren().addAll(title, usernameField, passwordField, loginButton, messageLabel, registerButton);
    }

    public VBox getView() { return view; }
    public TextField getUsernameField() { return usernameField; }
    public PasswordField getPasswordField() { return passwordField; }
    public Button getLoginButton() { return loginButton; }
    public Button getRegisterButton() { return registerButton; }

    public void setErrorMessage(String message) {
        messageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");
        messageLabel.setText(message);
    }

    public void setSuccessMessage(String message) {
        messageLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-size: 12px;");
        messageLabel.setText(message);
    }
}