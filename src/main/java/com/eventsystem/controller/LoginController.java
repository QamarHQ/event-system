package com.eventsystem.controller;

import com.eventsystem.service.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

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
        
        // Check if AuthService is available
        if (authService == null) {
            errorLabel.setText("Authentication service unavailable");
            return;
        }
        
        try {
            // Authenticate user
            boolean authenticated = authService.authenticate(username, password);
            
            if (!authenticated) {
                errorLabel.setText("Invalid username or password");
                return;
            }
            
            // Get user details
            var user = authService.getUserByUsername(username);
            
            if (user == null) {
                errorLabel.setText("User not found");
                return;
            }
            
            // Navigate based on role
            if ("ORGANIZER".equals(user.getRole())) {
                navigateToView("organizer_main_view.fxml", "Organizer Dashboard");
            } else {
                navigateToView("customer_main_view.fxml", "Customer Dashboard");
            }
            
        } catch (IOException e) {
            errorLabel.setText("Navigation error: " + e.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Login failed: " + e.getMessage());
        }
    }

    @FXML
    public void handleRegisterLink(ActionEvent event) {
        try {
            navigateToView("register_view.fxml", "Register");
        } catch (IOException e) {
            errorLabel.setText("Navigation error: " + e.getMessage());
        }
    }
    
    private void navigateToView(String fxmlFile, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
        Parent root = loader.load();
        
        Stage stage = (Stage) loginButton.getScene().getWindow();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }
}
