package com.eventsystem;

import com.eventsystem.config.AppConfig;
import com.eventsystem.config.DatabaseConfig;
import com.eventsystem.config.ServiceRegistry;
import com.eventsystem.config.ViewNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX Application Entry Point
 * 
 * TEAM RESPONSIBILITIES:
 * 
 * 1. Frontend (CURRENT - Joud): ✅
 *    - JavaFX application setup and scene management
 *    - FXML loading and controller initialization  
 *    - Navigation between scenes
 *    
 * 2. Backend Team: 
 *    - TODO: Implement dependency injection for services
 *    - TODO: Initialize service implementations on startup
 *    - TODO: Handle application-wide error handling
 *    - TODO: Configuration loading (database connection, API keys)
 *    
 * 3. Database Team:
 *    - TODO: Database connection initialization  
 *    - TODO: Schema migration/setup on first run
 *    - TODO: Connection pooling setup
 *    
 * 4. Analytics Team (Ledian):
 *    - TODO: Initialize analytics data collectors
 *    - TODO: Setup chart data refresh timers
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
