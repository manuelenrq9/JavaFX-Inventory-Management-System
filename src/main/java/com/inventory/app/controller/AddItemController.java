package com.inventory.app.controller;

import com.inventory.app.model.User;
import com.inventory.app.service.ItemService;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.AddItemView;

public class AddItemController {
    private final AddItemView addItemView;
    private final User currentUser;
    private final DashboardController dashboardController;
    private final ItemService itemService = new ItemService();

    public AddItemController(AddItemView addItemView, User currentUser,
                             DashboardController dashboardController) {
        this.addItemView = addItemView;
        this.currentUser = currentUser;
        this.dashboardController = dashboardController;
        initEvents();
    }

    private void initEvents() {
        addItemView.getSaveButton().setOnAction(event -> handleSave());
        addItemView.getCancelButton().setOnAction(event -> handleCancel());
        addItemView.getStockField().setOnAction(event -> handleSave());
    }

    public void showAddItem() {
        ViewNavigator.loadView(addItemView.getView());
    }

    private void handleSave() {
        String name = addItemView.getNameField().getText().trim();
        String priceText = addItemView.getPriceField().getText().trim();
        String stockText = addItemView.getStockField().getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            addItemView.setErrorMessage("Please complete all fields.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int stock = Integer.parseInt(stockText);

            itemService.addItem(name, stock, price, currentUser.getId());

            dashboardController.refreshDashboard();
            dashboardController.showDashboard();
        } catch (NumberFormatException ex) {
            addItemView.setErrorMessage("Price and stock must be valid numbers.");
        } catch (IllegalArgumentException ex) {
            addItemView.setErrorMessage(ex.getMessage());
        } catch (RuntimeException ex) {
            addItemView.setErrorMessage("Could not save item: " + ex.getMessage());
        }
    }

    private void handleCancel() {
        dashboardController.showDashboard();
    }
}
