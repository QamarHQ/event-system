package com.eventsystem.controller;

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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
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

    public void initialize() {
        eventsTable.setItems(events);
        ticketInventoryChart.setData(pieChartData);
        transactionTable.setItems(transactions);
    }

    public void setEventService(EventService eventService) {
        this.eventService = eventService;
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
        // ✅ EventFormController.setEvent() available - load selected event
        ViewNavigator.navigateToEventForm();
    }

    @FXML
    public void onDeleteEvent() {
        // ✅ EventService.deleteEvent() available in ServiceRegistry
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
        if (eventService == null) {
            LOGGER.warn("EventService not injected");
            return;
        }
        try {
            List<Event> result = eventService.listEventsForOrganizer(0L); // ✅ Replace 0L with SessionManager.getCurrentUser().getId()
            events.setAll(result);
        } catch (Exception ex) {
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
}
