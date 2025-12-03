package com.eventsystem.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Optional;
import com.eventsystem.model.Event;
import com.eventsystem.config.SessionManager;

/**
 * Controller for event_form_view.fxml
 * Handles event creation and editing with ticket type management
 */
public class EventFormController {

    // Form controls
    @FXML private TextField eventNameField;
    @FXML private ComboBox<String> eventTypeCombo;
    @FXML private DatePicker eventDatePicker;
    @FXML private TextField eventLocationField;
    @FXML private TextArea eventDescriptionArea;
    
    // Ticket types management
    @FXML private TableView<MockTicketType> ticketTypesTableView;
    @FXML private TableColumn<MockTicketType, String> ticketNameColumn;
    @FXML private TableColumn<MockTicketType, String> ticketPriceColumn;
    @FXML private TableColumn<MockTicketType, Integer> ticketCapacityColumn;
    @FXML private Button addTicketTypeButton;
    @FXML private Button editTicketTypeButton;
    @FXML private Button deleteTicketTypeButton;
    
    // Action buttons
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    // Data
    private final ObservableList<MockTicketType> ticketTypesObservableList = FXCollections.observableArrayList();
    private Mode currentMode = Mode.CREATE;
    private MockEvent editingEvent;
    private OrganizerMainController parentController;
    private com.eventsystem.service.EventService eventService;
    
    public enum Mode {
        CREATE, EDIT
    }

    public void setEventService(com.eventsystem.service.EventService eventService) {
        this.eventService = eventService;
    }

    @FXML
    public void initialize() {
        setupEventTypeCombo();
        setupTicketTypesTable();
        setupValidation();
    }
    
    private void setupEventTypeCombo() {
        eventTypeCombo.setItems(FXCollections.observableArrayList(
            "Concerts", "Sports", "Conferences", "Theater", "Festivals", "Workshops", "Other"
        ));
    }
    
    private void setupTicketTypesTable() {
        ticketNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        ticketPriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        ticketCapacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        
        ticketTypesTableView.setItems(ticketTypesObservableList);
        
        // Enable/disable buttons based on selection
        ticketTypesTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            editTicketTypeButton.setDisable(!hasSelection);
            deleteTicketTypeButton.setDisable(!hasSelection);
        });
    }
    
    private void setupValidation() {
        // Real-time validation
        eventNameField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        eventTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> validateForm());
        eventDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> validateForm());
        eventLocationField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        
        // Set minimum date to today
        eventDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date != null && date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #ffc0cb;");
                }
            }
        });
    }
    
    private void validateForm() {
        boolean isValid = !eventNameField.getText().trim().isEmpty() &&
                         eventTypeCombo.getValue() != null &&
                         eventDatePicker.getValue() != null &&
                         !eventLocationField.getText().trim().isEmpty() &&
                         eventDatePicker.getValue().isAfter(LocalDate.now().minusDays(1));
        
        saveButton.setDisable(!isValid);
    }
    
    public void setMode(Mode mode) {
        this.currentMode = mode;
        updateUIForMode();
    }
    
    public void setEvent(MockEvent event) {
        this.editingEvent = event;
        if (event != null) {
            populateForm(event);
        }
    }
    
    public void setParentController(OrganizerMainController parentController) {
        this.parentController = parentController;
    }
    
    private void updateUIForMode() {
        // Update window title and labels based on mode
        // This would typically be done by the calling controller
    }
    
    private void populateForm(MockEvent event) {
        // TODO: Populate form with actual event data from Event model
        eventNameField.setText(event.getName());
        eventTypeCombo.setValue(event.getType());
        eventDatePicker.setValue(event.getDate());
        eventLocationField.setText("Sample Location"); // TODO: Get from event.getLocation()
        eventDescriptionArea.setText("Sample description"); // TODO: Get from event.getDescription()
        
        // TODO: Load ticket types for this event from EventService.getTicketTypesForEvent(eventId)
        loadSampleTicketTypes();
    }
    
    private void loadSampleTicketTypes() {
        // Mock data for UI testing
        ticketTypesObservableList.clear();
        ticketTypesObservableList.addAll(
            new MockTicketType("General Admission", "$45.00", 500),
            new MockTicketType("VIP", "$85.00", 50)
        );
    }

    @FXML
    public void handleAddTicketType(ActionEvent event) {
        Optional<MockTicketType> result = showTicketTypeDialog(null);
        result.ifPresent(ticketType -> {
            ticketTypesObservableList.add(ticketType);
        });
    }

    @FXML
    public void handleEditTicketType(ActionEvent event) {
        MockTicketType selected = ticketTypesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a ticket type to edit.");
            return;
        }
        
        Optional<MockTicketType> result = showTicketTypeDialog(selected);
        result.ifPresent(ticketType -> {
            int index = ticketTypesObservableList.indexOf(selected);
            ticketTypesObservableList.set(index, ticketType);
        });
    }

    @FXML
    public void handleDeleteTicketType(ActionEvent event) {
        MockTicketType selected = ticketTypesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a ticket type to delete.");
            return;
        }
        
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Delete");
        confirmDialog.setHeaderText("Delete Ticket Type");
        confirmDialog.setContentText("Are you sure you want to delete '" + selected.getName() + "'?");
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                ticketTypesObservableList.remove(selected);
            }
        });
    }
    
    private Optional<MockTicketType> showTicketTypeDialog(MockTicketType editingTicketType) {
        Dialog<MockTicketType> dialog = new Dialog<>();
        dialog.setTitle(editingTicketType == null ? "Add Ticket Type" : "Edit Ticket Type");
        dialog.setHeaderText("Enter ticket type details:");
        
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField nameField = new TextField();
        nameField.setPromptText("Ticket type name");
        TextField priceField = new TextField();
        priceField.setPromptText("Price (e.g., 45.00)");
        Spinner<Integer> capacitySpinner = new Spinner<>(1, 10000, 100);
        capacitySpinner.setEditable(true);
        
        if (editingTicketType != null) {
            nameField.setText(editingTicketType.getName());
            priceField.setText(editingTicketType.getPrice().replace("$", ""));
            capacitySpinner.getValueFactory().setValue(editingTicketType.getCapacity());
        }
        
        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Price ($):"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Capacity:"), 0, 2);
        grid.add(capacitySpinner, 1, 2);
        
        Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);
        
        // Validation
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            saveButton.setDisable(newValue.trim().isEmpty() || priceField.getText().trim().isEmpty());
        });
        priceField.textProperty().addListener((observable, oldValue, newValue) -> {
            saveButton.setDisable(nameField.getText().trim().isEmpty() || newValue.trim().isEmpty());
        });
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String name = nameField.getText().trim();
                    double price = Double.parseDouble(priceField.getText().trim());
                    int capacity = capacitySpinner.getValue();
                    return new MockTicketType(name, String.format("$%.2f", price), capacity);
                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Please enter a valid price.");
                    return null;
                }
            }
            return null;
        });
        
        return dialog.showAndWait();
    }

    @FXML
    public void handleSave(ActionEvent event) {
        if (!validateFormData()) {
            return;
        }
        
        if (ticketTypesObservableList.isEmpty()) {
            showAlert("Validation Error", "Please add at least one ticket type.");
            return;
        }
        
        // Build Event model from form
        Event eventData = new Event();
        // Set organizer id from current session when creating
        if (SessionManager.getCurrentUser() != null) {
            eventData.setOrganizerId(SessionManager.getCurrentUser().getId());
        }
        eventData.setName(eventNameField.getText().trim());
        // Map combo selection to Event.EventType if possible
        String selectedType = eventTypeCombo.getValue();
        if (selectedType != null) {
            switch (selectedType.toLowerCase()) {
                case "concerts": eventData.setType(Event.EventType.CONCERT); break;
                case "sports": eventData.setType(Event.EventType.SPORTS); break;
                case "conferences": eventData.setType(Event.EventType.CONFERENCE); break;
                default: eventData.setType(Event.EventType.OTHER); break;
            }
        }
        // Use start-of-day for date-only UI
        if (eventDatePicker.getValue() != null) {
            eventData.setStartDateTime(eventDatePicker.getValue().atStartOfDay());
        }
        eventData.setLocation(eventLocationField.getText().trim());
        eventData.setDescription(eventDescriptionArea.getText());

        // Ticket types mapping is currently mock-only; prices/capacities could be mapped later

        try {
            if (eventService == null) {
                showAlert("Service Unavailable", "EventService is not configured.");
            } else {
                if (currentMode == Mode.CREATE) {
                    eventService.createEvent(eventData);
                } else {
                    // If editing, preserve the id from the editingEvent mock when present
                    if (editingEvent != null) {
                        // Attempt to parse id from mock if it encodes one; otherwise leave id unset
                    }
                    eventService.updateEvent(eventData);
                }
            }
        } catch (Exception ex) {
            showAlert("Error", "Failed to save event: " + ex.getMessage());
            return;
        }
        
        showAlert("Success", 
            currentMode == Mode.CREATE ? "Event created successfully!" : "Event updated successfully!");
        
        // Refresh parent controller data
        if (parentController != null) {
            parentController.refreshEventsData();
        }
        
        // Close this window
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void handleCancel(ActionEvent event) {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
    
    private boolean validateFormData() {
        if (eventNameField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Event name is required.");
            return false;
        }
        
        if (eventTypeCombo.getValue() == null) {
            showAlert("Validation Error", "Event type is required.");
            return false;
        }
        
        if (eventDatePicker.getValue() == null) {
            showAlert("Validation Error", "Event date is required.");
            return false;
        }
        
        if (eventDatePicker.getValue().isBefore(LocalDate.now())) {
            showAlert("Validation Error", "Event date must be in the future.");
            return false;
        }
        
        if (eventLocationField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Event location is required.");
            return false;
        }
        
        return true;
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Mock data class for UI testing
    public static class MockEvent {
        private final String name;
        private final String type;
        private final LocalDate date;

        public MockEvent(String name, String type, LocalDate date) {
            this.name = name;
            this.type = type;
            this.date = date;
        }

        public String getName() { return name; }
        public String getType() { return type; }
        public LocalDate getDate() { return date; }
    }

    public static class MockTicketType {
        private final String name;
        private final String price;
        private final int capacity;

        public MockTicketType(String name, String price, int capacity) {
            this.name = name;
            this.price = price;
            this.capacity = capacity;
        }

        public String getName() { return name; }
        public String getPrice() { return price; }
        public int getCapacity() { return capacity; }
    }
}
