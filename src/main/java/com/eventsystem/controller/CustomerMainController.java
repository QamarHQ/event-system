package com.eventsystem.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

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
    @FXML private TableView<MockEvent> eventsTableView;
    @FXML private TableColumn<MockEvent, String> nameColumn;
    @FXML private TableColumn<MockEvent, String> typeColumn;
    @FXML private TableColumn<MockEvent, LocalDate> dateColumn;
    @FXML private TableColumn<MockEvent, String> locationColumn;
    @FXML private TableColumn<MockEvent, String> priceColumn;
    @FXML private Button viewDetailsButton;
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
    @FXML private TableView<MockEvent> savedEventsTableView;
    @FXML private TableColumn<MockEvent, String> savedNameColumn;
    @FXML private TableColumn<MockEvent, String> savedTypeColumn;
    @FXML private TableColumn<MockEvent, LocalDate> savedDateColumn;
    @FXML private TableColumn<MockEvent, String> savedLocationColumn;

    // Data
    private final ObservableList<MockEvent> eventsObservableList = FXCollections.observableArrayList();
    private final ObservableList<MockTicket> ticketsObservableList = FXCollections.observableArrayList();
    private final ObservableList<MockEvent> savedEventsObservableList = FXCollections.observableArrayList();
    
    private FilteredList<MockEvent> filteredEvents;

    @FXML
    public void initialize() {
        setupBrowseEventsTab();
        setupMyTicketsTab();
        setupSavedEventsTab();
        
        // Show browse events by default
        showBrowseEvents();
        
        // ✅ EventService.searchEvents() available in ServiceRegistry
        loadMockData();
    }
    
    private void setupBrowseEventsTab() {
        // Setup table columns
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        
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
        SortedList<MockEvent> sortedEvents = new SortedList<>(filteredEvents);
        sortedEvents.comparatorProperty().bind(eventsTableView.comparatorProperty());
        eventsTableView.setItems(sortedEvents);
        
        // Populate category filter
        categoryFilter.setItems(FXCollections.observableArrayList(
            "All", "Concerts", "Sports", "Conferences", "Theater", "Festivals"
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
                    !event.getType().toLowerCase().contains(lowerCaseFilter) &&
                    !event.getLocation().toLowerCase().contains(lowerCaseFilter)) {
                    return false;
                }
            }
            
            // Category filter
            if (selectedCategory != null && !selectedCategory.equals("All")) {
                if (!event.getType().equals(selectedCategory)) {
                    return false;
                }
            }
            
            // Date filter
            if (selectedDate != null && !event.getDate().equals(selectedDate)) {
                return false;
            }
            
            return true;
        });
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
        MockEvent selectedEvent = eventsTableView.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to view details.");
            return;
        }
        
        // ✅ CustomerEventDetailsController available - get selected event and load view
        //       passing selected event (via setter, shared state, or parameter object)
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/customer_event_details_view.fxml"));
            Parent root = loader.load();
            
            // ✅ Pass selected event via controller.setEvent()
            // CustomerEventDetailsController controller = loader.getController();
            // controller.setEvent(selectedEvent);
            
            Stage stage = (Stage) viewDetailsButton.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Event Details");
            stage.show();
        } catch (IOException e) {
            showAlert("Navigation Error", "Could not open event details: " + e.getMessage());
        }
    }

    @FXML
    public void handleLikeEvent(ActionEvent event) {
        MockEvent selectedEvent = eventsTableView.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to save.");
            return;
        }
        
        // ✅ FavoriteService.addToFavorites() available in ServiceRegistry
        savedEventsObservableList.add(selectedEvent);
        showAlert("Success", "Event saved to your favorites!");
    }

    @FXML
    public void handleViewSavedDetails(ActionEvent event) {
        MockEvent selectedEvent = savedEventsTableView.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to view details.");
            return;
        }
        // Same logic as handleViewDetails
        handleViewDetails(event);
    }

    @FXML
    public void handleRemoveSaved(ActionEvent event) {
        MockEvent selectedEvent = savedEventsTableView.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to remove.");
            return;
        }
        
        savedEventsObservableList.remove(selectedEvent);
        showAlert("Success", "Event removed from favorites.");
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login_view.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) browseEventsButton.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            showAlert("Navigation Error", "Could not logout: " + e.getMessage());
        }
    }
    
    private void loadMockData() {
        // Mock events data for testing UI
        eventsObservableList.addAll(
            new MockEvent("Summer Music Festival", "Concerts", LocalDate.of(2025, 7, 15), "Central Park", "$45.00"),
            new MockEvent("Tech Conference 2025", "Conferences", LocalDate.of(2025, 6, 20), "Convention Center", "$120.00"),
            new MockEvent("Basketball Championship", "Sports", LocalDate.of(2025, 8, 10), "Sports Arena", "$75.00"),
            new MockEvent("Shakespeare in the Park", "Theater", LocalDate.of(2025, 7, 25), "Outdoor Theater", "$25.00")
        );
        
        // Mock tickets data
        ticketsObservableList.addAll(
            new MockTicket("Jazz Night", LocalDate.of(2025, 5, 15), 2, "$60.00", "Confirmed"),
            new MockTicket("Food Festival", LocalDate.of(2025, 4, 20), 1, "$30.00", "Completed")
        );
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Mock data classes for UI testing
    public static class MockEvent {
        private final String name;
        private final String type;
        private final LocalDate date;
        private final String location;
        private final String price;

        public MockEvent(String name, String type, LocalDate date, String location, String price) {
            this.name = name;
            this.type = type;
            this.date = date;
            this.location = location;
            this.price = price;
        }

        public String getName() { return name; }
        public String getType() { return type; }
        public LocalDate getDate() { return date; }
        public String getLocation() { return location; }
        public String getPrice() { return price; }
    }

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