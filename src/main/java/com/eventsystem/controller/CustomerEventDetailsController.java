package com.eventsystem.controller;

import com.eventsystem.model.Event;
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
import java.io.InputStream;
import java.util.Properties;

/**
 * Controller for customer_event_details_view.fxml
 * Displays detailed event information with ticket purchasing
 */
public class CustomerEventDetailsController {

    // Event details display - matching FXML fields
    @FXML private Label eventTitleLabel;
    @FXML private Label eventTypeLabel;
    @FXML private Label eventNameLabel;
    @FXML private Label eventDateLabel;
    @FXML private Label eventLocationLabel;
    @FXML private Label eventDescriptionLabel;
    @FXML private Label organizerLabel;
    @FXML private TextArea descriptionArea;
    @FXML private ImageView eventImageView;
    @FXML private Label remainingCapacityLabel;
    @FXML private Label statusLabel;
    
    // Map WebView
    @FXML private WebView mapWebView;
    
    // Ticket types table
    @FXML private TableView<MockTicketType> ticketTypesTableView;
    @FXML private TableColumn<MockTicketType, String> typeNameColumn;
    @FXML private TableColumn<MockTicketType, String> typePriceColumn;
    @FXML private TableColumn<MockTicketType, String> availabilityColumn;
    
    // Purchase controls
    @FXML private ComboBox<MockTicketType> ticketTypeComboBox;
    @FXML private Spinner<Integer> quantitySpinner;
    @FXML private Label totalPriceLabel;
    @FXML private Button purchaseButton;
    @FXML private Button backButton;

    private final ObservableList<MockTicketType> ticketTypesObservableList = FXCollections.observableArrayList();
    
    private Event currentEventData;

    @FXML
    public void initialize() {
        setupTicketTypesTable();
        setupPurchaseControls();
        loadMockEventData();
        loadMockTicketTypes();
    }
    
    private void setupTicketTypesTable() {
        // Only setup if table exists in FXML
        if (ticketTypesTableView != null && typeNameColumn != null) {
            typeNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
            typePriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
            availabilityColumn.setCellValueFactory(new PropertyValueFactory<>("availability"));
            
            ticketTypesTableView.setItems(ticketTypesObservableList);
        }
    }
    
    private void setupPurchaseControls() {
        // Setup quantity spinner
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
        
        // Bind ticket type combo to table data
        ticketTypeComboBox.setItems(ticketTypesObservableList);
        
        // Listen for quantity and ticket type changes to update total price
        quantitySpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalPrice());
        ticketTypeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalPrice());
    }
    
    private void updateTotalPrice() {
        MockTicketType selectedType = ticketTypeComboBox.getSelectionModel().getSelectedItem();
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
        if (eventNameLabel != null) {
            eventNameLabel.setText("Summer Music Festival");
        }
        if (eventDateLabel != null) {
            eventDateLabel.setText("July 15, 2025 - 6:00 PM");
        }
        if (eventLocationLabel != null) {
            eventLocationLabel.setText("Central Park, New York");
        }
        if (organizerLabel != null) {
            organizerLabel.setText("NYC Events Co.");
        }
        if (descriptionArea != null) {
            descriptionArea.setText(
                "Join us for an unforgettable evening of live music featuring top artists " +
                "from around the world. This outdoor festival will showcase multiple genres " +
                "including rock, pop, jazz, and electronic music across three different stages. " +
                "\n\nFood trucks, craft beer, and merchandise will be available throughout the event. " +
                "Gates open at 4:00 PM, first act starts at 6:00 PM."
            );
        }
        
        // Display remaining capacity (mock - replace with actual calculation)
        if (remainingCapacityLabel != null) {
            remainingCapacityLabel.setText("450 tickets remaining");
        }
        
        // Load event image if available (mock - replace with event.getImageUrl())
        loadEventImage(null);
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

    @FXML
    public void handlePurchaseTickets(ActionEvent event) {
        MockTicketType selectedType = ticketTypeComboBox.getSelectionModel().getSelectedItem();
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
            eventNameLabel != null ? eventNameLabel.getText() : eventTitleLabel.getText(),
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
        ticketTypeComboBox.getSelectionModel().clearSelection();
        quantitySpinner.getValueFactory().setValue(1);
        updateTotalPrice();
    }

    @FXML
    public void handleSaveEvent(ActionEvent event) {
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
        // Open Google Maps URL in browser
        if (currentEventData != null && currentEventData.getMapUrl() != null && !currentEventData.getMapUrl().isEmpty()) {
            try {
                String mapUrl = currentEventData.getMapUrl();
                // Open in default browser
                java.awt.Desktop.getDesktop().browse(new java.net.URI(mapUrl));
            } catch (Exception e) {
                showAlert("Error", "Could not open map: " + e.getMessage());
            }
        } else {
            showAlert("Map Unavailable", "No Google Maps link available for this event.");
        }
    }
    
    // Alias methods for FXML compatibility
    @FXML
    public void handlePurchaseAction(ActionEvent event) {
        handlePurchaseTickets(event);
    }
    
    @FXML
    public void handleViewOnMapAction(ActionEvent event) {
        handleOpenMap(event);
    }

    @FXML
    public void handleBack(ActionEvent event) {
        try {
            // Use ViewNavigator to properly navigate back with dependency injection
            com.eventsystem.config.ViewNavigator.navigateToCustomerDashboard();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Could not return to dashboard: " + e.getMessage());
        }
    }
    
    public void setEventData(Event event) {
        this.currentEventData = event;
        loadRealEventData();
    }
    
    private void loadRealEventData() {
        if (currentEventData == null) {
            System.out.println("WARNING: currentEventData is null");
            return;
        }
        
        System.out.println("Loading event data for: " + currentEventData.getName());
        
        // Display event title and type
        if (eventTitleLabel != null) {
            eventTitleLabel.setText(currentEventData.getName() != null ? currentEventData.getName() : "Untitled Event");
        }
        
        if (eventTypeLabel != null) {
            eventTypeLabel.setText(currentEventData.getCategory() != null ? currentEventData.getCategory() : "");
        }
        
        // Display event date
        if (eventDateLabel != null) {
            eventDateLabel.setText(currentEventData.getEventDate() != null ? currentEventData.getEventDate().toString() : "Date TBD");
        }
        
        // Display event location
        if (eventLocationLabel != null) {
            eventLocationLabel.setText(currentEventData.getLocation() != null ? currentEventData.getLocation() : "Location TBD");
        }
        
        // Display event description
        if (eventDescriptionLabel != null) {
            eventDescriptionLabel.setText(currentEventData.getDescription() != null ? currentEventData.getDescription() : "No description available");
        }
        
        // Display capacity info based on ticket types
        if (remainingCapacityLabel != null) {
            if (currentEventData.getTicketTypes() != null && !currentEventData.getTicketTypes().isEmpty()) {
                int totalCapacity = currentEventData.getTicketTypes().stream()
                    .mapToInt(tt -> tt.getCapacity())
                    .sum();
                remainingCapacityLabel.setText(String.valueOf(totalCapacity) + " tickets available");
            } else {
                remainingCapacityLabel.setText("Check ticket types for availability");
            }
        }
        
        // Load ticket types from the real event
        loadRealTicketTypes();
        
        // Load event image if available
        if (eventImageView != null) {
            loadEventImage(null);
        }
        
        System.out.println("Event data loaded successfully");
        
        // Load Google Map
        loadGoogleMap();
    }
    
    private void loadGoogleMap() {
        if (mapWebView == null) {
            return;
        }
        
        try {
            // Load API key from config.properties
            Properties props = new Properties();
            try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
                if (input != null) {
                    props.load(input);
                }
            }
            
            String apiKey = props.getProperty("google.maps.api.key", "YOUR_API_KEY_HERE");
            
            // Get location from current event
            String location = currentEventData != null && currentEventData.getLocation() != null 
                ? currentEventData.getLocation() 
                : "New York, NY";
            
            // Use Google Maps Embed API (simplest approach - no JavaScript needed)
            String mapHtml = String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body, html { margin: 0; padding: 0; height: 100%%; }
                        iframe { border: 0; width: 100%%; height: 100%%; }
                    </style>
                </head>
                <body>
                    <iframe
                        src="https://www.google.com/maps/embed/v1/place?key=%s&q=%s&zoom=15"
                        allowfullscreen>
                    </iframe>
                </body>
                </html>
                """, apiKey, java.net.URLEncoder.encode(location, "UTF-8"));
            
            mapWebView.getEngine().loadContent(mapHtml);
            
        } catch (Exception e) {
            System.err.println("Failed to load map: " + e.getMessage());
            // Load fallback
            String fallback = "<html><body style='text-align:center; padding:50px; font-family:Arial;'>" +
                "<h3>Map Unavailable</h3><p>Add your Google Maps API key to config.properties</p>" +
                "</body></html>";
            mapWebView.getEngine().loadContent(fallback);
        }
    }
    
    private void loadRealTicketTypes() {
        ticketTypesObservableList.clear();
        ticketTypeComboBox.getItems().clear();
        
        if (currentEventData != null && currentEventData.getTicketTypes() != null) {
            for (com.eventsystem.model.TicketType ticketType : currentEventData.getTicketTypes()) {
                String price = String.format("$%.2f", ticketType.getPrice().doubleValue());
                double priceValue = ticketType.getPrice().doubleValue();
                MockTicketType mockTicket = new MockTicketType(
                    ticketType.getName(),
                    price,
                    ticketType.getCapacity() + " available",
                    priceValue
                );
                mockTicket.setRealTicketTypeId(ticketType.getId());
                ticketTypesObservableList.add(mockTicket);
            }
            
            System.out.println("Loaded " + ticketTypesObservableList.size() + " ticket types");
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class MockTicketType {
        private final String name;
        private final String price;
        private final String availability;
        private final double priceValue;
        private long realTicketTypeId;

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
        
        public void setRealTicketTypeId(long id) {
            this.realTicketTypeId = id;
        }
        
        public long getRealTicketTypeId() {
            return realTicketTypeId;
        }
        
        @Override
        public String toString() {
            return name + " - " + price;
        }
    }
}