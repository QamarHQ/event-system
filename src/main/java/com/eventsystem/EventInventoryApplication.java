package com.eventsystem;

import com.eventsystem.config.DatabaseInitializer;
import com.eventsystem.config.ViewNavigator;
import javafx.application.Application;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the Event Inventory Management System JavaFX application.
 */
public class EventInventoryApplication extends Application {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventInventoryApplication.class);

    @Override
    public void start(Stage primaryStage) {
        LOGGER.info("Starting Event Inventory Management System");
        
        // Initialize database schema
        DatabaseInitializer.initialize();
        
        ViewNavigator.initialize(primaryStage);
        ViewNavigator.navigateToLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
