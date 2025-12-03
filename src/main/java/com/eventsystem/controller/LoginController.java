package com.eventsystem.controller;

import com.eventsystem.config.SessionManager;
import com.eventsystem.config.ViewNavigator;
import com.eventsystem.model.User;
import com.eventsystem.service.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Controller for login_view.fxml
 * Handles user authentication and role-based navigation
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;
    @FXML private Label errorLabel;

    private AuthService authService;

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    @FXML
    public void initialize() {
        // Clear error label on initialization
        errorLabel.setText("");
    }

    @FXML
    public void handleLoginButtonAction(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        // Clear previous errors
        errorLabel.setText("");
        
        // Basic validation
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password");
            return;
        }
        
        // Check if authService is available
        if (authService == null) {
            errorLabel.setText("Authentication service unavailable");
            return;
        }
        
        // Authenticate user
        boolean authenticated = authService.authenticate(username, password);
        
        if (!authenticated) {
            errorLabel.setText("Invalid username or password");
            return;
        }
        
        // Get user details
        User user = authService.getUserByUsername(username);
        
        if (user == null) {
            errorLabel.setText("User not found");
            return;
        }
        
        // Store user in session
        SessionManager.setCurrentUser(user);
        
        // Navigate based on role
        if (user.getRole() == User.Role.ORGANIZER) {
            ViewNavigator.navigateToOrganizerDashboard();
        } else {
            ViewNavigator.navigateToCustomerDashboard();
        }
    }

    @FXML
    public void handleRegisterLink(ActionEvent event) {
        ViewNavigator.navigateToRegistration();
    }
}
