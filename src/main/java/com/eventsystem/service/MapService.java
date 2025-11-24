package com.eventsystem.service;

import javafx.scene.web.WebView;

/**
 * Integrates third-party map rendering inside JavaFX.
 */
public interface MapService {

    void loadMapForAddress(WebView webView, String address);
}
