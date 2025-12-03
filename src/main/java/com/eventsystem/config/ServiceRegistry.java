package com.eventsystem.config;

import com.eventsystem.repository.EventRepository;
import com.eventsystem.repository.FavoriteRepository;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.repository.TicketTypeRepository;
import com.eventsystem.repository.UserRepository;
import com.eventsystem.repository.jdbc.JdbcEventRepository;
import com.eventsystem.repository.jdbc.JdbcFavoriteRepository;
import com.eventsystem.repository.jdbc.JdbcPurchaseRepository;
import com.eventsystem.repository.jdbc.JdbcTicketTypeRepository;
import com.eventsystem.repository.jdbc.JdbcUserRepository;
import com.eventsystem.service.AnalyticsService;
import com.eventsystem.service.AuthService;
import com.eventsystem.service.EventService;
import com.eventsystem.service.FavoriteService;
import com.eventsystem.service.MapService;
import com.eventsystem.service.PurchaseService;
import com.eventsystem.service.impl.DefaultAnalyticsService;
import com.eventsystem.service.impl.DefaultAuthService;
import com.eventsystem.service.impl.DefaultEventService;
import com.eventsystem.service.impl.DefaultFavoriteService;
import com.eventsystem.service.impl.DefaultPurchaseService;
import com.eventsystem.service.impl.GoogleMapsService;

/**
 * Enhanced service registry with comprehensive repository and service setup.
 */
public final class ServiceRegistry {

    private static boolean initialized = false;

    private static UserRepository userRepository;
    private static EventRepository eventRepository;
    private static PurchaseRepository purchaseRepository;
    private static FavoriteRepository favoriteRepository;
    private static TicketTypeRepository ticketTypeRepository;

    private static AuthService authService;
    private static EventService eventService;
    private static PurchaseService purchaseService;
    private static AnalyticsService analyticsService;
    private static FavoriteService favoriteService;
    private static MapService mapService;

    private ServiceRegistry() {}

    public static synchronized void initialize(AppConfig config) {
        if (initialized) {
            System.out.println("ServiceRegistry already initialized");
            return;
        }
        
        System.out.println("Initializing ServiceRegistry...");
        DatabaseConfig.configure(config);

        // Initialize repositories
        userRepository = new JdbcUserRepository();
        eventRepository = new JdbcEventRepository();
        purchaseRepository = new JdbcPurchaseRepository();
        favoriteRepository = new JdbcFavoriteRepository();
        ticketTypeRepository = new JdbcTicketTypeRepository();

        // Initialize services with enhanced analytics
        authService = new DefaultAuthService(userRepository);
        eventService = new DefaultEventService(eventRepository);
        purchaseService = new DefaultPurchaseService(purchaseRepository);
        analyticsService = new DefaultAnalyticsService(
            purchaseRepository, 
            eventRepository, 
            ticketTypeRepository, 
            userRepository
        );
        favoriteService = new DefaultFavoriteService(favoriteRepository, eventRepository);
        mapService = new GoogleMapsService(config.mapsApiKey());

        System.out.println("ServiceRegistry initialized successfully");
        System.out.println("AuthService: " + authService);
        System.out.println("AnalyticsService: " + analyticsService);
        initialized = true;
    }

    // Service getters
    public static AuthService authService() { return authService; }
    public static EventService eventService() { return eventService; }
    public static PurchaseService purchaseService() { return purchaseService; }
    public static AnalyticsService analyticsService() { return analyticsService; }
    public static FavoriteService favoriteService() { return favoriteService; }
    public static MapService mapService() { return mapService; }
    
    // Repository getters (for advanced usage)
    public static UserRepository userRepository() { return userRepository; }
    public static EventRepository eventRepository() { return eventRepository; }
    public static PurchaseRepository purchaseRepository() { return purchaseRepository; }
    public static FavoriteRepository favoriteRepository() { return favoriteRepository; }
    public static TicketTypeRepository ticketTypeRepository() { return ticketTypeRepository; }
}
