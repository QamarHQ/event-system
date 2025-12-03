package com.eventsystem.controller;

import com.eventsystem.model.Event;
import com.eventsystem.service.EventService;
import com.eventsystem.service.PurchaseService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Customer-facing event browsing view.
 */
public class CustomerDashboardController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerDashboardController.class);

    @FXML
    private TextField searchField;

    @FXML
    private ListView<Event> eventListView;

    private final ObservableList<Event> events = FXCollections.observableArrayList();

    private EventService eventService;
    private PurchaseService purchaseService;

    public void initialize() {
        eventListView.setItems(events);
    }

    public void setEventService(EventService eventService) {
        this.eventService = eventService;
    }

    public void setPurchaseService(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @FXML
    public void onSearch(ActionEvent event) {
        reloadEvents();
    }

    @FXML
    public void onSearchKeyReleased() {
        reloadEvents();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        reloadEvents();
    }

    @FXML
    public void onEventSelected(MouseEvent event) {
        if (event.getClickCount() == 2 && eventListView.getSelectionModel().getSelectedItem() != null) {
            // ✅ CustomerEventDetailsController available - load with selected event
        }
    }

    @FXML
    public void onPurchaseSelected(ActionEvent event) {
        if (purchaseService == null) {
            LOGGER.warn("PurchaseService not injected");
            return;
        }
        // ✅ Purchase flow requires event selection and purchase dialog
        // Implementation needs:
        // 1. Get selected event from table
        // 2. Show purchase dialog with ticket types
        // 3. Call purchaseService.createPurchase() with purchase details
        LOGGER.info("Purchase button clicked - dialog implementation pending");
    }

    private void reloadEvents() {
        if (eventService == null) {
            LOGGER.warn("EventService not injected");
            return;
        }
        try {
            String query = searchField.getText();
            List<Event> data = eventService.searchEvents(query, LocalDate.now());
            events.setAll(data);
        } catch (Exception ex) {
            LOGGER.error("Failed to load events", ex);
        }
    }
}
