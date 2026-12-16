package com.inventory.app.controller;

import com.inventory.app.model.User;
import com.inventory.app.service.CustomerService;
import com.inventory.app.service.ItemService;
import com.inventory.app.service.UserService;
import com.inventory.app.view.screens.RegisterView;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.DashboardView;
import com.inventory.app.view.screens.LoginView;

public class LoginController {
    private final LoginView loginView;
    private final UserService userService = new UserService();
    private final ItemService itemService = new ItemService();
    private final CustomerService customerService = new CustomerService();

    public LoginController(LoginView loginView) {
        this.loginView = loginView;
        initEvents();
    }

    private void initEvents() {
        // Configuramos el evento del botón
        loginView.getLoginButton().setOnAction(e -> handleLogin());

        // También permitir Enter en el campo de contraseña
        loginView.getPasswordField().setOnAction(e -> handleLogin());
        loginView.getRegisterButton().setOnAction(e -> openRegistration());
    }

    public void showLogin() {
        ViewNavigator.loadView(loginView.getView());
    }

    private void openRegistration() {
        RegisterController registerController = new RegisterController(new RegisterView());
        registerController.showRegister();
    }

    private void handleLogin() {
        String username = loginView.getUsernameField().getText().trim();
        String password = loginView.getPasswordField().getText();

        if (username.isEmpty() || password.isEmpty()) {
            loginView.setErrorMessage("Please enter username and password.");
            return;
        }

        try {
            User user = userService.login(username, password);
            DashboardView dashboardView = new DashboardView();

            dashboardView.getItemTable().getItems()
                    .setAll(itemService.getItemsForUser(user.getId()));
            dashboardView.getCustomerTable().getItems()
                    .setAll(customerService.getCustomersForUser(user.getId()));

            System.out.println("[INFO] Login successful for: " + username);
            new DashboardController(dashboardView, user).showDashboard();
        } catch (IllegalArgumentException ex) {
            loginView.setErrorMessage(ex.getMessage());
        } catch (RuntimeException ex) {
            loginView.setErrorMessage("Unable to load your account: " + ex.getMessage());
        }
    }
}