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
 * 2. Backend Team: ✅
 *    - ✅ Dependency injection implemented (ServiceRegistry)
 *    - ✅ Service implementations initialized on startup
 *    - ✅ Application-wide error handling
 *    - ✅ Configuration loading (AppConfig with database connection, API keys)
 *    
 * 3. Database Team: ✅
 *    - ✅ Database connection initialization (DatabaseConfig)
 *    - ✅ Schema migration/setup on first run (DatabaseInitializer)
 *    - ✅ SQLite JDBC implementation with PreparedStatements
 *    
 * 4. Analytics Team (Ledian):
 *    - ✅ Analytics service implemented (DefaultAnalyticsService)
 *    - Note: Chart data refresh can be done on-demand via controller refresh buttons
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
