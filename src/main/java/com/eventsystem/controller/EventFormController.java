package com.eventsystem.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
    @FXML private TextField imageUrlField;
    @FXML private Button browseImageButton;
    @FXML private ImageView eventImagePreview;
    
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
    private String selectedImagePath = null;
    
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
        // ✅ Event model properties available - bind to form fields
        eventNameField.setText(event.getName());
        eventTypeCombo.setValue(event.getType());
        eventDatePicker.setValue(event.getDate());
        eventLocationField.setText("Sample Location"); // ✅ Replace MockEvent with real Event.getLocation()
        eventDescriptionArea.setText("Sample description"); // ✅ Replace MockEvent with real Event.getDescription()
        
        // Load image if available (would come from real Event.getImageUrl())
        // selectedImagePath = event.getImageUrl();
        // if (selectedImagePath != null) {
        //     imageUrlField.setText(selectedImagePath);
        //     loadImagePreview(selectedImagePath);
        // }
        
        // ✅ Ticket types in ticket_types table - query via repository
        loadSampleTicketTypes();
    }
    
    /**
     * Load image preview when editing existing event with image
     * Called when real Event model is integrated with imageUrl
     */
    @SuppressWarnings("unused")
    private void loadImagePreview(String imagePath) {
        if (imagePath != null && !imagePath.isEmpty() && eventImagePreview != null) {
            try {
                Path path = Paths.get(imagePath);
                if (Files.exists(path)) {
                    Image image = new Image(path.toUri().toString());
                    eventImagePreview.setImage(image);
                }
            } catch (Exception e) {
                System.err.println("Failed to load image preview: " + e.getMessage());
            }
        }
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
        eventData.setImageUrl(selectedImagePath);  // Store uploaded image path

        // Map ticket types to Event model (using General/VIP from first two ticket types if present)
        if (!ticketTypesObservableList.isEmpty()) {
            MockTicketType firstTicket = ticketTypesObservableList.get(0);
            eventData.setCapacityGeneral(firstTicket.getCapacity());
            try {
                String priceStr = firstTicket.getPrice().replace("$", "").trim();
                eventData.setPriceGeneral(Double.parseDouble(priceStr));
            } catch (NumberFormatException e) {
                // Use default if parsing fails
            }
            
            if (ticketTypesObservableList.size() > 1) {
                MockTicketType secondTicket = ticketTypesObservableList.get(1);
                eventData.setCapacityVip(secondTicket.getCapacity());
                try {
                    String priceStr = secondTicket.getPrice().replace("$", "").trim();
                    eventData.setPriceVip(Double.parseDouble(priceStr));
                } catch (NumberFormatException e) {
                    // Use default if parsing fails
                }
            }
        }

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

    @FXML
    public void handleBrowseImage(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Event Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        Stage stage = (Stage) browseImageButton.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);
        
        if (selectedFile != null) {
            try {
                // Create images directory if it doesn't exist
                Path imagesDir = Paths.get("data/images");
                if (!Files.exists(imagesDir)) {
                    Files.createDirectories(imagesDir);
                }
                
                // Copy file to images directory with unique name
                String fileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                Path targetPath = imagesDir.resolve(fileName);
                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                
                // Store relative path
                selectedImagePath = "data/images/" + fileName;
                imageUrlField.setText(selectedImagePath);
                
                // Show preview if ImageView is available
                if (eventImagePreview != null) {
                    Image image = new Image(targetPath.toUri().toString());
                    eventImagePreview.setImage(image);
                }
                
            } catch (IOException e) {
                showAlert("Error", "Failed to save image: " + e.getMessage());
            }
        }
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
