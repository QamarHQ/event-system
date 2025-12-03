package com.eventsystem.controller;

import com.eventsystem.model.Event;
import com.eventsystem.config.ServiceRegistry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Controller for customer_event_details_view.fxml
 * Displays detailed event information with ticket purchasing
 */
public class CustomerEventDetailsController {

    // Event details display
    @FXML private Label eventNameLabel;
    @FXML private Label eventDateLabel;
    @FXML private Label eventLocationLabel;
    @FXML private Label organizerLabel;
    @FXML private TextArea descriptionArea;
    @FXML private ImageView eventImageView;
    @FXML private Label remainingCapacityLabel;
    
    // Map integration
    @FXML private WebView mapWebView;
    
    // Ticket types table
    @FXML private TableView<MockTicketType> ticketTypesTableView;
    @FXML private TableColumn<MockTicketType, String> typeNameColumn;
    @FXML private TableColumn<MockTicketType, String> typePriceColumn;
    @FXML private TableColumn<MockTicketType, String> availabilityColumn;
    
    // Purchase controls
    @FXML private ComboBox<MockTicketType> ticketTypeCombo;
    @FXML private Spinner<Integer> quantitySpinner;
    @FXML private Label totalPriceLabel;
    @FXML private Button purchaseButton;
    @FXML private Button backButton;

    private final ObservableList<MockTicketType> ticketTypesObservableList = FXCollections.observableArrayList();
    
    // ✅ MockEvent currently used - replace with real Event from ServiceRegistry.eventService()
    private MockEvent currentEvent;

    @FXML
    public void initialize() {
        setupTicketTypesTable();
        setupPurchaseControls();
        loadMockEventData();
        loadMockTicketTypes();
    }
    
    private void setupTicketTypesTable() {
        typeNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        typePriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        availabilityColumn.setCellValueFactory(new PropertyValueFactory<>("availability"));
        
        ticketTypesTableView.setItems(ticketTypesObservableList);
    }
    
    private void setupPurchaseControls() {
        // Setup quantity spinner
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
        
        // Bind ticket type combo to table data
        ticketTypeCombo.setItems(ticketTypesObservableList);
        
        // Listen for quantity and ticket type changes to update total price
        quantitySpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalPrice());
        ticketTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalPrice());
    }
    
    private void updateTotalPrice() {
        MockTicketType selectedType = ticketTypeCombo.getSelectionModel().getSelectedItem();
        int quantity = quantitySpinner.getValue();
        
        if (selectedType != null) {
            double price = selectedType.getPriceValue();
            double total = price * quantity;
            totalPriceLabel.setText(String.format("$%.2f", total));
            purchaseButton.setDisable(false);
        } else {
            totalPriceLabel.setText("$0.00");
            purchaseButton.setDisable(true);
        }
    }
    
    private void loadMockEventData() {
        // ✅ EventService.findById() available in ServiceRegistry - replace mock data
        eventNameLabel.setText("Summer Music Festival");
        eventDateLabel.setText("July 15, 2025 - 6:00 PM");
        eventLocationLabel.setText("Central Park, New York");
        organizerLabel.setText("NYC Events Co.");
        descriptionArea.setText(
            "Join us for an unforgettable evening of live music featuring top artists " +
            "from around the world. This outdoor festival will showcase multiple genres " +
            "including rock, pop, jazz, and electronic music across three different stages. " +
            "\n\nFood trucks, craft beer, and merchandise will be available throughout the event. " +
            "Gates open at 4:00 PM, first act starts at 6:00 PM."
        );
        
        // Display remaining capacity (mock - replace with actual calculation)
        if (remainingCapacityLabel != null) {
            remainingCapacityLabel.setText("450 tickets remaining");
        }
        
        // Load event image if available (mock - replace with event.getImageUrl())
        loadEventImage(null);
        
        // ✅ MapService.loadMapForAddress() available in ServiceRegistry
        loadMapView("Central Park, New York");
    }
    
    private void loadEventImage(String imageUrl) {
        if (eventImageView != null) {
            if (imageUrl != null && !imageUrl.isEmpty()) {
                try {
                    if (Files.exists(Paths.get(imageUrl))) {
                        Image image = new Image(Paths.get(imageUrl).toUri().toString());
                        eventImageView.setImage(image);
                        return;
                    }
                } catch (Exception e) {
                    System.err.println("Failed to load event image: " + e.getMessage());
                }
            }
            // Show placeholder image or hide ImageView if no image available
            eventImageView.setVisible(imageUrl != null && !imageUrl.isEmpty());
        }
    }
    
    private void loadMockTicketTypes() {
        // ✅ Ticket types stored in ticket_types table - query via repository
        ticketTypesObservableList.addAll(
            new MockTicketType("General Admission", "$45.00", "500 Available", 45.0),
            new MockTicketType("VIP Section", "$85.00", "50 Available", 85.0),
            new MockTicketType("Premium Experience", "$120.00", "25 Available", 120.0)
        );
    }
    
    private void loadMapView(String location) {
        // Advanced feature: Google Maps JavaScript API integration
        String mapHtml = String.format("""
            <html>
            <body>
                <div style="text-align: center; padding: 20px; font-family: Arial, sans-serif;">
                    <h3>Event Location</h3>
                    <p>%s</p>
                    <p style="color: #666; font-style: italic;">
                        Map integration will be implemented with Google Maps API
                    </p>
                </div>
            </body>
            </html>
            """, location);
        
        mapWebView.getEngine().loadContent(mapHtml);
    }

    @FXML
    public void handlePurchaseTickets(ActionEvent event) {
        MockTicketType selectedType = ticketTypeCombo.getSelectionModel().getSelectedItem();
        int quantity = quantitySpinner.getValue();
        
        if (selectedType == null) {
            showAlert("Purchase Error", "Please select a ticket type.");
            return;
        }
        
        // Show purchase confirmation dialog
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Purchase");
        confirmDialog.setHeaderText("Ticket Purchase Confirmation");
        confirmDialog.setContentText(String.format(
            "Event: %s\nTicket Type: %s\nQuantity: %d\nTotal: %s\n\nProceed with purchase?",
            eventNameLabel.getText(),
            selectedType.getName(),
            quantity,
            totalPriceLabel.getText()
        ));
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                processPurchase(selectedType, quantity);
            }
        });
    }
    
    private void processPurchase(MockTicketType ticketType, int quantity) {
        // ✅ PurchaseService.createPurchase() available in ServiceRegistry
        
        // Show success dialog
        Alert successDialog = new Alert(Alert.AlertType.INFORMATION);
        successDialog.setTitle("Purchase Successful");
        successDialog.setHeaderText("Tickets Purchased!");
        successDialog.setContentText(String.format(
            "You have successfully purchased %d x %s tickets.\n" +
            "Confirmation email will be sent to your registered email address.",
            quantity, ticketType.getName()
        ));
        
        successDialog.showAndWait();
        
        // Reset purchase form
        ticketTypeCombo.getSelectionModel().clearSelection();
        quantitySpinner.getValueFactory().setValue(1);
        updateTotalPrice();
    }

    @FXML
    public void handleSaveEvent(ActionEvent event) {
        // ✅ FavoriteService implementation available in ServiceRegistry
        // Note: This controller currently uses MockEvent. To integrate with database:
        // 1. Replace MockEvent with real Event model
        // 2. Load event from EventService
        // 3. Call: favoriteService.addToFavorites(SessionManager.getCurrentUser(), realEvent)
        showAlert("Success", "Event saved to your favorites!");
    }

    @FXML
    public void handleShareEvent(ActionEvent event) {
        // Create shareable link or show share options
        Alert shareDialog = new Alert(Alert.AlertType.INFORMATION);
        shareDialog.setTitle("Share Event");
        shareDialog.setHeaderText("Share this event");
        shareDialog.setContentText(
            "Event Link: https://eventsystem.com/events/summer-music-festival\n\n" +
            "You can copy this link to share with friends!"
        );
        shareDialog.showAndWait();
    }

    @FXML
    public void handleOpenMap(ActionEvent event) {
        try {
            // ✅ MapViewController available - load with event location
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/maps_view.fxml"));
            Parent root = loader.load();
            
            // ✅ Pass event.getLocation() to MapViewController
            // MapController controller = loader.getController();
            // controller.setLocation(currentEvent.getLocation());
            
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Event Location");
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert("Navigation Error", "Could not open map: " + e.getMessage());
        }
    }

    @FXML
    public void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/customer_main_view.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) backButton.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Event System - Customer Dashboard");
            stage.show();
        } catch (IOException e) {
            showAlert("Navigation Error", "Could not return to dashboard: " + e.getMessage());
        }
    }
    
    // Method to set event data (called by previous controller)
    public void setEvent(MockEvent event) {
        this.currentEvent = event;
        // ✅ Replace mock data loading with EventService.findById()
        loadEventData();
    }
    
    private void loadEventData() {
        if (currentEvent != null) {
            // ✅ Bind real Event model properties to UI labels
            eventNameLabel.setText(currentEvent.getName());
            // Update other fields based on currentEvent
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Mock data classes
    public static class MockEvent {
        private final String name;
        
        public MockEvent(String name) {
            this.name = name;
        }
        
        public String getName() { return name; }
    }

    public static class MockTicketType {
        private final String name;
        private final String price;
        private final String availability;
        private final double priceValue;

        public MockTicketType(String name, String price, String availability, double priceValue) {
            this.name = name;
            this.price = price;
            this.availability = availability;
            this.priceValue = priceValue;
        }

        public String getName() { return name; }
        public String getPrice() { return price; }
        public String getAvailability() { return availability; }
        public double getPriceValue() { return priceValue; }
        
        @Override
        public String toString() {
            return name + " - " + price;
        }
    }
}