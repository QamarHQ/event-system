package com.eventsystem.config;

import com.eventsystem.controller.*;
import com.eventsystem.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles dependency injection for controllers.
 */
public final class ControllerInjector {

    private static final Logger LOGGER = LoggerFactory.getLogger(ControllerInjector.class);

    private ControllerInjector() {
        // Utility class
    }

    public static void injectDependencies(Object controller) {
        if (controller == null) {
            LOGGER.warn("Cannot inject dependencies into null controller");
            return;
        }

        LOGGER.info("Injecting dependencies for: {}", controller.getClass().getSimpleName());

        if (controller instanceof LoginController) {
            LoginController lc = (LoginController) controller;
            AuthService service = ServiceRegistry.authService();
            LOGGER.info("AuthService for LoginController: {}", service);
            lc.setAuthService(service);
        } else if (controller instanceof RegistrationController) {
            RegistrationController rc = (RegistrationController) controller;
            AuthService service = ServiceRegistry.authService();
            LOGGER.info("AuthService for RegistrationController: {}", service);
            rc.setAuthService(service);
        } else if (controller instanceof CustomerDashboardController) {
            CustomerDashboardController cdc = (CustomerDashboardController) controller;
            cdc.setEventService(ServiceRegistry.eventService());
            cdc.setPurchaseService(ServiceRegistry.purchaseService());
        } else if (controller instanceof OrganizerDashboardController) {
            OrganizerDashboardController odc = (OrganizerDashboardController) controller;
            odc.setEventService(ServiceRegistry.eventService());
            odc.setAnalyticsService(ServiceRegistry.analyticsService());
        } else if (controller instanceof EventFormController) {
            ((EventFormController) controller).setEventService(ServiceRegistry.eventService());
        } else if (controller instanceof AnalyticsController) {
            ((AnalyticsController) controller).setAnalyticsService(ServiceRegistry.analyticsService());
        } else if (controller instanceof MapViewController) {
            ((MapViewController) controller).setMapService(ServiceRegistry.mapService());
        } else if (controller instanceof FavoritesController) {
            ((FavoritesController) controller).setFavoriteService(ServiceRegistry.favoriteService());
        } else if (controller instanceof PurchaseHistoryController) {
            ((PurchaseHistoryController) controller).setPurchaseService(ServiceRegistry.purchaseService());
        }

        LOGGER.debug("Injected dependencies for controller: {}", controller.getClass().getSimpleName());
    }
}
