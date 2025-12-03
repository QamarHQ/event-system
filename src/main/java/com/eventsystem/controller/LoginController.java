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
        System.out.println("=== LOGIN BUTTON CLICKED ===");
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
            System.out.println("ERROR: authService is null!");
            errorLabel.setText("Authentication service unavailable");
            return;
        }
        
        // Authenticate user
        System.out.println("Authenticating user: " + username);
        boolean authenticated = authService.authenticate(username, password);
        System.out.println("Authentication result: " + authenticated);
        
        if (!authenticated) {
            errorLabel.setText("Invalid username or password");
            return;
        }
        
        // Get user details
        System.out.println("Getting user details for: " + username);
        User user = authService.getUserByUsername(username);
        
        if (user == null) {
            System.out.println("ERROR: User is null after authentication!");
            errorLabel.setText("User not found");
            return;
        }
        
        System.out.println("User found: " + user.getFullName() + ", Role: " + user.getRole());
        
        // Store user in session
        SessionManager.setCurrentUser(user);
        System.out.println("User stored in session");
        
        // Navigate based on role
        if (user.getRole() == User.Role.ORGANIZER) {
            System.out.println("Navigating to ORGANIZER dashboard");
            ViewNavigator.navigateToOrganizerDashboard();
        } else {
            System.out.println("Navigating to CUSTOMER dashboard");
            ViewNavigator.navigateToCustomerDashboard();
        }
        System.out.println("Navigation method called");
    }

    @FXML
    public void handleRegisterLink(ActionEvent event) {
        ViewNavigator.navigateToRegistration();
    }
}
