package com.eventsystem.service.impl;

import com.eventsystem.model.Event;
import com.eventsystem.model.Purchase;
import com.eventsystem.model.TicketType;
import com.eventsystem.model.User;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.repository.jdbc.JdbcEventRepository;
import com.eventsystem.repository.jdbc.JdbcPurchaseRepository;
import com.eventsystem.service.PurchaseService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Default implementation of PurchaseService.
 */
public class DefaultPurchaseService implements PurchaseService {

    private final PurchaseRepository purchaseRepository;

    public DefaultPurchaseService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    public Purchase createPurchase(User user, Event event, TicketType ticketType, int quantity) {
        if (user == null || event == null || ticketType == null) {
            throw new IllegalArgumentException("User, event, and ticket type are required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        // Calculate total price
        BigDecimal totalPrice = ticketType.getPrice().multiply(BigDecimal.valueOf(quantity));

        // Create purchase object
        Purchase purchase = new Purchase();
        purchase.setCustomerId(user.getId());
        purchase.setEventId(event.getId());
        purchase.setEventName(event.getName());
        purchase.setTicketTypeName(ticketType.getName());
        purchase.setQuantity(quantity);
        purchase.setTotalAmount(totalPrice);
        purchase.setPurchasedAt(LocalDateTime.now());
        purchase.setStatus("CONFIRMED");

        // Save to database
        purchaseRepository.create(purchase);

        return purchase;
    }

    @Override
    public List<Purchase> getPurchasesForUser(long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return purchaseRepository.findByCustomer(userId);
    }

    @Override
    public List<Purchase> getPurchasesForEvent(long eventId) {
        if (eventId <= 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        return purchaseRepository.findByEvent(eventId);
    }

    @Override
    public boolean canPurchaseTickets(long eventId, long ticketTypeId, int quantity) {
        if (eventId <= 0 || ticketTypeId <= 0 || quantity <= 0) {
            return false;
        }

        // Check remaining capacity
        // This requires access to the EventRepository to get capacity
        // For now, we'll return true and let the database handle capacity checks
        // A more robust implementation would check capacity here
        return true;
    }
}
