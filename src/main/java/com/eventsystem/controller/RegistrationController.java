package com.eventsystem.controller;

import com.eventsystem.config.ViewNavigator;
import com.eventsystem.service.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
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
    private CheckBox organizerCheckBox;

    @FXML
    private Label errorLabel;

    private AuthService authService;

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    @FXML
    public void onRegister(ActionEvent event) {
        errorLabel.setText("");
        
        if (authService == null) {
            errorLabel.setText("Registration unavailable");
            return;
        }
        
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        // Validation
        if (fullName == null || fullName.trim().isEmpty()) {
            errorLabel.setText("Full name is required");
            return;
        }
        
        if (email == null || email.trim().isEmpty()) {
            errorLabel.setText("Email is required");
            return;
        }
        
        if (!email.contains("@")) {
            errorLabel.setText("Invalid email address");
            return;
        }
        
        if (password == null || password.isEmpty()) {
            errorLabel.setText("Password is required");
            return;
        }
        
        if (password.length() < 6) {
            errorLabel.setText("Password must be at least 6 characters");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Passwords do not match");
            return;
        }
        
        try {
            authService.register(fullName.trim(), email.trim(), password, organizerCheckBox.isSelected());
            LOGGER.info("User registered successfully: {}", email);
            ViewNavigator.navigateToLogin();
        } catch (SQLException ex) {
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
