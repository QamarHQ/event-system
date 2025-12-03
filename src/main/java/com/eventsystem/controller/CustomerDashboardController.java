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
    private boolean isInitialized = false;

    public void initialize() {
        System.out.println("=== CUSTOMER DASHBOARD INITIALIZE ===");
        eventListView.setItems(events);
        System.out.println("ListView items bound to observable list");
        
        isInitialized = true;
        
        // Load events if service is already set
        if (eventService != null) {
            System.out.println("EventService already available, loading events now");
            loadAllEvents();
        } else {
            System.out.println("EventService not yet available, will load when set");
        }
    }

    public void setEventService(EventService eventService) {
        System.out.println("=== SET EVENT SERVICE CALLED (Customer) ===");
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

    private void loadAllEvents() {
        System.out.println("=== LOAD ALL EVENTS CALLED (Customer) ===");
        if (eventService == null) {
            System.out.println("ERROR: EventService is NULL!");
            LOGGER.warn("EventService not injected");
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
            
            events.setAll(result);
            System.out.println("Events list size after setAll: " + events.size());
            System.out.println("ListView items size: " + eventListView.getItems().size());
            
            LOGGER.info("Loaded {} events for customer dashboard", result.size());
        } catch (Exception ex) {
            System.out.println("ERROR loading events: " + ex.getMessage());
            ex.printStackTrace();
            LOGGER.error("Failed to load events", ex);
        }
    }
}
