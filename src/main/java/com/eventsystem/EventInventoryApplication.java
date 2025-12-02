package com.eventsystem;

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
        // Database Team: Initialize database on startup ✅
        try {
            com.eventsystem.config.DatabaseConfig.initializeDatabase();
            System.out.println("Database initialized successfully");
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Frontend responsibility ✅
        ViewNavigator.initialize(primaryStage);
        ViewNavigator.navigateToLogin();
        
        // TODO (Backend Team): Initialize dependency injection container
        // ServiceContainer.initialize();
        
        // TODO (API Integration Team): Initialize external service clients  
        // GoogleMapsClient.initialize(apiKey);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
