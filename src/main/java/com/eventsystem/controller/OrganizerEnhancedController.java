package com.eventsystem.controller;

import com.eventsystem.config.SessionManager;
import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;
import com.eventsystem.model.User;
import com.eventsystem.service.AnalyticsService;
import com.eventsystem.service.EventService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Enhanced Organizer Dashboard Controller - Working version
 */
public class OrganizerEnhancedController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(OrganizerEnhancedController.class);
    
    // Main tabs
    @FXML private TabPane dashboardTabPane;
    @FXML private Tab eventsTab;
    @FXML private Tab analyticsTab;
    @FXML private Tab managementTab;
    
    // Events tab components
    @FXML private TableView<Event> eventsTable;
    @FXML private TableColumn<Event, String> eventNameColumn;
    @FXML private TableColumn<Event, String> eventCategoryColumn;
    @FXML private TableColumn<Event, LocalDate> eventDateColumn;
    @FXML private TableColumn<Event, String> eventLocationColumn;
    @FXML private TextField eventSearchField;
    
    // Analytics tab components
    @FXML private PieChart salesPieChart;
    @FXML private BarChart<String, Number> ticketTypesBarChart;
    @FXML private Label totalRevenueLabel;
    @FXML private Label totalTicketsSoldLabel;
    @FXML private Label totalEventsLabel;
    
    // Management tab - Event form
    @FXML private TextField eventNameField;
    @FXML private ComboBox<String> eventCategoryCombo;
    @FXML private DatePicker eventDatePicker;
    @FXML private TextField eventLocationField;
    @FXML private TextArea eventDescriptionArea;
    
    // Ticket type fields
    @FXML private TextField generalTicketNameField;
    @FXML private TextField generalPriceField;
    @FXML private TextField generalCapacityField;
    @FXML private TextField vipTicketNameField;
    @FXML private TextField vipPriceField;
    @FXML private TextField vipCapacityField;
    
    @FXML private Button saveEventButton;
    @FXML private Button deleteEventButton;
    @FXML private Button newEventButton;
    
    // Services
    private EventService eventService;
    private AnalyticsService analyticsService;
    // Future: SessionManager and ViewNavigator for navigation features
    // private SessionManager sessionManager;
    // private ViewNavigator viewNavigator;
    
    // Data
    private ObservableList<Event> events = FXCollections.observableArrayList();
    private Event selectedEvent;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Initializing OrganizerEnhancedController");
        
        setupEventTable();
        setupEventForm();
        setupAnalyticsCharts();
        
        // Load initial data
        loadEvents();
        updateAnalytics();
    }
    
    // Dependency injection methods
    public void setEventService(EventService eventService) {
        this.eventService = eventService;
        logger.info("EventService set: {}", eventService);
    }
    
    public void setAnalyticsService(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
        logger.info("AnalyticsService set: {}", analyticsService);
        // Update analytics when service is available and FXML is loaded
        if (analyticsService != null && salesPieChart != null) {
            updateAnalytics();
        }
    }
    
    private void setupEventTable() {
        eventNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        eventCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        eventDateColumn.setCellValueFactory(new PropertyValueFactory<>("eventDate"));
        eventLocationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        
        eventsTable.setItems(events);
        
        // Handle row selection
        eventsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedEvent = newSelection;
                populateEventForm(newSelection);
            }
        });
    }
    
    private void setupEventForm() {
        // Event categories
        eventCategoryCombo.setItems(FXCollections.observableArrayList(
            "CONCERT", "CONFERENCE", "FESTIVAL", "SPORTS", "OTHER"
        ));
        
        // Set default ticket type names
        generalTicketNameField.setText("General Admission");
        vipTicketNameField.setText("VIP");
    }
    
    private void setupAnalyticsCharts() {
        salesPieChart.setTitle("Event Capacity Overview");
        ticketTypesBarChart.setTitle("Sales by Ticket Type");
    }
    
    private void loadEvents() {
        if (eventService != null) {
            try {
                // Get current user (organizer)
                User currentUser = SessionManager.getCurrentUser();
                if (currentUser != null) {
                    List<Event> organizerEvents = eventService.getEventsForOrganizer(currentUser.getId());
                    events.clear();
                    events.addAll(organizerEvents);
                    logger.info("Loaded {} events for organizer {}", events.size(), currentUser.getUsername());
                } else {
                    logger.warn("No current user found in session");
                    loadMockEvents(); // Fallback to mock data
                }
            } catch (Exception e) {
                logger.error("Error loading events from service", e);
                loadMockEvents(); // Fallback to mock data
            }
        } else {
            logger.warn("EventService not available, using mock data");
            loadMockEvents();
        }
    }
    
    private void loadMockEvents() {
        // Create mock events for testing
        Event event1 = new Event();
        event1.setId(1);
        event1.setName("Summer Music Festival");
        event1.setCategory("FESTIVAL");
        event1.setDescription("A great music festival");
        event1.setLocation("Central Park");
        event1.setEventDate(LocalDate.of(2024, 7, 15));
        
        TicketType general1 = new TicketType("General Admission", new BigDecimal("99.99"), 500);
        TicketType vip1 = new TicketType("VIP", new BigDecimal("299.99"), 100);
        event1.getTicketTypes().add(general1);
        event1.getTicketTypes().add(vip1);
        
        Event event2 = new Event();
        event2.setId(2);
        event2.setName("Tech Conference 2024");
        event2.setCategory("CONFERENCE");
        event2.setDescription("Annual technology conference");
        event2.setLocation("Convention Center");
        event2.setEventDate(LocalDate.of(2024, 9, 20));
        
        TicketType standard2 = new TicketType("Standard Pass", new BigDecimal("299.99"), 200);
        TicketType premium2 = new TicketType("Premium Pass", new BigDecimal("599.99"), 50);
        event2.getTicketTypes().add(standard2);
        event2.getTicketTypes().add(premium2);
        
        events.addAll(event1, event2);
    }
    
    private void updateAnalytics() {
        if (analyticsService != null) {
            // TODO: Use analyticsService for real data
            // analyticsService.loadSalesSummary(eventId);
        }
        updatePieChart();
        updateBarChart();
        updateSummaryLabels();
    }
    
    private void updatePieChart() {
        if (salesPieChart == null) {
            logger.warn("salesPieChart is null, skipping update");
            return;
        }
        
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        
        for (Event event : events) {
            int totalCapacity = event.getTicketTypes().stream().mapToInt(TicketType::getCapacity).sum();
            int soldTickets = (int) (totalCapacity * 0.7); // Mock 70% sold
            int remainingTickets = totalCapacity - soldTickets;
            
            pieData.add(new PieChart.Data(event.getName() + " - Sold", soldTickets));
            pieData.add(new PieChart.Data(event.getName() + " - Available", remainingTickets));
        }
        
        salesPieChart.setData(pieData);
    }
    
    private void updateBarChart() {
        if (ticketTypesBarChart == null) {
            logger.warn("ticketTypesBarChart is null, skipping update");
            return;
        }
        
        ticketTypesBarChart.getData().clear();
        
        for (Event event : events) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(event.getName());
            
            for (TicketType ticketType : event.getTicketTypes()) {
                int mockSales = (int) (ticketType.getCapacity() * 0.7); // Mock 70% sold
                series.getData().add(new XYChart.Data<>(ticketType.getName(), mockSales));
            }
            
            ticketTypesBarChart.getData().add(series);
        }
    }
    
    private void updateSummaryLabels() {
        int totalEvents = events.size();
        
        int totalTicketsSold = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        
        for (Event event : events) {
            for (TicketType ticketType : event.getTicketTypes()) {
                int soldCount = (int) (ticketType.getCapacity() * 0.7); // Mock 70% sold
                totalTicketsSold += soldCount;
                totalRevenue = totalRevenue.add(ticketType.getPrice().multiply(new BigDecimal(soldCount)));
            }
        }
        
        totalEventsLabel.setText(String.valueOf(totalEvents));
        totalTicketsSoldLabel.setText(String.valueOf(totalTicketsSold));
        totalRevenueLabel.setText("$" + totalRevenue.toString());
    }
    
    private void populateEventForm(Event event) {
        selectedEvent = event;
        if (event == null) return;
        
        eventNameField.setText(event.getName());
        eventCategoryCombo.setValue(event.getCategory());
        eventDatePicker.setValue(event.getEventDate());
        eventLocationField.setText(event.getLocation());
        eventDescriptionArea.setText(event.getDescription());
        
        // Populate ticket type fields
        List<TicketType> ticketTypes = event.getTicketTypes();
        if (ticketTypes.size() > 0) {
            TicketType first = ticketTypes.get(0);
            generalTicketNameField.setText(first.getName());
            generalPriceField.setText(first.getPrice().toString());
            generalCapacityField.setText(String.valueOf(first.getCapacity()));
        }
        
        if (ticketTypes.size() > 1) {
            TicketType second = ticketTypes.get(1);
            vipTicketNameField.setText(second.getName());
            vipPriceField.setText(second.getPrice().toString());
            vipCapacityField.setText(String.valueOf(second.getCapacity()));
        }
    }
    
    @FXML
    private void handleSearchEvents(ActionEvent event) {
        String searchTerm = eventSearchField.getText();
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            // TODO: Implement search functionality
            showAlert("Search functionality will be implemented with backend integration");
        } else {
            loadEvents(); // Reload all events
        }
    }
    
    @FXML
    private void handleSaveEvent(ActionEvent event) {
        try {
            // TODO: Implement proper event saving
            String name = eventNameField.getText();
            String category = eventCategoryCombo.getValue();
            LocalDate date = eventDatePicker.getValue();
            String location = eventLocationField.getText();
            String description = eventDescriptionArea.getText();
            
            if (name == null || name.trim().isEmpty()) {
                showAlert("Please enter an event name");
                return;
            }
            
            // Create or update event object for future implementation
            Event eventToSave;
            if (selectedEvent != null) {
                // Update existing event
                eventToSave = selectedEvent;
                logger.info("Updating existing event: {}", selectedEvent.getName());
            } else {
                // Create new event
                eventToSave = new Event();
                logger.info("Creating new event");
            }
            
            eventToSave.setName(name);
            eventToSave.setCategory(category);
            eventToSave.setEventDate(date);
            eventToSave.setLocation(location);
            eventToSave.setDescription(description);
            
            // For now, just show success message
            showAlert("Event would be saved: " + eventToSave.toString() + " (Mock - backend integration needed)");
            logger.info("Event save requested: {}", name);
            
        } catch (Exception e) {
            logger.error("Error saving event", e);
            showAlert("Error saving event: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleNewEvent(ActionEvent event) {
        selectedEvent = null;
        clearEventForm();
    }
    
    @FXML
    private void handleDeleteEvent(ActionEvent event) {
        Event selected = eventsTable.getSelectionModel().getSelectedItem();
        if (selected != null && selected == selectedEvent) {
            // TODO: Implement confirmation dialog and deletion
            showAlert("Event deletion will be implemented with backend integration");
            logger.info("Event deletion requested: {}", selected.getName());
        } else if (selectedEvent != null) {
            showAlert("Event deletion will be implemented with backend integration");
            logger.info("Event deletion requested: {}", selectedEvent.getName());
        }
    }
    
    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            // TODO: Clear session
            logger.info("Logout requested");
            showAlert("Logout functionality will be implemented");
            
        } catch (Exception e) {
            logger.error("Error during logout", e);
        }
    }
    
    private void clearEventForm() {
        eventNameField.clear();
        eventCategoryCombo.setValue(null);
        eventDatePicker.setValue(null);
        eventLocationField.clear();
        eventDescriptionArea.clear();
        
        generalTicketNameField.setText("General Admission");
        generalPriceField.clear();
        generalCapacityField.clear();
        vipTicketNameField.setText("VIP");
        vipPriceField.clear();
        vipCapacityField.clear();
        
        selectedEvent = null;
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}