package com.eventsystem;

import com.eventsystem.config.AppConfig;
import com.eventsystem.config.DatabaseConfig;
import com.eventsystem.config.ServiceRegistry;
import com.eventsystem.config.ViewNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX Application Entry Point
 */
public class EventInventoryApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            System.err.println("Uncaught exception on thread " + t.getName() + ": " + e.getMessage());
            e.printStackTrace();
        });

        AppConfig config = AppConfig.load();

        // Database Team: Initialize database on startup ✅
        try {
            DatabaseConfig.configure(config);
            com.eventsystem.config.DatabaseConfig.initializeDatabase();
            System.out.println("Database initialized successfully");
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }

        // Backend Team: Initialize services / DI
        ServiceRegistry.initialize(config);
        
        // Frontend responsibility ✅
        ViewNavigator.initialize(primaryStage);
        ViewNavigator.navigateToLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
