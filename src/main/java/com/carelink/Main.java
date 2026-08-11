package com.carelink;

import com.carelink.database.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            Parent splashRoot = FXMLLoader.load(getClass().getResource("/fxml/splash.fxml"));
            primaryStage.setTitle("CareLink - Loading");
            
            Scene scene = new Scene(splashRoot, 600, 400);
            try {
                scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            } catch (Exception ex) {
                System.err.println("Could not load style.css: " + ex.getMessage());
            }
 
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception e) {
            System.err.println("Failed to load splash screen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

