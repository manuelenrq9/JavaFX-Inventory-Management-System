package com.inventory.app.view;

import javafx.scene.layout.BorderPane;

public class MainLayout {
    private final BorderPane root;

    public MainLayout() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");
    }

    public BorderPane getRoot() {
        return root;
    }
}