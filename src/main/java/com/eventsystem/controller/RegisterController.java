package com.eventsystem.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for register_view.fxml
 * Handles user registration with role selection
 */
public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button registerButton;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        // Populate role dropdown
        roleComboBox.setItems(FXCollections.observableArrayList("Customer", "Organizer"));
        roleComboBox.setValue("Customer"); // Default selection
        
        // Clear error label
        errorLabel.setText("");
    }

    @FXML
    public void handleRegisterButtonAction(ActionEvent event) {
        // Clear previous errors
        errorLabel.setText("");
        
        // Get form values
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String selectedRole = roleComboBox.getValue();
        
        // ✅ Validation implemented in validateFields()
        if (!validateFields(username, email, password, confirmPassword, selectedRole)) {
            return;
        }
        
        // ✅ AuthService.registerUser() available in DefaultAuthService
        // Integration needed: Call authService.registerUser(username, email, password, role) and handle result
        // On success: Navigate back to login_view
        
        // TEMPORARY: Show success message and navigate back
        try {
            // Simulate registration success
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registration Successful");
            alert.setHeaderText(null);
            alert.setContentText("Account created successfully! Please log in with your credentials.");
            alert.showAndWait();
            
            handleBackToLogin(event);
        } catch (Exception e) {
            errorLabel.setText("Registration failed: " + e.getMessage());
        }
    }

    @FXML
    public void handleBackToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login_view.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) registerButton.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
            
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            errorLabel.setText("Navigation error: " + e.getMessage());
        }
    }
    
    private boolean validateFields(String username, String email, String password, 
                                 String confirmPassword, String selectedRole) {
        if (username.isEmpty()) {
            errorLabel.setText("Username is required");
            return false;
        }
        
        if (email.isEmpty() || !email.contains("@")) {
            errorLabel.setText("Valid email is required");
            return false;
        }
        
        if (password.isEmpty()) {
            errorLabel.setText("Password is required");
            return false;
        }
        
        if (password.length() < 6) {
            errorLabel.setText("Password must be at least 6 characters");
            return false;
        }
        
        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Passwords do not match");
            return false;
        }
        
        if (selectedRole == null || selectedRole.isEmpty()) {
            errorLabel.setText("Please select a role");
            return false;
        }
        
        return true;
    }
}