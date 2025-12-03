package com.eventsystem.controller;

import com.eventsystem.config.SessionManager;
import com.eventsystem.config.ViewNavigator;
import com.eventsystem.model.Event;
import com.eventsystem.model.Purchase;
import com.eventsystem.model.User;
import com.eventsystem.service.EventService;
import com.eventsystem.service.PurchaseService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Controller for customer_main_view.fxml
 * Handles customer dashboard with tabbed navigation
 */
public class CustomerMainController {

    // Navigation buttons
    @FXML private Button browseEventsButton;
    @FXML private Button myTicketsButton;
    @FXML private Button savedEventsButton;
    
    // Content panes
    @FXML private VBox browseEventsContent;
    @FXML private VBox myTicketsContent;
    @FXML private VBox savedEventsContent;
    
    // Browse Events controls
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private DatePicker dateFilter;
    @FXML private TableView<Event> eventsTableView;
    @FXML private TableColumn<Event, String> nameColumn;
    @FXML private TableColumn<Event, String> typeColumn;
    @FXML private TableColumn<Event, LocalDate> dateColumn;
    @FXML private TableColumn<Event, String> locationColumn;
    @FXML private TableColumn<Event, String> priceColumn;
    @FXML private Button viewDetailsButton;
    @FXML private Button purchaseButton;
    @FXML private Button likeButton;
    
    // My Tickets controls
    @FXML private TextField searchMyTicketsField;
    @FXML private TableView<MockTicket> ticketsTableView;
    @FXML private TableColumn<MockTicket, String> ticketEventColumn;
    @FXML private TableColumn<MockTicket, LocalDate> ticketDateColumn;
    @FXML private TableColumn<MockTicket, Integer> ticketQtyColumn;
    @FXML private TableColumn<MockTicket, String> ticketPriceColumn;
    @FXML private TableColumn<MockTicket, String> ticketStatusColumn;
    
    // Saved Events controls
    @FXML private TableView<Event> savedEventsTableView;
    @FXML private TableColumn<Event, String> savedNameColumn;
    @FXML private TableColumn<Event, String> savedTypeColumn;
    @FXML private TableColumn<Event, LocalDate> savedDateColumn;
    @FXML private TableColumn<Event, String> savedLocationColumn;

    // Data
    private final ObservableList<Event> eventsObservableList = FXCollections.observableArrayList();
    private final ObservableList<MockTicket> ticketsObservableList = FXCollections.observableArrayList();
    private final ObservableList<Event> savedEventsObservableList = FXCollections.observableArrayList();
    
    private FilteredList<Event> filteredEvents;
    
    // Services
    private EventService eventService;
    private PurchaseService purchaseService;
    private boolean isInitialized = false;

    @FXML
    public void initialize() {
        System.out.println("=== CUSTOMER MAIN CONTROLLER INITIALIZE ===");
        setupBrowseEventsTab();
        setupMyTicketsTab();
        setupSavedEventsTab();
        
        // Show browse events by default
        showBrowseEvents();
        
        isInitialized = true;
        
        // Load real events if service is already set
        if (eventService != null) {
            System.out.println("EventService already available, loading events now");
            loadAllEvents();
        } else {
            System.out.println("EventService not yet available, will load when set");
        }
    }
    
    public void setEventService(EventService eventService) {
        System.out.println("=== SET EVENT SERVICE CALLED (CustomerMain) ===");
        this.eventService = eventService;
        System.out.println("EventService set: " + eventService);
        System.out.println("isInitialized: " + isInitialized);
        
        // Load events if initialize has already been called
        if (isInitialized) {
            System.out.println("Dashboard initialized, loading events now");
            loadAllEvents();
        } else {
            System.out.println("Dashboard not yet initialized, will load in initialize()");
        }
    }
    
    public void setPurchaseService(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
        
        // Load user's tickets if initialized
        if (isInitialized) {
            loadMyTickets();
        }
    }
    
    private void setupBrowseEventsTab() {
        // Setup table columns - using Event model properties
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("eventDate"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        priceColumn.setCellValueFactory(cellData -> {
            return new javafx.beans.property.SimpleStringProperty("View Details");
        });
        
        // Setup filtering
        filteredEvents = new FilteredList<>(eventsObservableList, p -> true);
        
        // Real-time filtering
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            updateEventFilter();
        });
        
        categoryFilter.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateEventFilter();
        });
        
        dateFilter.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateEventFilter();
        });
        
        // Bind filtered list to TableView
        SortedList<Event> sortedEvents = new SortedList<>(filteredEvents);
        sortedEvents.comparatorProperty().bind(eventsTableView.comparatorProperty());
        eventsTableView.setItems(sortedEvents);
        
        // Populate category filter
        categoryFilter.setItems(FXCollections.observableArrayList(
            "All", "CONCERT", "SPORTS", "CONFERENCE", "THEATER", "OTHER"
        ));
        categoryFilter.setValue("All");
    }
    
    private void setupMyTicketsTab() {
        ticketEventColumn.setCellValueFactory(new PropertyValueFactory<>("eventName"));
        ticketDateColumn.setCellValueFactory(new PropertyValueFactory<>("eventDate"));
        ticketQtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        ticketPriceColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        ticketStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        ticketsTableView.setItems(ticketsObservableList);
        
        // ✅ PurchaseService via repository.findByUser() available
    }
    
    private void setupSavedEventsTab() {
        savedNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        savedTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        savedDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        savedLocationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        
        savedEventsTableView.setItems(savedEventsObservableList);
    }
    
    private void updateEventFilter() {
        filteredEvents.setPredicate(event -> {
            String searchText = searchField.getText();
            String selectedCategory = categoryFilter.getValue();
            LocalDate selectedDate = dateFilter.getValue();
            
            // Text search
            if (searchText != null && !searchText.isEmpty()) {
                String lowerCaseFilter = searchText.toLowerCase();
                if (!event.getName().toLowerCase().contains(lowerCaseFilter) &&
                    !event.getCategory().toLowerCase().contains(lowerCaseFilter) &&
                    !event.getLocation().toLowerCase().contains(lowerCaseFilter)) {
                    return false;
                }
            }
            
            // Category filter
            if (selectedCategory != null && !selectedCategory.equals("All")) {
                if (!event.getCategory().equals(selectedCategory)) {
                    return false;
                }
            }
            
            // Date filter
            if (selectedDate != null && !event.getEventDate().equals(selectedDate)) {
                return false;
            }
            
            return true;
        });
    }
    
    private void loadAllEvents() {
        System.out.println("=== LOAD ALL EVENTS CALLED (CustomerMain) ===");
        if (eventService == null) {
            System.out.println("ERROR: EventService is NULL!");
            return;
        }
        System.out.println("EventService OK: " + eventService);
        
        try {
            System.out.println("Calling eventService.getAllEvents()");
            List<Event> result = eventService.getAllEvents();
            System.out.println("Got " + result.size() + " events from service");
            
            if (result.size() > 0) {
                System.out.println("First event: " + result.get(0).getName());
            }
            
            eventsObservableList.setAll(result);
            System.out.println("Events list size after setAll: " + eventsObservableList.size());
            System.out.println("TableView items size: " + eventsTableView.getItems().size());
        } catch (Exception ex) {
            System.out.println("ERROR loading events: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void loadMyTickets() {
        System.out.println("=== LOAD MY TICKETS CALLED ===");
        if (purchaseService == null) {
            System.out.println("ERROR: PurchaseService is NULL!");
            return;
        }
        
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            System.out.println("ERROR: No current user in session!");
            return;
        }
        
        try {
            List<Purchase> purchases = purchaseService.getPurchasesForUser(currentUser.getId());
            System.out.println("Got " + purchases.size() + " purchases for user " + currentUser.getId());
            
            // Convert to MockTicket for display (temporary until we update the table)
            ticketsObservableList.clear();
            for (Purchase purchase : purchases) {
                MockTicket ticket = new MockTicket(
                    purchase.getEventName(),
                    purchase.getPurchasedAt().toLocalDate(),
                    purchase.getQuantity(),
                    "$" + purchase.getTotalAmount(),
                    purchase.getStatus()
                );
                ticketsObservableList.add(ticket);
            }
        } catch (Exception ex) {
            System.out.println("ERROR loading tickets: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // Navigation methods
    @FXML
    public void handleBrowseEvents(ActionEvent event) {
        showBrowseEvents();
    }

    @FXML
    public void handleMyTickets(ActionEvent event) {
        showMyTickets();
        // ✅ PurchaseService.findByUser() available for refresh
    }

    @FXML
    public void handleSavedEvents(ActionEvent event) {
        showSavedEvents();
        // ✅ FavoriteService.getFavoriteEvents() available for refresh
    }
    
    private void showBrowseEvents() {
        browseEventsContent.setVisible(true);
        myTicketsContent.setVisible(false);
        savedEventsContent.setVisible(false);
        updateButtonStyles(browseEventsButton);
    }
    
    private void showMyTickets() {
        browseEventsContent.setVisible(false);
        myTicketsContent.setVisible(true);
        savedEventsContent.setVisible(false);
        updateButtonStyles(myTicketsButton);
    }
    
    private void showSavedEvents() {
        browseEventsContent.setVisible(false);
        myTicketsContent.setVisible(false);
        savedEventsContent.setVisible(true);
        updateButtonStyles(savedEventsButton);
    }
    
    private void updateButtonStyles(Button activeButton) {
        // Reset all buttons
        browseEventsButton.getStyleClass().removeAll("selected");
        myTicketsButton.getStyleClass().removeAll("selected");
        savedEventsButton.getStyleClass().removeAll("selected");
        
        // Set active button
        activeButton.getStyleClass().add("selected");
    }

    @FXML
    public void handleClearFilters(ActionEvent event) {
        searchField.clear();
        categoryFilter.setValue("All");
        dateFilter.setValue(null);
    }

    @FXML
    public void handleViewDetails(ActionEvent event) {
        System.out.println("=== VIEW DETAILS CLICKED ===");
        Event selectedEvent = eventsTableView.getSelectionModel().getSelectedItem();
        System.out.println("Selected event: " + selectedEvent);
        
        if (selectedEvent == null) {
            System.out.println("No event selected");
            showAlert("No Selection", "Please select an event to view details.");
            return;
        }
        
        System.out.println("Event name: " + selectedEvent.getName());
        System.out.println("Loading FXML: /fxml/customer_event_details_view.fxml");
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/customer_event_details_view.fxml"));
            System.out.println("FXMLLoader created");
            
            Parent root = loader.load();
            System.out.println("FXML loaded successfully");
            
            // Pass selected event to details controller
            CustomerEventDetailsController controller = loader.getController();
            System.out.println("Got controller: " + controller);
            
            controller.setEventData(selectedEvent);
            System.out.println("Event data set on controller");
            
            Stage stage = (Stage) viewDetailsButton.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Event Details - " + selectedEvent.getName());
            stage.show();
            System.out.println("View details page displayed");
        } catch (IOException e) {
            System.out.println("ERROR loading FXML: " + e.getMessage());
            e.printStackTrace();
            showAlert("Navigation Error", "Could not open event details: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
            showAlert("Navigation Error", "Could not open event details: " + e.getMessage());
        }
    }

    @FXML
    public void handleLikeEvent(ActionEvent event) {
        Event selectedEvent = eventsTableView.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to save.");
            return;
        }
        
        // ✅ FavoriteService.addToFavorites() available in ServiceRegistry
        savedEventsObservableList.add(selectedEvent);
        showAlert("Success", "Event saved to your favorites!");
    }
    
    @FXML
    public void handlePurchaseTickets(ActionEvent event) {
        Event selectedEvent = eventsTableView.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to purchase tickets.");
            return;
        }
        
        if (purchaseService == null) {
            showAlert("Service Unavailable", "Purchase service is not available.");
            return;
        }
        
        // Get current user
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            showAlert("Not Logged In", "Please log in to purchase tickets.");
            return;
        }
        
        // Show purchase dialog
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Purchase Tickets");
        dialog.setHeaderText("Purchase tickets for: " + selectedEvent.getName());
        
        // Create form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField quantityField = new TextField();
        quantityField.setPromptText("Number of tickets");
        quantityField.setText("1");
        
        grid.add(new Label("Event:"), 0, 0);
        grid.add(new Label(selectedEvent.getName()), 1, 0);
        grid.add(new Label("Date:"), 0, 1);
        grid.add(new Label(selectedEvent.getEventDate().toString()), 1, 1);
        grid.add(new Label("Location:"), 0, 2);
        grid.add(new Label(selectedEvent.getLocation()), 1, 2);
        grid.add(new Label("Quantity:"), 0, 3);
        grid.add(quantityField, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                int quantity = Integer.parseInt(quantityField.getText());
                if (quantity <= 0) {
                    showAlert("Invalid Quantity", "Please enter a positive number.");
                    return;
                }
                
                // Create purchase (0 VIP tickets, quantity general admission)
                Purchase purchase = purchaseService.createPurchase(currentUser, selectedEvent, quantity, 0);
                
                if (purchase != null) {
                    showAlert("Success", "Successfully purchased " + quantity + " ticket(s)!");
                    // Reload tickets
                    loadMyTickets();
                    // Switch to My Tickets tab
                    showMyTickets();
                } else {
                    showAlert("Purchase Failed", "Could not complete purchase. Please try again.");
                }
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid number for quantity.");
            } catch (Exception e) {
                showAlert("Error", "An error occurred: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleViewSavedDetails(ActionEvent event) {
        Event selectedEvent = savedEventsTableView.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to view details.");
            return;
        }
        // Same logic as handleViewDetails
        handleViewDetails(event);
    }

    @FXML
    public void handleRemoveSaved(ActionEvent event) {
        Event selectedEvent = savedEventsTableView.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to remove.");
            return;
        }
        
        savedEventsObservableList.remove(selectedEvent);
        showAlert("Success", "Event removed from favorites.");
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        SessionManager.logout();
        ViewNavigator.navigateToLogin();
    }
    
    // Removed loadMockData() - now using real events from database via EventService
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Mock data class for tickets - will be replaced with real Purchase model later
    public static class MockTicket {
        private final String eventName;
        private final LocalDate eventDate;
        private final int quantity;
        private final String totalPrice;
        private final String status;

        public MockTicket(String eventName, LocalDate eventDate, int quantity, String totalPrice, String status) {
            this.eventName = eventName;
            this.eventDate = eventDate;
            this.quantity = quantity;
            this.totalPrice = totalPrice;
            this.status = status;
        }

        public String getEventName() { return eventName; }
        public LocalDate getEventDate() { return eventDate; }
        public int getQuantity() { return quantity; }
        public String getTotalPrice() { return totalPrice; }
        public String getStatus() { return status; }
    }
}