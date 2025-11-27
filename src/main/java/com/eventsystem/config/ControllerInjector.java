package com.eventsystem.config;

import com.eventsystem.controller.*;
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
            return;
        }

        if (controller instanceof LoginController) {
            ((LoginController) controller).setAuthService(AppContext.authService());
        } else if (controller instanceof RegistrationController) {
            ((RegistrationController) controller).setAuthService(AppContext.authService());
        } else if (controller instanceof CustomerDashboardController) {
            CustomerDashboardController cdc = (CustomerDashboardController) controller;
            cdc.setEventService(AppContext.eventService());
            cdc.setPurchaseService(AppContext.purchaseService());
        } else if (controller instanceof OrganizerDashboardController) {
            OrganizerDashboardController odc = (OrganizerDashboardController) controller;
            odc.setEventService(AppContext.eventService());
            odc.setAnalyticsService(AppContext.analyticsService());
        } else if (controller instanceof EventFormController) {
            ((EventFormController) controller).setEventService(AppContext.eventService());
        } else if (controller instanceof AnalyticsController) {
            ((AnalyticsController) controller).setAnalyticsService(AppContext.analyticsService());
        } else if (controller instanceof MapViewController) {
            ((MapViewController) controller).setMapService(AppContext.mapService());
        } else if (controller instanceof FavoritesController) {
            ((FavoritesController) controller).setFavoriteService(AppContext.favoriteService());
        } else if (controller instanceof PurchaseHistoryController) {
            ((PurchaseHistoryController) controller).setPurchaseService(AppContext.purchaseService());
        }

        LOGGER.debug("Injected dependencies for controller: {}", controller.getClass().getSimpleName());
    }
}
