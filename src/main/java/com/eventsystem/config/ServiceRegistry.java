package com.eventsystem.config;

import com.eventsystem.repository.EventRepository;
import com.eventsystem.repository.FavoriteRepository;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.repository.UserRepository;
import com.eventsystem.repository.jdbc.JdbcEventRepository;
import com.eventsystem.repository.jdbc.JdbcFavoriteRepository;
import com.eventsystem.repository.jdbc.JdbcPurchaseRepository;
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
 * Minimal service registry to replace manual wiring in controllers.
 */
public final class ServiceRegistry {

    private static boolean initialized = false;

    private static UserRepository userRepository;
    private static EventRepository eventRepository;
    private static PurchaseRepository purchaseRepository;
    private static FavoriteRepository favoriteRepository;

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

        userRepository = new JdbcUserRepository();
        eventRepository = new JdbcEventRepository(); // Fixed and re-enabled
        purchaseRepository = new JdbcPurchaseRepository(); // Fixed and re-enabled
        favoriteRepository = new JdbcFavoriteRepository();

        authService = new DefaultAuthService(userRepository);
        eventService = new DefaultEventService(eventRepository); // Fixed and re-enabled
        purchaseService = new DefaultPurchaseService(purchaseRepository); // Fixed and re-enabled
        analyticsService = new DefaultAnalyticsService(purchaseRepository, eventService); // Pass eventService for ticket calculations
        favoriteService = new DefaultFavoriteService(favoriteRepository, eventRepository); // Fixed and re-enabled
        mapService = new GoogleMapsService(config.mapsApiKey());

        System.out.println("ServiceRegistry initialized successfully - ALL SERVICES ENABLED");
        System.out.println("AuthService: " + authService);
        System.out.println("EventService: " + eventService);
        System.out.println("PurchaseService: " + purchaseService);
        initialized = true;
    }

    public static AuthService authService() { return authService; }
    public static EventService eventService() { return eventService; }
    public static PurchaseService purchaseService() { return purchaseService; }
    public static AnalyticsService analyticsService() { return analyticsService; }
    public static FavoriteService favoriteService() { return favoriteService; }
    public static MapService mapService() { return mapService; }
}
