package com.inventory.app.controller;

import com.inventory.app.service.UserService;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.LoginView;
import com.inventory.app.view.screens.RegisterView;

public class RegisterController {
    private final RegisterView registerView;
    private final UserService userService;

    public RegisterController(RegisterView registerView) {
        this(registerView, new UserService());
    }

    RegisterController(RegisterView registerView, UserService userService) {
        this.registerView = registerView;
        this.userService = userService;
        initEvents();
    }

    private void initEvents() {
        registerView.getRegisterButton().setOnAction(event -> handleRegistration());
        registerView.getConfirmPasswordField().setOnAction(event -> handleRegistration());
        registerView.getBackToLoginButton().setOnAction(event -> showLogin());
    }

    public void showRegister() {
        ViewNavigator.loadView(registerView.getView());
    }

    private void handleRegistration() {
        String name = registerView.getNameField().getText().trim();
        String username = registerView.getUsernameField().getText().trim();
        String email = registerView.getEmailField().getText().trim();
        String password = registerView.getPasswordField().getText();
        String confirmPassword = registerView.getConfirmPasswordField().getText();

        if (name.isEmpty() || username.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
            registerView.setErrorMessage("Please complete all fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            registerView.setErrorMessage("Passwords do not match.");
            return;
        }

        try {
            userService.registerUser(name, username, password, email);
            showLogin("Registration successful. Please sign in.");
        } catch (IllegalArgumentException ex) {
            registerView.setErrorMessage(ex.getMessage());
        } catch (RuntimeException ex) {
            registerView.setErrorMessage("Registration failed: " + ex.getMessage());
        }
    }

    private void showLogin() {
        showLogin(null);
    }

    private void showLogin(String successMessage) {
        LoginView loginView = new LoginView();
        if (successMessage != null) {
            loginView.setSuccessMessage(successMessage);
        }
        LoginController loginController = new LoginController(loginView);
        loginController.showLogin();
    }
}
