package com.inventory.app;

import com.inventory.app.dao.DatabaseConnection;
import com.inventory.app.model.User;
import com.inventory.app.service.UserService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void init() {
        // Automatically initialize SQLite database and tables before UI loads
        DatabaseConnection.initializeDatabase();
        System.out.println("[INFO] Database initialized successfully for JavaFX.");
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Inventory & Invoicing Management System");
        showWelcomeView(primaryStage);
    }

    private void showWelcomeView(Stage primaryStage) {
        Label titleLabel = new Label("Welcome to Inventory System");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        Label subtitleLabel = new Label("Backend connected & verified. Ready for UI integration.");
        subtitleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666;");

        Button openLoginBtn = new Button("Open Login Window");
        openLoginBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 16;");

        // Switch to the login view when clicked
        openLoginBtn.setOnAction(e -> showLoginView(primaryStage));

        VBox root = new VBox(15, titleLabel, subtitleLabel, openLoginBtn);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8fafc;");

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showLoginView(Stage primaryStage) {
        Label title = new Label("System Login");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(250);

        Button loginButton = new Button("Sign In");
        loginButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-pref-width: 250; -fx-padding: 8;");

        Button backButton = new Button("Back");
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-cursor: hand;");
        backButton.setOnAction(e -> showWelcomeView(primaryStage));

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");

        // Wire authentication logic
        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter both username and password.");
                return;
            }

            try {
                // Call the UserService backend authentication
                UserService userService = new UserService();
                User user = userService.login(username, password);

                if (user != null) {
                    System.out.println("[INFO] Login successful for user: " + username);
                    errorLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-size: 12px;");
                    errorLabel.setText("Login successful! Loading dashboard...");
                    // TODO: Trigger transition to main inventory dashboard view next
                } else {
                    errorLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");
                    errorLabel.setText("Invalid username or password.");
                }
            } catch (Exception ex) {
                errorLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");
                errorLabel.setText("Authentication error: " + ex.getMessage());
            }
        });

        VBox root = new VBox(12, title, usernameField, passwordField, loginButton, errorLabel, backButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8fafc;");

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}