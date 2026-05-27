package com.example.demo1.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Nominamgapp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/example/demo1/Pantallas/NominaMG.fxml")
        );
        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.setTitle("Gestion de Nomina");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
