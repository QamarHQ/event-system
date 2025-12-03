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

        System.out.println("=== INJECTING DEPENDENCIES FOR: " + controller.getClass().getSimpleName() + " ===");
        LOGGER.info("Injecting dependencies for: {}", controller.getClass().getSimpleName());

        if (controller instanceof LoginController) {
            LoginController lc = (LoginController) controller;
            AuthService service = ServiceRegistry.authService();
            System.out.println("Injecting AuthService into LoginController: " + service);
            LOGGER.info("AuthService for LoginController: {}", service);
            lc.setAuthService(service);
        } else if (controller instanceof RegistrationController) {
            RegistrationController rc = (RegistrationController) controller;
            AuthService service = ServiceRegistry.authService();
            LOGGER.info("AuthService for RegistrationController: {}", service);
            rc.setAuthService(service);
        } else if (controller instanceof CustomerDashboardController) {
            CustomerDashboardController cdc = (CustomerDashboardController) controller;
            cdc.setEventService(ServiceRegistry.eventService()); // Re-enabled
            cdc.setPurchaseService(ServiceRegistry.purchaseService()); // Re-enabled
            LOGGER.info("CustomerDashboardController services enabled");
        } else if (controller instanceof CustomerMainController) {
            CustomerMainController cmc = (CustomerMainController) controller;
            cmc.setEventService(ServiceRegistry.eventService());
            cmc.setPurchaseService(ServiceRegistry.purchaseService());
            LOGGER.info("CustomerMainController services enabled");
        } else if (controller instanceof OrganizerDashboardController) {
            OrganizerDashboardController odc = (OrganizerDashboardController) controller;
            odc.setEventService(ServiceRegistry.eventService()); // Re-enabled
            odc.setAnalyticsService(ServiceRegistry.analyticsService()); // Re-enabled
            LOGGER.info("OrganizerDashboardController services enabled");
        } else if (controller instanceof OrganizerEnhancedController) {
            OrganizerEnhancedController oec = (OrganizerEnhancedController) controller;
            oec.setEventService(ServiceRegistry.eventService());
            oec.setAnalyticsService(ServiceRegistry.analyticsService());
            LOGGER.info("OrganizerEnhancedController services enabled");
        } else if (controller instanceof EventFormController) {
            EventFormController efc = (EventFormController) controller;
            efc.setEventService(ServiceRegistry.eventService());
            LOGGER.info("EventFormController service enabled");
        } else if (controller instanceof AnalyticsController) {
            ((AnalyticsController) controller).setAnalyticsService(ServiceRegistry.analyticsService()); // Re-enabled
            LOGGER.info("AnalyticsController service enabled");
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
