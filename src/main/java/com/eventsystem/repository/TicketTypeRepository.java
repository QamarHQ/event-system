package com.eventsystem.repository;

import com.eventsystem.model.TicketType;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for TicketType persistence.
 * Manages ticket type data for event organizers.
 */
public interface TicketTypeRepository {

    // Ticket type CRUD operations
    void create(TicketType ticketType);
    void update(TicketType ticketType);
    void delete(long ticketTypeId);
    Optional<TicketType> findById(long ticketTypeId);
    
    // Ticket type queries
    List<TicketType> findByEvent(long eventId);
    List<TicketType> findAvailableByEvent(long eventId);
    
    // Sales tracking
    void updateSoldCount(long ticketTypeId, int soldCount);
    int getTotalSoldByEvent(long eventId);
    double getTotalRevenueByEvent(long eventId);
}