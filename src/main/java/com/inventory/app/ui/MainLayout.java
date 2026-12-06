package com.inventory.app.ui;

import javafx.scene.layout.BorderPane;

public class MainLayout {
    private BorderPane root;

    public MainLayout() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        // Registramos este contenedor en el navegador
        ViewNavigator.setMainContainer(root);

        // Por defecto cargamos el Login al arrancar
        ViewNavigator.loadView(new LoginView().getView());
    }

    public BorderPane getRoot() {
        return root;
    }
}