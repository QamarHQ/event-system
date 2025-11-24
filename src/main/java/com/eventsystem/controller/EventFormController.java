package com.eventsystem.controller;

import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;
import com.eventsystem.service.EventService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * CRUD form for event management.
 */
public class EventFormController {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventFormController.class);

    @FXML
    private TextField nameField;

    @FXML
    private TextField categoryField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private TextField locationField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ListView<TicketType> ticketTypesListView;

    private final ObservableList<TicketType> ticketTypes = FXCollections.observableArrayList();

    private EventService eventService;
    private Event editingEvent;

    public void initialize() {
        ticketTypesListView.setItems(ticketTypes);
    }

    public void setEventService(EventService eventService) {
        this.eventService = eventService;
    }

    public void setEditingEvent(Event editingEvent) {
        this.editingEvent = editingEvent;
        if (editingEvent != null) {
            populateForm(editingEvent);
        }
    }

    @FXML
    public void onAddTicketType(ActionEvent event) {
        // TODO: open dialog to capture ticket type details and add to list
    }

    @FXML
    public void onRemoveTicketType(ActionEvent event) {
        TicketType selected = ticketTypesListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            ticketTypes.remove(selected);
        }
    }

    @FXML
    public void onSave(ActionEvent event) {
        if (eventService == null) {
            LOGGER.warn("EventService not injected");
            return;
        }
        Event payload = editingEvent == null ? new Event() : editingEvent;
        payload.setName(nameField.getText());
        payload.setCategory(categoryField.getText());
        payload.setDescription(descriptionArea.getText());
        payload.setLocation(locationField.getText());
        payload.setEventDate(datePicker.getValue());
        payload.setTicketTypes(ticketTypes);
        try {
            if (payload.getEventDate() == null || payload.getEventDate().isBefore(LocalDate.now())) {
                LOGGER.warn("Validation failed: date must be in the future");
                return;
            }
            if (editingEvent == null) {
                eventService.createEvent(payload);
            } else {
                eventService.updateEvent(payload);
            }
        } catch (SQLException ex) {
            LOGGER.error("Unable to persist event", ex);
        }
    }

    private void populateForm(Event event) {
        nameField.setText(event.getName());
        categoryField.setText(event.getCategory());
        descriptionArea.setText(event.getDescription());
        locationField.setText(event.getLocation());
        datePicker.setValue(event.getEventDate());
        ticketTypes.setAll(event.getTicketTypes());
    }
}
