package com.eventsystem.controller;

import com.eventsystem.service.MapService;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.web.WebView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Embeds Google Maps (or similar) within the JavaFX application.
 */
public class MapViewController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MapViewController.class);

    @FXML
    private TextField addressField;

    @FXML
    private WebView mapView;

    private MapService mapService;

    public void setMapService(MapService mapService) {
        this.mapService = mapService;
    }

    @FXML
    public void onLoadMap() {
        if (mapService == null) {
            LOGGER.warn("MapService not injected");
            return;
        }
        mapService.loadMapForAddress(mapView, addressField.getText());
    }
}
