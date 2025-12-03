package com.eventsystem.controller;

import com.eventsystem.config.ViewNavigator;
import com.eventsystem.service.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

/**
 * Handles account registration workflows.
 */
public class RegistrationController {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrationController.class);

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private RadioButton customerRadioButton;

    @FXML
    private RadioButton organizerRadioButton;

    @FXML
    private Label errorLabel;

    private AuthService authService;

    @FXML
    public void initialize() {
        System.out.println("=== RegistrationController.initialize() CALLED ===");
        System.out.println("RegistrationController instance created: " + this);
    }

    public void setAuthService(AuthService authService) {
        System.out.println("=== RegistrationController.setAuthService() CALLED ===");
        System.out.println("AuthService: " + authService);
        this.authService = authService;
    }

    @FXML
    public void onRegister(ActionEvent event) {
        System.out.println("=== REGISTRATION CONTROLLER DEBUG ===");
        System.out.println("onRegister called");
        
        errorLabel.setText("");
        
        if (authService == null) {
            System.out.println("ERROR: AuthService is null!");
            errorLabel.setText("Registration unavailable");
            return;
        }
        
        System.out.println("AuthService available: " + authService.getClass().getName());
        
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        boolean isOrganizer = organizerRadioButton.isSelected();
        
        System.out.println("Full Name: " + fullName);
        System.out.println("Email: " + email);
        System.out.println("Password length: " + (password != null ? password.length() : 0));
        System.out.println("Is Organizer: " + isOrganizer);
        System.out.println("Is Customer: " + customerRadioButton.isSelected());
        
        // Validation
        if (fullName == null || fullName.trim().isEmpty()) {
            System.out.println("Validation failed: Full name is required");
            errorLabel.setText("Full name is required");
            return;
        }
        
        if (email == null || email.trim().isEmpty()) {
            System.out.println("Validation failed: Email is required");
            errorLabel.setText("Email is required");
            return;
        }
        
        if (!email.contains("@")) {
            System.out.println("Validation failed: Invalid email");
            errorLabel.setText("Invalid email address");
            return;
        }
        
        if (password == null || password.isEmpty()) {
            System.out.println("Validation failed: Password is required");
            errorLabel.setText("Password is required");
            return;
        }
        
        if (password.length() < 6) {
            System.out.println("Validation failed: Password too short");
            errorLabel.setText("Password must be at least 6 characters");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            System.out.println("Validation failed: Passwords don't match");
            errorLabel.setText("Passwords do not match");
            return;
        }
        
        System.out.println("Validation passed, calling authService.register()");
        
        try {
            boolean success = authService.register(fullName.trim(), email.trim(), password, isOrganizer);
            System.out.println("Registration result: " + success);
            
            if (success) {
                LOGGER.info("User registered successfully: {}", email);
                System.out.println("Navigating to login screen");
                ViewNavigator.navigateToLogin();
            } else {
                System.out.println("Registration returned false");
                errorLabel.setText("Registration failed. Email may already be in use.");
            }
        } catch (Exception ex) {
            System.out.println("Exception during registration: " + ex.getClass().getName());
            System.out.println("Exception message: " + ex.getMessage());
            ex.printStackTrace();
            LOGGER.error("Registration failed", ex);
            if (ex.getMessage() != null && ex.getMessage().contains("UNIQUE")) {
                errorLabel.setText("Email already registered");
            } else {
                errorLabel.setText("Unable to register. Try again later.");
            }
        }
    }

    @FXML
    public void onBackToLogin(ActionEvent event) {
        ViewNavigator.navigateToLogin();
    }
}
