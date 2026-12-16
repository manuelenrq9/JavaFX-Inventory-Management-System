package com.inventory.app.controller;

import com.inventory.app.model.User;
import com.inventory.app.service.ItemService;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.AddItemView;
import com.inventory.app.view.screens.DashboardView;

public class DashboardController {
    private final DashboardView dashboardView;
    private final User currentUser;
    private final ItemService itemService = new ItemService();

    public DashboardController(DashboardView dashboardView, User currentUser) {
        this.dashboardView = dashboardView;
        this.currentUser = currentUser;
        initEvents();
    }

    private void initEvents() {
        dashboardView.getAddItemBtn().setOnAction(event -> showAddItem());
    }

    public void showDashboard() {
        ViewNavigator.loadView(dashboardView.getRoot());
    }

    public void refreshDashboard() {
        dashboardView.getItemTable().getItems()
                .setAll(itemService.getItemsForUser(currentUser.getId()));
    }

    private void showAddItem() {
        AddItemView addItemView = new AddItemView();
        new AddItemController(addItemView, currentUser, this).showAddItem();
    }
}
