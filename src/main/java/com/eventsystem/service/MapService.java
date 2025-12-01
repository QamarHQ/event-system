package com.eventsystem.service;

import javafx.scene.web.WebView;

/**
 * Service interface for map/location operations - implemented by backend team.
 * Frontend controllers call these methods for Google Maps integration.
 * 
 * API INTEGRATION TEAM RESPONSIBILITIES:
 * - TODO: Create MapServiceImpl class
 * - TODO: Obtain Google Maps API key and configure securely
 * - TODO: Implement address geocoding (convert address to lat/lng)
 * - TODO: Generate Google Maps JavaScript API integration
 * - TODO: Add interactive map features (zoom, pan, markers)
 * - TODO: Implement directions API integration
 * - TODO: Add nearby places search (restaurants, parking)
 * - TODO: Handle API rate limiting and error cases
 * 
 * FRONTEND INTEGRATION (ALREADY DONE ✅):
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
