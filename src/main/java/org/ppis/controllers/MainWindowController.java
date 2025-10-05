package org.ppis.controllers;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;


public class MainWindowController {
    @FXML
    private StackPane contentArea;
    @FXML
    private Label nameLabel;

    @FXML
    public void initialize() {
        // Load default view when app starts
        loadView("/org/ppis/views/dashboard.fxml");
    }

    @FXML
    protected void showDashboard() {
        loadView("/org/ppis/views/dashboard.fxml");
    }

    @FXML
    protected void showProjections() {
        loadView("/org/ppis/views/screenings.fxml");
    }

    @FXML
    protected void showMovies() {
        loadView("/org/ppis/views/movies.fxml");
    }

    @FXML
    protected void showHalls() {
        loadView("/org/ppis/views/halls.fxml");
    }

    @FXML
    protected void showReservations() {
        loadView("/org/ppis/views/reservations.fxml");
    }

    @FXML
    protected void showSettings() {
        loadView("/org/ppis/views/settings.fxml");
    }



    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(loader.load());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}