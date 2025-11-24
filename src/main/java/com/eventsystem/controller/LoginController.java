package com.eventsystem.controller;

import com.eventsystem.config.ViewNavigator;
import com.eventsystem.model.User;
import com.eventsystem.service.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Handles login flow for both customers and organizers.
 */
public class LoginController {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private AuthService authService;

    public void initialize() {
        LOGGER.debug("Login view initialized");
    }

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    @FXML
    public void onLogin(ActionEvent event) {
        if (authService == null) {
            errorLabel.setText("Authentication service unavailable");
            return;
        }
        String email = emailField.getText();
        String password = passwordField.getText();
        try {
            Optional<User> user = authService.login(email, password);
            if (user.isEmpty()) {
                errorLabel.setText("Invalid credentials");
                return;
            }
            switch (user.get().getRole()) {
                case ORGANIZER -> ViewNavigator.navigateToOrganizerDashboard();
                case CUSTOMER -> ViewNavigator.navigateToCustomerDashboard();
                default -> errorLabel.setText("Unsupported role");
            }
        } catch (SQLException ex) {
            LOGGER.error("Login failed", ex);
            errorLabel.setText("Unable to login. Try again later.");
        }
    }

    @FXML
    public void onRegisterLink(ActionEvent event) {
        ViewNavigator.navigateToRegistration();
    }
}
