package com.inventory.app.controller;

import com.inventory.app.model.User;
import com.inventory.app.service.CustomerService;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.AddCustomerView;

public class AddCustomerController {
    private final AddCustomerView addCustomerView;
    private final User currentUser;
    private final DashboardController dashboardController;
    private final CustomerService customerService = new CustomerService();

    public AddCustomerController(AddCustomerView addCustomerView, User currentUser,
                                 DashboardController dashboardController) {
        this.addCustomerView = addCustomerView;
        this.currentUser = currentUser;
        this.dashboardController = dashboardController;
        initEvents();
    }

    private void initEvents() {
        addCustomerView.getSaveButton().setOnAction(event -> handleSave());
        addCustomerView.getCancelButton().setOnAction(event -> handleCancel());
        addCustomerView.getPhoneField().setOnAction(event -> handleSave());
    }

    public void showAddCustomer() {
        ViewNavigator.loadView(addCustomerView.getView());
    }

    private void handleSave() {
        String name = addCustomerView.getNameField().getText().trim();
        String address = addCustomerView.getAddressField().getText().trim();
        String email = addCustomerView.getEmailField().getText().trim();
        String phone = addCustomerView.getPhoneField().getText().trim();

        if (name.isEmpty()) {
            addCustomerView.setErrorMessage("Customer name is required.");
            return;
        }

        try {
            customerService.addCustomer(name, address, email, phone, currentUser.getId());

            dashboardController.refreshDashboard();
            dashboardController.showDashboard();
        } catch (IllegalArgumentException ex) {
            addCustomerView.setErrorMessage(ex.getMessage());
        } catch (RuntimeException ex) {
            addCustomerView.setErrorMessage("Could not save customer: " + ex.getMessage());
        }
    }

    private void handleCancel() {
        dashboardController.showDashboard();
    }
}
