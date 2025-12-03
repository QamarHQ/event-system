package com.eventsystem.service;

import javafx.scene.web.WebView;

/**
 * Service interface for map/location operations - implemented by backend team.
 * Frontend controllers call these methods for Google Maps integration.
 * 
 * IMPLEMENTATION STATUS:
 * - ✅ Created GoogleMapsService class
 * - ✅ Basic URL generation for search and directions
 * - ✅ Simple address validation
 * - ✅ Placeholder WebView integration
 * - Advanced features pending: API key integration, geocoding, JavaScript SDK, interactive maps
 * 
 * FRONTEND INTEGRATION (DONE ✅):
 * - MapViewController displays WebView with map content
 * - CustomerEventDetailsController embeds mini-map
 * - Navigation buttons call service methods
 */
public interface MapService {

    // Load map in WebView
    void loadMapForAddress(WebView webView, String address);
    
    // Map URL generation  
    String generateMapUrl(String address);
    String generateDirectionsUrl(String fromAddress, String toAddress);
    
    // Location validation
    boolean isValidAddress(String address);
}
