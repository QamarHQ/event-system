package com.eventsystem.controller;

import com.eventsystem.model.Event;
import com.eventsystem.service.FavoriteService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Displays customer saved events.
 */
public class FavoritesController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FavoritesController.class);

    @FXML
    private ListView<Event> favoritesListView;

    private final ObservableList<Event> favorites = FXCollections.observableArrayList();

    private FavoriteService favoriteService;
    private long customerId;

    public void initialize() {
        favoritesListView.setItems(favorites);
    }

    public void setFavoriteService(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
        reloadFavorites();
    }

    @FXML
    public void onRemoveFavorite() {
        Event selected = favoritesListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            favoriteService.removeFavorite(customerId, selected.getId());
            reloadFavorites();
        } catch (SQLException ex) {
            LOGGER.error("Unable to remove favorite", ex);
        }
    }

    private void reloadFavorites() {
        if (favoriteService == null) {
            LOGGER.warn("FavoriteService not injected");
            return;
        }
        try {
            List<Event> data = favoriteService.getFavorites(customerId);
            favorites.setAll(data);
        } catch (SQLException ex) {
            LOGGER.error("Unable to load favorites", ex);
        }
    }
}
