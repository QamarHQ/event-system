package com.eventsystem.controller;

import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;
import com.eventsystem.service.AnalyticsService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.TableView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Dedicated analytics scene for deep dive metrics per event.
 */
public class AnalyticsController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AnalyticsController.class);

    @FXML
    private PieChart inventoryChart;

    @FXML
    private BarChart<String, Number> ticketTypeChart;

    @FXML
    private TableView<TransactionRecord> transactionTable;

    private final ObservableList<PieChart.Data> inventoryData = FXCollections.observableArrayList();
    private final ObservableList<TransactionRecord> transactions = FXCollections.observableArrayList();

    private AnalyticsService analyticsService;
    private long eventId;

    public void initialize() {
        inventoryChart.setData(inventoryData);
        transactionTable.setItems(transactions);
    }

    public void setAnalyticsService(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
        refreshAnalytics();
    }

    @FXML
    public void onRefresh() {
        refreshAnalytics();
    }

    private void refreshAnalytics() {
        if (analyticsService == null) {
            LOGGER.warn("AnalyticsService not injected");
            return;
        }
        if (eventId <= 0) {
            LOGGER.warn("Analytics requested without event context");
            return;
        }
        try {
            EventSalesSummary summary = analyticsService.loadSalesSummary(eventId);
            inventoryData.setAll(
                new PieChart.Data("Sold", summary.ticketsSold()),
                new PieChart.Data("Remaining", summary.ticketsRemaining())
            );

            ticketTypeChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            List<SalesByTicketType> breakdown = analyticsService.loadTicketTypeBreakdown(eventId);
            breakdown.forEach(item -> series.getData().add(new XYChart.Data<>(item.ticketTypeName(), item.ticketsSold())));
            ticketTypeChart.getData().add(series);

            transactions.setAll(analyticsService.loadRecentTransactions(eventId));
        } catch (SQLException ex) {
            LOGGER.error("Unable to refresh analytics", ex);
        }
    }
}
