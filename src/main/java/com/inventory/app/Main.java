package com.inventory.app;

import com.inventory.app.dao.DatabaseConnection;
import com.inventory.app.controller.LoginController;
import com.inventory.app.view.MainLayout;
import com.inventory.app.view.ViewNavigator;
import com.inventory.app.view.screens.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void init() {
        DatabaseConnection.initializeDatabase();
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Inventory & Invoicing Management System");

        // Inicializamos el layout principal de la app
        MainLayout mainLayout = new MainLayout();
        Scene scene = new Scene(mainLayout.getRoot(), 900, 600);

        ViewNavigator.setMainContainer(mainLayout.getRoot());
        new LoginController(new LoginView()).showLogin();

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}