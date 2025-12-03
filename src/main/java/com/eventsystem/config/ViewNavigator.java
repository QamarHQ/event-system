package com.eventsystem.config;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;

/**
 * Centralizes navigation between JavaFX scenes.
 */
public final class ViewNavigator {

    private static final Logger LOGGER = LoggerFactory.getLogger(ViewNavigator.class);
    private static Stage primaryStage;

    private ViewNavigator() {
        // Utility class
    }

    public static void initialize(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Event Inventory Management System");
        primaryStage.setResizable(true);
    }

    public static void navigateToLogin() {
        navigate("/fxml/login_view.fxml", 480, 640);
    }

    public static void navigateToRegistration() {
        navigate("/fxml/register_view.fxml", 520, 700);
    }

    public static void navigateToCustomerDashboard() {
        navigate("/fxml/customer_main_view.fxml", 768, 1280);
    }

    public static void navigateToOrganizerDashboard() {
        navigate("/fxml/organizer_dashboard.fxml", 820, 1280);
    }

    public static void navigateToEnhancedOrganizerDashboard() {
        navigate("/fxml/organizer_enhanced_dashboard.fxml", 900, 1400);
    }

    public static void navigateToOrganizerMainDashboard() {
        navigate("/fxml/organizer_main_dashboard.fxml", 900, 1400);
    }

    public static void navigateToEventForm() {
        navigate("/fxml/event_form_view.fxml", 600, 900);
    }
    
    public static void navigateToEventFormWithEvent(com.eventsystem.model.Event event) {
        System.out.println("=== NAVIGATE TO EVENT FORM WITH EVENT ===");
        System.out.println("Event: " + event.getName());
        
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(ViewNavigator.class.getResource("/fxml/event_form_view.fxml")));
            loader.setControllerFactory(ViewNavigator::resolveController);
            Parent root = loader.load();
            
            // Get controller and set the event data
            Object controller = loader.getController();
            if (controller != null) {
                ControllerInjector.injectDependencies(controller);
                
                // Set event data on EventFormController
                if (controller instanceof com.eventsystem.controller.EventFormController) {
                    ((com.eventsystem.controller.EventFormController) controller).setEventForEditing(event);
                    System.out.println("Event set on EventFormController for editing");
                }
            }
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(ViewNavigator.class.getResource("/styles/app.css")).toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.setHeight(600);
            primaryStage.setWidth(900);
            primaryStage.setTitle("Edit Event - " + event.getName());
            primaryStage.show();
            System.out.println("Event form displayed with event data");
        } catch (Exception e) {
            System.err.println("Error navigating to event form with event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void navigateToAnalytics() {
        navigate("/fxml/analytics.fxml", 720, 1280);
    }

    public static void navigateToMap() {
        navigate("/fxml/maps_view.fxml", 600, 900);
    }

    private static void navigate(String fxmlPath, int height, int width) {
        System.out.println("=== NAVIGATE CALLED ===");
        System.out.println("FXML Path: " + fxmlPath);
        System.out.println("Height: " + height + ", Width: " + width);
        
        Objects.requireNonNull(primaryStage, "Primary stage has not been initialized");
        try {
            System.out.println("Loading FXML...");
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(ViewNavigator.class.getResource(fxmlPath)));
            loader.setControllerFactory(ViewNavigator::resolveController);
            Parent root = loader.load();
            System.out.println("FXML loaded successfully");
            
            // Inject dependencies into controller even if it was created by fx:controller
            Object controller = loader.getController();
            if (controller != null) {
                ControllerInjector.injectDependencies(controller);
            }
            
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(Objects.requireNonNull(ViewNavigator.class.getResource("/styles/app.css")).toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.show();
            System.out.println("Scene set and stage shown");
        } catch (IOException ex) {
            System.out.println("ERROR loading FXML: " + ex.getMessage());
            ex.printStackTrace();
            LOGGER.error("Unable to load view {}", fxmlPath, ex);
        } catch (Exception ex) {
            System.out.println("UNEXPECTED ERROR: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private static Object resolveController(Class<?> controllerClass) {
        try {
            Object controller = controllerClass.getDeclaredConstructor().newInstance();
            ControllerInjector.injectDependencies(controller);
            return controller;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to instantiate controller " + controllerClass.getName(), e);
        }
    }
}
