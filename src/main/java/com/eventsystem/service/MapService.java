package com.eventsystem.service;

import javafx.scene.web.WebView;

/**
 * Service interface for map/location operations - implemented by backend team.
 * Frontend controllers call these methods for Google Maps integration.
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
