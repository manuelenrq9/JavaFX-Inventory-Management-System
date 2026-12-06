package com.inventory.app.view;

import javafx.scene.Node;
import javafx.scene.layout.BorderPane;

public class ViewNavigator {
    private static BorderPane mainContainer;

    // Se inyecta el contenedor principal al iniciar la aplicación
    public static void setMainContainer(BorderPane container) {
        mainContainer = container;
    }

    // Método genérico para cambiar la vista central de forma fluida
    public static void loadView(Node viewNode) {
        if (mainContainer != null) {
            mainContainer.setCenter(viewNode);
        }
    }
}