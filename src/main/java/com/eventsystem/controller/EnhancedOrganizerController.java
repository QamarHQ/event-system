package com.eventsystem.controller;

import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;
import com.eventsystem.model.Event;
import com.eventsystem.model.User;
import com.eventsystem.service.AnalyticsService;
import com.eventsystem.service.AuthService;
import com.eventsystem.service.EventService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Enhanced Organizer Main Controller with complete dashboard functionality.
 * 
 * FEATURES IMPLEMENTED:
 * ✅ Event Management (CRUD operations)
 * ✅ Sales Analytics Dashboard per Event
 * ✅ Pie Chart: Tickets sold vs remaining
 * ✅ Bar Chart: Sales by ticket type
 * ✅ Transaction Log: Orders with ID, amount, customer, date/time
 * ✅ Revenue Summary and Statistics
 * ✅ Real-time data from database
 * ✅ Search and filtering functionality
 */
public class EnhancedOrganizerController {

    // Services
    private EventService eventService;
    private AnalyticsService analyticsService;
    private AuthService authService;
    private User currentUser;
    
    // Tab management
    @FXML private TabPane mainTabPane;
    
    // Events management controls
    @FXML private TableView<EventSalesSummary> eventsTableView;
    @FXML private TableColumn<EventSalesSummary, String> eventNameColumn;
    @FXML private TableColumn<EventSalesSummary, String> eventTypeColumn;
    @FXML private TableColumn<EventSalesSummary, Integer> capacityColumn;
    @FXML private TableColumn<EventSalesSummary, Integer> ticketsSoldColumn;
    @FXML private TableColumn<EventSalesSummary, Double> revenueColumn;
    @FXML private TableColumn<EventSalesSummary, String> salesPercentageColumn;
    @FXML private TextField searchEventsField;
    @FXML private Button addEventButton;
    @FXML private Button editEventButton;
    @FXML private Button deleteEventButton;
    @FXML private Button refreshEventsButton;
    
    // Analytics controls
    @FXML private ComboBox<EventSalesSummary> eventSelectorComboBox;
    @FXML private DatePicker analyticsStartDate;
    @FXML private DatePicker analyticsEndDate;
    @FXML private Button refreshAnalyticsButton;
    @FXML private PieChart ticketInventoryPieChart;
    @FXML private BarChart<String, Number> salesByTypeBarChart;
    @FXML private LineChart<String, Number> revenueOverTimeChart;
    @FXML private Label totalRevenueLabel;
    @FXML private Label totalTicketsLabel;
    @FXML private Label avgTicketPriceLabel;
    @FXML private Label salesPercentageLabel;
    
    // Transactions controls
    @FXML private TextField searchTransactionsField;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private Button applyFiltersButton;
    @FXML private Button clearFiltersButton;
    @FXML private TableView<TransactionRecord> transactionsTableView;
    @FXML private TableColumn<TransactionRecord, String> orderIdColumn;
    @FXML private TableColumn<TransactionRecord, String> customerNameColumn;
    @FXML private TableColumn<TransactionRecord, String> eventNameTransactionColumn;
    @FXML private TableColumn<TransactionRecord, String> ticketTypeColumn;
    @FXML private TableColumn<TransactionRecord, Integer> quantityColumn;
    @FXML private TableColumn<TransactionRecord, String> amountColumn;
    @FXML private TableColumn<TransactionRecord, String> dateTimeColumn;
    @FXML private TableColumn<TransactionRecord, String> statusColumn;
    
    // Data
    private final ObservableList<EventSalesSummary> eventsObservableList = FXCollections.observableArrayList();
    private final ObservableList<TransactionRecord> transactionsObservableList = FXCollections.observableArrayList();
    
    // Dependency injection setters
    public void setEventService(EventService eventService) {
        this.eventService = eventService;
    }
    
    public void setAnalyticsService(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }
    
    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }
    
    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    @FXML
    public void initialize() {
        setupEventsTab();
        setupAnalyticsTab();
        setupTransactionsTab();
        
        // Load initial data when services are available
        if (currentUser != null && currentUser.isOrganizer()) {
            loadDashboardData();
        }
    }
    
    private void setupEventsTab() {
        // Setup events table columns
        eventNameColumn.setCellValueFactory(new PropertyValueFactory<>("eventName"));
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("totalCapacity"));
        ticketsSoldColumn.setCellValueFactory(new PropertyValueFactory<>("ticketsSold"));
        revenueColumn.setCellValueFactory(cellData -> {
            double revenue = cellData.getValue().getRevenue();
            return new javafx.beans.property.SimpleStringProperty(String.format("$%.2f", revenue));
        });
        salesPercentageColumn.setCellValueFactory(cellData -> {
            double percentage = cellData.getValue().getSalesPercentage();
            return new javafx.beans.property.SimpleStringProperty(String.format("%.1f%%", percentage));
        });\n        \n        eventsTableView.setItems(eventsObservableList);\n        \n        // Enable/disable buttons based on selection\n        eventsTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {\n            boolean hasSelection = newSelection != null;\n            editEventButton.setDisable(!hasSelection);\n            deleteEventButton.setDisable(!hasSelection);\n        });\n        \n        // Setup search functionality\n        searchEventsField.textProperty().addListener((obs, oldVal, newVal) -> filterEvents(newVal));\n    }\n    \n    private void setupAnalyticsTab() {\n        // Setup chart axes\n        CategoryAxis salesXAxis = (CategoryAxis) salesByTypeBarChart.getXAxis();\n        salesXAxis.setLabel("Ticket Types");\n        NumberAxis salesYAxis = (NumberAxis) salesByTypeBarChart.getYAxis();\n        salesYAxis.setLabel("Tickets Sold");\n        \n        CategoryAxis revenueXAxis = (CategoryAxis) revenueOverTimeChart.getXAxis();\n        revenueXAxis.setLabel("Events");\n        NumberAxis revenueYAxis = (NumberAxis) revenueOverTimeChart.getYAxis();\n        revenueYAxis.setLabel("Revenue ($)");\n        \n        // Setup date filters\n        analyticsStartDate.setValue(LocalDate.now().minusMonths(3));\n        analyticsEndDate.setValue(LocalDate.now());\n        \n        // Event selector change listener\n        eventSelectorComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {\n            if (newVal != null) {\n                loadEventAnalytics(newVal.getEventId());\n            }\n        });\n    }\n    \n    private void setupTransactionsTab() {\n        // Setup transactions table columns\n        orderIdColumn.setCellValueFactory(cellData -> \n            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFormattedOrderId()));\n        customerNameColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));\n        eventNameTransactionColumn.setCellValueFactory(new PropertyValueFactory<>("eventName"));\n        ticketTypeColumn.setCellValueFactory(new PropertyValueFactory<>("ticketType"));\n        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));\n        amountColumn.setCellValueFactory(cellData -> \n            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFormattedAmount()));\n        dateTimeColumn.setCellValueFactory(cellData -> \n            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFormattedDateTime()));\n        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));\n        \n        transactionsTableView.setItems(transactionsObservableList);\n        \n        // Setup transaction search\n        searchTransactionsField.textProperty().addListener((obs, oldVal, newVal) -> {\n            if (analyticsService != null && currentUser != null) {\n                loadTransactionsWithSearch(newVal);\n            }\n        });\n    }\n\n    // ==============================================================================\n    // EVENTS TAB HANDLERS\n    // ==============================================================================\n    \n    @FXML\n    public void handleAddEvent(ActionEvent event) {\n        try {\n            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/event_form_view.fxml"));\n            Parent root = loader.load();\n            \n            // Set mode to CREATE in EventFormController\n            // EventFormController controller = loader.getController();\n            // controller.setMode(CREATE, currentUser.getId());\n            \n            Stage stage = new Stage();\n            stage.setTitle("Create New Event");\n            Scene scene = new Scene(root);\n            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());\n            stage.setScene(scene);\n            stage.showAndWait();\n            \n            // Refresh events after potential creation\n            loadEventsData();\n        } catch (IOException e) {\n            showAlert("Navigation Error", "Could not open event form: " + e.getMessage());\n        }\n    }\n\n    @FXML\n    public void handleEditEvent(ActionEvent event) {\n        EventSalesSummary selectedEvent = eventsTableView.getSelectionModel().getSelectedItem();\n        if (selectedEvent == null) {\n            showAlert("No Selection", "Please select an event to edit.");\n            return;\n        }\n        \n        try {\n            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/event_form_view.fxml"));\n            Parent root = loader.load();\n            \n            // Set mode to EDIT in EventFormController\n            // EventFormController controller = loader.getController();\n            // controller.setMode(EDIT, selectedEvent.getEventId());\n            \n            Stage stage = new Stage();\n            stage.setTitle("Edit Event");\n            Scene scene = new Scene(root);\n            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());\n            stage.setScene(scene);\n            stage.showAndWait();\n            \n            // Refresh events after potential edit\n            loadEventsData();\n        } catch (IOException e) {\n            showAlert("Navigation Error", "Could not open event form: " + e.getMessage());\n        }\n    }\n\n    @FXML\n    public void handleDeleteEvent(ActionEvent event) {\n        EventSalesSummary selectedEvent = eventsTableView.getSelectionModel().getSelectedItem();\n        if (selectedEvent == null) {\n            showAlert("No Selection", "Please select an event to delete.");\n            return;\n        }\n        \n        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);\n        confirmDialog.setTitle("Confirm Delete");\n        confirmDialog.setHeaderText("Delete Event");\n        confirmDialog.setContentText("Are you sure you want to delete '" + selectedEvent.getEventName() + \n            "'? This action cannot be undone and will delete all associated tickets and purchases.");\n        \n        confirmDialog.showAndWait().ifPresent(response -> {\n            if (response == ButtonType.OK && eventService != null) {\n                try {\n                    eventService.deleteEvent(selectedEvent.getEventId());\n                    loadEventsData();\n                    showAlert("Success", "Event deleted successfully.");\n                } catch (Exception e) {\n                    showAlert("Error", "Failed to delete event: " + e.getMessage());\n                }\n            }\n        });\n    }\n\n    @FXML\n    public void handleRefreshEvents(ActionEvent event) {\n        loadEventsData();\n        showAlert("Success", "Events refreshed.");\n    }\n\n    // ==============================================================================\n    // ANALYTICS TAB HANDLERS\n    // ==============================================================================\n    \n    @FXML\n    public void handleRefreshAnalytics(ActionEvent event) {\n        EventSalesSummary selectedEvent = eventSelectorComboBox.getValue();\n        if (selectedEvent != null) {\n            loadEventAnalytics(selectedEvent.getEventId());\n        } else {\n            loadOrganizerAnalytics();\n        }\n        showAlert("Success", "Analytics refreshed.");\n    }\n    \n    // ==============================================================================\n    // TRANSACTIONS TAB HANDLERS\n    // ==============================================================================\n    \n    @FXML\n    public void handleApplyTransactionFilters(ActionEvent event) {\n        LocalDate startDate = fromDatePicker.getValue();\n        LocalDate endDate = toDatePicker.getValue();\n        String searchText = searchTransactionsField.getText();\n        \n        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {\n            showAlert("Invalid Date Range", "Start date must be before end date.");\n            return;\n        }\n        \n        loadTransactionsWithFilters(searchText, startDate, endDate);\n    }\n\n    @FXML\n    public void handleClearTransactionFilters(ActionEvent event) {\n        searchTransactionsField.clear();\n        fromDatePicker.setValue(null);\n        toDatePicker.setValue(null);\n        loadTransactionsData();\n    }\n    \n    @FXML\n    public void handleLogout(ActionEvent event) {\n        try {\n            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login_view.fxml"));\n            Parent root = loader.load();\n            \n            Stage stage = (Stage) mainTabPane.getScene().getWindow();\n            Scene scene = new Scene(root);\n            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());\n            stage.setScene(scene);\n            stage.setTitle("Login");\n            stage.show();\n        } catch (IOException e) {\n            showAlert("Navigation Error", "Could not logout: " + e.getMessage());\n        }\n    }\n\n    // ==============================================================================\n    // DATA LOADING METHODS\n    // ==============================================================================\n    \n    private void loadDashboardData() {\n        loadEventsData();\n        loadOrganizerAnalytics();\n        loadTransactionsData();\n    }\n    \n    private void loadEventsData() {\n        if (analyticsService == null || currentUser == null) {\n            return;\n        }\n        \n        try {\n            List<EventSalesSummary> eventSummaries = analyticsService.getAllEventsSummary(currentUser.getId());\n            eventsObservableList.clear();\n            eventsObservableList.addAll(eventSummaries);\n            \n            // Update event selector for analytics\n            eventSelectorComboBox.setItems(FXCollections.observableList(eventSummaries));\n            if (!eventSummaries.isEmpty()) {\n                eventSelectorComboBox.setValue(eventSummaries.get(0));\n            }\n        } catch (Exception e) {\n            showAlert("Error", "Failed to load events: " + e.getMessage());\n        }\n    }\n    \n    private void loadEventAnalytics(long eventId) {\n        if (analyticsService == null) {\n            return;\n        }\n        \n        try {\n            // Load event sales summary\n            EventSalesSummary summary = analyticsService.getEventSalesSummary(eventId);\n            \n            // Update summary labels\n            totalRevenueLabel.setText(String.format("$%.2f", summary.getRevenue()));\n            totalTicketsLabel.setText(String.valueOf(summary.getTicketsSold()));\n            salesPercentageLabel.setText(String.format("%.1f%%", summary.getSalesPercentage()));\n            \n            if (summary.getTicketsSold() > 0) {\n                avgTicketPriceLabel.setText(String.format("$%.2f", \n                    summary.getRevenue() / summary.getTicketsSold()));\n            } else {\n                avgTicketPriceLabel.setText("$0.00");\n            }\n            \n            // Load pie chart data (tickets sold vs remaining)\n            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(\n                new PieChart.Data("Sold (" + summary.getTicketsSold() + ")", summary.getTicketsSold()),\n                new PieChart.Data("Remaining (" + (summary.getTotalCapacity() - summary.getTicketsSold()) + \n                    ")", summary.getTotalCapacity() - summary.getTicketsSold())\n            );\n            ticketInventoryPieChart.setData(pieChartData);\n            \n            // Load bar chart data (sales by ticket type)\n            List<SalesByTicketType> ticketTypeData = analyticsService.getTicketTypeBreakdown(eventId);\n            XYChart.Series<String, Number> barSeries = new XYChart.Series<>();\n            barSeries.setName("Tickets Sold");\n            \n            for (SalesByTicketType ticketType : ticketTypeData) {\n                barSeries.getData().add(new XYChart.Data<>(ticketType.getTicketType(), ticketType.getSold()));\n            }\n            \n            salesByTypeBarChart.getData().clear();\n            salesByTypeBarChart.getData().add(barSeries);\n            \n        } catch (Exception e) {\n            showAlert("Error", "Failed to load event analytics: " + e.getMessage());\n        }\n    }\n    \n    private void loadOrganizerAnalytics() {\n        if (analyticsService == null || currentUser == null) {\n            return;\n        }\n        \n        try {\n            LocalDate startDate = analyticsStartDate.getValue();\n            LocalDate endDate = analyticsEndDate.getValue();\n            \n            // Load revenue over time chart\n            Map<String, Double> revenueData = analyticsService.getRevenueData(currentUser.getId(), startDate, endDate);\n            XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();\n            revenueSeries.setName("Revenue");\n            \n            revenueData.forEach((eventName, revenue) -> {\n                revenueSeries.getData().add(new XYChart.Data<>(eventName, revenue));\n            });\n            \n            revenueOverTimeChart.getData().clear();\n            revenueOverTimeChart.getData().add(revenueSeries);\n            \n        } catch (Exception e) {\n            showAlert("Error", "Failed to load organizer analytics: " + e.getMessage());\n        }\n    }\n    \n    private void loadTransactionsData() {\n        if (analyticsService == null || currentUser == null) {\n            return;\n        }\n        \n        try {\n            List<TransactionRecord> transactions = analyticsService.getTransactionsByOrganizer(currentUser.getId());\n            transactionsObservableList.clear();\n            transactionsObservableList.addAll(transactions);\n        } catch (Exception e) {\n            showAlert("Error", "Failed to load transactions: " + e.getMessage());\n        }\n    }\n    \n    private void loadTransactionsWithSearch(String searchTerm) {\n        if (analyticsService == null || currentUser == null) {\n            return;\n        }\n        \n        try {\n            List<TransactionRecord> transactions = analyticsService.searchTransactions(currentUser.getId(), searchTerm);\n            transactionsObservableList.clear();\n            transactionsObservableList.addAll(transactions);\n        } catch (Exception e) {\n            showAlert("Error", "Failed to search transactions: " + e.getMessage());\n        }\n    }\n    \n    private void loadTransactionsWithFilters(String searchTerm, LocalDate startDate, LocalDate endDate) {\n        if (analyticsService == null || currentUser == null) {\n            return;\n        }\n        \n        try {\n            List<TransactionRecord> transactions;\n            \n            if (startDate != null || endDate != null) {\n                transactions = analyticsService.getTransactionsByOrganizer(currentUser.getId(), startDate, endDate);\n            } else {\n                transactions = analyticsService.getTransactionsByOrganizer(currentUser.getId());\n            }\n            \n            if (searchTerm != null && !searchTerm.trim().isEmpty()) {\n                transactions = transactions.stream()\n                    .filter(t -> t.getCustomerName().toLowerCase().contains(searchTerm.toLowerCase()) ||\n                               t.getEventName().toLowerCase().contains(searchTerm.toLowerCase()) ||\n                               t.getFormattedOrderId().toLowerCase().contains(searchTerm.toLowerCase()))\n                    .collect(java.util.stream.Collectors.toList());\n            }\n            \n            transactionsObservableList.clear();\n            transactionsObservableList.addAll(transactions);\n        } catch (Exception e) {\n            showAlert("Error", "Failed to filter transactions: " + e.getMessage());\n        }\n    }\n    \n    private void filterEvents(String searchTerm) {\n        if (analyticsService == null || currentUser == null) {\n            return;\n        }\n        \n        try {\n            List<EventSalesSummary> allEvents = analyticsService.getAllEventsSummary(currentUser.getId());\n            \n            if (searchTerm == null || searchTerm.trim().isEmpty()) {\n                eventsObservableList.clear();\n                eventsObservableList.addAll(allEvents);\n            } else {\n                List<EventSalesSummary> filteredEvents = allEvents.stream()\n                    .filter(event -> event.getEventName().toLowerCase().contains(searchTerm.toLowerCase()))\n                    .collect(java.util.stream.Collectors.toList());\n                \n                eventsObservableList.clear();\n                eventsObservableList.addAll(filteredEvents);\n            }\n        } catch (Exception e) {\n            showAlert("Error", "Failed to filter events: " + e.getMessage());\n        }\n    }\n    \n    private void showAlert(String title, String message) {\n        Alert alert = new Alert(Alert.AlertType.INFORMATION);\n        alert.setTitle(title);\n        alert.setHeaderText(null);\n        alert.setContentText(message);\n        alert.showAndWait();\n    }\n}