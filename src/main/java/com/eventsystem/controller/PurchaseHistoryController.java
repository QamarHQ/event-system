package com.eventsystem.controller;

import com.eventsystem.model.Purchase;
import com.eventsystem.service.PurchaseService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Displays historical purchases for customers.
 */
public class PurchaseHistoryController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseHistoryController.class);

    @FXML
    private TableView<Purchase> purchaseTable;

    private final ObservableList<Purchase> purchases = FXCollections.observableArrayList();

    private PurchaseService purchaseService;
    private long customerId;

    public void initialize() {
        purchaseTable.setItems(purchases);
    }

    public void setPurchaseService(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
        reloadPurchases();
    }

    @FXML
    public void onRefresh() {
        reloadPurchases();
    }

    private void reloadPurchases() {
        if (purchaseService == null) {
            LOGGER.warn("PurchaseService not injected");
            return;
        }
        if (customerId <= 0) {
            LOGGER.warn("Purchase history requested without customer context");
            return;
        }
        try {
            List<Purchase> data = purchaseService.getPurchaseHistoryForCustomer(customerId);
            purchases.setAll(data);
        } catch (SQLException ex) {
            LOGGER.error("Unable to load purchase history", ex);
        }
    }
}
