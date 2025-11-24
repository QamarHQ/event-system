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
 * Simple service locator for wiring controllers without a full DI container.
 */
public final class AppContext {

    private static final UserRepository USER_REPOSITORY = new JdbcUserRepository();
    private static final EventRepository EVENT_REPOSITORY = new JdbcEventRepository();
    private static final PurchaseRepository PURCHASE_REPOSITORY = new JdbcPurchaseRepository();
    private static final FavoriteRepository FAVORITE_REPOSITORY = new JdbcFavoriteRepository();

    private static final AuthService AUTH_SERVICE = new DefaultAuthService(USER_REPOSITORY);
    private static final EventService EVENT_SERVICE = new DefaultEventService(EVENT_REPOSITORY);
    private static final PurchaseService PURCHASE_SERVICE = new DefaultPurchaseService(PURCHASE_REPOSITORY);
    private static final AnalyticsService ANALYTICS_SERVICE = new DefaultAnalyticsService(PURCHASE_REPOSITORY);
    private static final FavoriteService FAVORITE_SERVICE = new DefaultFavoriteService(FAVORITE_REPOSITORY, EVENT_REPOSITORY);
    private static final MapService MAP_SERVICE = new GoogleMapsService("REPLACE_WITH_API_KEY");

    private AppContext() {
        // Utility class
    }

    public static AuthService authService() {
        return AUTH_SERVICE;
    }

    public static EventService eventService() {
        return EVENT_SERVICE;
    }

    public static PurchaseService purchaseService() {
        return PURCHASE_SERVICE;
    }

    public static AnalyticsService analyticsService() {
        return ANALYTICS_SERVICE;
    }

    public static FavoriteService favoriteService() {
        return FAVORITE_SERVICE;
    }

    public static MapService mapService() {
        return MAP_SERVICE;
    }
}
