package com.eventsystem.controller;

import com.eventsystem.config.SessionManager;
import com.eventsystem.config.ViewNavigator;
import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;
import com.eventsystem.model.Event;
import com.eventsystem.service.AnalyticsService;
import com.eventsystem.service.EventService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Organizer dashboard with analytics overview.
 */
public class OrganizerDashboardController {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrganizerDashboardController.class);

    @FXML
    private TextField eventFilterField;

    @FXML
    private TableView<Event> eventsTable;

    @FXML
    private TableColumn<Event, String> eventNameColumn;

    @FXML
    private TableColumn<Event, String> categoryColumn;

    @FXML
    private TableColumn<Event, String> dateColumn;

    @FXML
    private Label ticketsSoldLabel;

    @FXML
    private Label ticketsRemainingLabel;

    @FXML
    private Label revenueLabel;

    @FXML
    private PieChart ticketInventoryChart;

    @FXML
    private BarChart<String, Number> ticketTypeChart;

    @FXML
    private TableView<TransactionRecord> transactionTable;

    private final ObservableList<Event> events = FXCollections.observableArrayList();

    private final ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

    private final ObservableList<TransactionRecord> transactions = FXCollections.observableArrayList();

    private EventService eventService;
    private AnalyticsService analyticsService;
    private boolean isInitialized = false;

    public void initialize() {
        System.out.println("=== ORGANIZER DASHBOARD INITIALIZE ===");
        
        // Configure table columns
        eventNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("eventDate"));
        System.out.println("Table columns configured");
        
        // Set placeholder for empty table
        eventsTable.setPlaceholder(new javafx.scene.control.Label("No events found. Click 'Add' to create an event."));
        
        eventsTable.setItems(events);
        ticketInventoryChart.setData(pieChartData);
        transactionTable.setItems(transactions);
        System.out.println("Table items bound to observable lists");
        
        isInitialized = true;
        System.out.println("Initialize complete, isInitialized = true");
        
        // Load events if service is already set
        if (eventService != null) {
            System.out.println("EventService already available, loading events now");
            loadEvents();
        } else {
            System.out.println("EventService not yet available, will load when set");
        }
    }

    public void setEventService(EventService eventService) {
        System.out.println("=== SET EVENT SERVICE CALLED ===");
        this.eventService = eventService;
        System.out.println("EventService set: " + eventService);
        System.out.println("isInitialized: " + isInitialized);
        
        // Load events if initialize has already been called
        if (isInitialized) {
            System.out.println("Dashboard initialized, loading events now");
            loadEvents();
        } else {
            System.out.println("Dashboard not yet initialized, will load in initialize()");
        }
    }

    public void setAnalyticsService(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @FXML
    public void onAddEvent() {
        ViewNavigator.navigateToEventForm();
    }

    @FXML
    public void onEditEvent() {
        Event selectedEvent = eventsTable.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to edit.");
            return;
        }
        
        System.out.println("Editing event: " + selectedEvent.getName());
        ViewNavigator.navigateToEventFormWithEvent(selectedEvent);
    }

    @FXML
    public void onDeleteEvent() {
        Event selectedEvent = eventsTable.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("No Selection", "Please select an event to delete.");
            return;
        }
        
        // Show confirmation dialog
        javafx.scene.control.Alert confirmAlert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Event");
        confirmAlert.setContentText("Are you sure you want to delete '" + selectedEvent.getName() + "'? This action cannot be undone.");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.OK) {
                try {
                    eventService.deleteEvent(selectedEvent.getId());
                    System.out.println("Event deleted: " + selectedEvent.getName());
                    loadEvents(); // Refresh the list
                    showAlert("Success", "Event deleted successfully.");
                } catch (Exception e) {
                    System.err.println("Error deleting event: " + e.getMessage());
                    e.printStackTrace();
                    showAlert("Error", "Failed to delete event: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    public void onRefresh() {
        loadEvents();
    }

    @FXML
    public void onEventSelectionChanged() {
        Event selected = eventsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            loadAnalytics(selected.getId());
        }
    }

    private void loadEvents() {
        System.out.println("=== LOAD EVENTS CALLED ===");
        if (eventService == null) {
            System.out.println("ERROR: EventService is NULL!");
            LOGGER.warn("EventService not injected");
            return;
        }
        System.out.println("EventService OK: " + eventService);
        
        if (SessionManager.getCurrentUser() == null) {
            System.out.println("ERROR: No user logged in!");
            LOGGER.warn("No user logged in");
            return;
        }
        
        try {
            long organizerId = SessionManager.getCurrentUser().getId();
            System.out.println("Current user ID: " + organizerId);
            System.out.println("Calling eventService.getEventsForOrganizer(" + organizerId + ")");
            
            List<Event> result = eventService.getEventsForOrganizer(organizerId);
            System.out.println("Got " + result.size() + " events from service");
            
            if (result.size() > 0) {
                System.out.println("First event: " + result.get(0).getName());
            }
            
            events.setAll(result);
            System.out.println("Events list size after setAll: " + events.size());
            System.out.println("Table items size: " + eventsTable.getItems().size());
            
            LOGGER.info("Loaded {} events for organizer {}", result.size(), organizerId);
        } catch (Exception ex) {
            System.out.println("ERROR loading events: " + ex.getMessage());
            ex.printStackTrace();
            LOGGER.error("Failed to load organizer events", ex);
        }
    }

    private void loadAnalytics(long eventId) {
        if (analyticsService == null) {
            LOGGER.warn("AnalyticsService not injected");
            return;
        }
        try {
            EventSalesSummary summary = analyticsService.loadSalesSummary(eventId);
            ticketsSoldLabel.setText(Integer.toString(summary.ticketsSold()));
            ticketsRemainingLabel.setText(Integer.toString(summary.ticketsRemaining()));
            revenueLabel.setText(summary.revenueTotal().toPlainString());

            pieChartData.setAll(
                new PieChart.Data("Sold", summary.ticketsSold()),
                new PieChart.Data("Remaining", summary.ticketsRemaining())
            );

            ticketTypeChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            List<SalesByTicketType> breakdown = analyticsService.loadTicketTypeBreakdown(eventId);
            breakdown.forEach(item -> series.getData().add(new XYChart.Data<>(item.ticketTypeName(), item.ticketsSold())));
            ticketTypeChart.getData().add(series);

            transactions.setAll(analyticsService.loadRecentTransactions(eventId));
        } catch (Exception ex) {
            LOGGER.error("Unable to load analytics", ex);
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        ViewNavigator.navigateToLogin();
    }

    /**
     * Display an alert dialog to the user.
     */
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
