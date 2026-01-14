package com.acovisualization;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main application class for the Ant Colony Optimization visualization.
 * Initializes the JavaFX application and sets up the main window.
 */
public class ACOApp extends Application {
    /**
     * JavaFX application entry point.
     * Creates the main window and initializes the UI controller.
     * 
     * @param primaryStage The primary stage (window) for the application
     */
    @Override
    public void start(Stage primaryStage) {
        // Create the main controller which builds the UI
        ACOController controller = new ACOController();
        
        // Create scene with the controller's root pane (larger to fit bigger canvas)
        Scene scene = new Scene(controller.getRoot(), 1600, 1000);
        
        // Configure window
        primaryStage.setTitle("Ant Colony Optimization - Shortest Path Finder");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1400);
        primaryStage.setMinHeight(900);
        primaryStage.show();
    }

    /**
     * Application entry point.
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
