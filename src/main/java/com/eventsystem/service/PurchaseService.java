package com.eventsystem.service;

import com.eventsystem.model.Purchase;

import java.sql.SQLException;
import java.util.List;

/**
 * Encapsulates ticket purchasing workflows.
 */
public interface PurchaseService {

    Purchase purchaseTickets(Purchase purchase) throws SQLException;

    List<Purchase> getPurchaseHistoryForCustomer(long customerId) throws SQLException;

    List<Purchase> getPurchasesForEvent(long eventId) throws SQLException;
}
