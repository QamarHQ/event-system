package com.eventsystem.service.impl;

import com.eventsystem.model.Event;
import com.eventsystem.model.Purchase;
import com.eventsystem.model.User;
import com.eventsystem.repository.PurchaseRepository;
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
    public Purchase createPurchase(User user, Event event, int quantityGeneral, int quantityVip) {
        if (user == null || event == null) {
            throw new IllegalArgumentException("User and event are required");
        }
        if (quantityGeneral < 0 || quantityVip < 0 || (quantityGeneral + quantityVip) <= 0) {
            throw new IllegalArgumentException("At least one ticket is required");
        }

        BigDecimal generalTotal = BigDecimal.valueOf(event.getPriceGeneral()).multiply(BigDecimal.valueOf(quantityGeneral));
        BigDecimal vipTotal = BigDecimal.valueOf(event.getPriceVip()).multiply(BigDecimal.valueOf(quantityVip));
        BigDecimal totalPrice = generalTotal.add(vipTotal);

        // Create purchase object
        Purchase purchase = new Purchase();
        purchase.setUserId(user.getId());
        purchase.setEventId(event.getId());
        purchase.setQuantityGeneral(quantityGeneral);
        purchase.setQuantityVip(quantityVip);
        purchase.setTotalAmount(totalPrice);
        purchase.setPurchasedAt(LocalDateTime.now());

        purchaseRepository.create(purchase);

        return purchase;
    }

    @Override
    public List<Purchase> getPurchasesForUser(long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return purchaseRepository.findByUser(userId);
    }

    @Override
    public List<Purchase> getPurchasesForEvent(long eventId) {
        if (eventId <= 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        return purchaseRepository.findByEvent(eventId);
    }

    // Helper overload used by some controllers: ensure event id valid and at least one ticket requested
    public boolean canPurchaseTickets(long eventId, int quantityGeneral, int quantityVip) {
        // helper overload used by some controllers: ensure event id valid and at least one ticket requested
        return eventId > 0 && (quantityGeneral + quantityVip) > 0;
    }

    @Override
    public boolean canPurchaseTickets(long eventId, long ticketTypeId, int quantity) {
        // Basic validation: IDs must be positive and quantity must be > 0.
        // A more advanced implementation could consult repository/availability.
        if (eventId <= 0 || ticketTypeId <= 0 || quantity <= 0) {
            return false;
        }
        return true;
    }
}
