package com.eventsystem.service;

import com.eventsystem.model.Purchase;
import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;
import com.eventsystem.model.User;

import java.util.List;

/**
 * Service interface for purchase operations - implemented by backend team.
 * Frontend controllers call these methods.
 */
public interface PurchaseService {

    // Purchase operations
    Purchase createPurchase(User user, Event event, TicketType ticketType, int quantity);
    List<Purchase> getPurchasesForUser(long userId);
    List<Purchase> getPurchasesForEvent(long eventId);
    
    // Purchase validation
    boolean canPurchaseTickets(long eventId, long ticketTypeId, int quantity);
    
    // Adapter method for controllers
    default List<Purchase> getPurchaseHistoryForCustomer(long customerId) {
        return getPurchasesForUser(customerId);
    }
}
