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
        if (authService == null) {
            errorLabel.setText("Registration unavailable");
            return;
        }
        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            errorLabel.setText("Passwords do not match");
            return;
        }
        try {
            authService.register(fullNameField.getText(), emailField.getText(), passwordField.getText(), organizerCheckBox.isSelected());
            ViewNavigator.navigateToLogin();
        } catch (SQLException ex) {
            LOGGER.error("Registration failed", ex);
            errorLabel.setText("Unable to register. Try again later.");
        }
    }

    @FXML
    public void onBackToLogin(ActionEvent event) {
        ViewNavigator.navigateToLogin();
    }
}
