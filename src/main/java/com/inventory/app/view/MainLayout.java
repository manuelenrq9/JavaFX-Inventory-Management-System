package com.inventory.app.view;

import com.inventory.app.view.node.LoginView;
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