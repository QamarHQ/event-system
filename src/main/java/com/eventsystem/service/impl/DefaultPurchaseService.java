package com.eventsystem.service.impl;

import com.eventsystem.model.Event;
import com.eventsystem.model.Purchase;
import com.eventsystem.model.TicketType;
import com.eventsystem.model.User;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.service.PurchaseService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Default implementation of PurchaseService - updated for TicketType system
 */
public class DefaultPurchaseService implements PurchaseService {

    private final PurchaseRepository purchaseRepository;

    public DefaultPurchaseService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    public Purchase createPurchase(User user, Event event, int quantityGeneral, int quantityVip) {
        if (user == null || event == null) {
            throw new IllegalArgumentException("User and event are required");
        }
        if (quantityGeneral < 0 || quantityVip < 0 || (quantityGeneral + quantityVip) <= 0) {
            throw new IllegalArgumentException("At least one ticket is required");
        }

        // Find appropriate ticket type (use first available for now)
        TicketType selectedTicketType = null;
        int totalQuantity = quantityGeneral + quantityVip;
        
        if (event.getTicketTypes() != null && !event.getTicketTypes().isEmpty()) {
            // For now, use the first ticket type as a fallback
            selectedTicketType = event.getTicketTypes().get(0);
        } else {
            throw new IllegalArgumentException("Event has no ticket types available");
        }

        BigDecimal totalPrice = selectedTicketType.getPrice().multiply(BigDecimal.valueOf(totalQuantity));

        // Create purchase object
        Purchase purchase = new Purchase();
        purchase.setCustomerId(user.getId());
        purchase.setEventId(event.getId());
        purchase.setTicketTypeId(selectedTicketType.getId());
        purchase.setQuantity(totalQuantity);
        purchase.setTotalAmount(totalPrice);
        purchase.setPurchasedAt(LocalDateTime.now());
        purchase.setStatus("CONFIRMED");
        
        // Set display information
        purchase.setEventName(event.getName());
        purchase.setTicketTypeName(selectedTicketType.getName());

        purchaseRepository.create(purchase);

        return purchase;
    }

    @Override
    public boolean canPurchaseTickets(long eventId, long ticketTypeId, int quantity) {
        // TODO: Implement proper capacity checking
        // For now, always return true
        return quantity > 0;
    }

    @Override
    public List<Purchase> getPurchasesForUser(long userId) {
        return purchaseRepository.findByUser(userId);
    }

    @Override
    public List<Purchase> getPurchasesForEvent(long eventId) {
        return purchaseRepository.findByEvent(eventId);
    }

    public boolean cancelPurchase(long purchaseId) {
        // TODO: Implement purchase cancellation
        // This would involve updating the purchase status and potentially refunding tickets
        return false;
    }
}