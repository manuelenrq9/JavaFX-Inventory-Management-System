package com.inventory.app.controller;

import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.AddItemView;
import com.inventory.app.view.screens.DashboardView;

public class DashboardController {
    private final DashboardView dashboardView;

    public DashboardController(DashboardView dashboardView) {
        this.dashboardView = dashboardView;
        initEvents();
    }

    private void initEvents() {
        dashboardView.getAddItemBtn().setOnAction(event -> showAddItem());
    }

    public void showDashboard() {
        ViewNavigator.loadView(dashboardView.getRoot());
    }

    private void showAddItem() {
        AddItemView addItemView = new AddItemView();
        ViewNavigator.loadView(addItemView.getView());
    }
}
