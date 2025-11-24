package com.eventsystem.service.impl;

import com.eventsystem.service.MapService;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Minimal Google Maps embed helper.
 */
public class GoogleMapsService implements MapService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleMapsService.class);

    private final String apiKey;

    public GoogleMapsService(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public void loadMapForAddress(WebView webView, String address) {
        if (address == null || address.isBlank()) {
            LOGGER.warn("Map load skipped due to empty address");
            return;
        }
        String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);
        String mapUrl = "https://www.google.com/maps/embed/v1/place?key=" + apiKey + "&q=" + encodedAddress;
        WebEngine engine = webView.getEngine();
        engine.load(mapUrl);
    }
}
