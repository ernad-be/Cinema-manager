package org.ppis.controllers;

import java.io.IOException;
import java.util.List;

import org.ppis.dao.ActorsDAO;
import org.ppis.dao.DistributorDAO;
import org.ppis.dao.GenreDAO;
import org.ppis.dao.MovieDAO;
import org.ppis.models.ActorCBoxItem;
import org.ppis.models.DistributorCBoxItem;
import org.ppis.models.GenreCBoxItem;
import org.ppis.models.Movie;
import org.ppis.utils.MovieCarousel;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MoviesController {

    private MovieDAO movieDAO;
    private GenreDAO genreDAO;
    private ActorsDAO actorsDAO;
    private DistributorDAO distributorDAO;

    MovieCarousel movieCarousel;

    @FXML
    private VBox mainLayout;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<GenreCBoxItem> genreFilter;
    @FXML
    private ComboBox<ActorCBoxItem> actorFilter;
    @FXML
    private ComboBox<DistributorCBoxItem> distributorFilter;

    public void initialize() {
        movieDAO = new MovieDAO();
        genreDAO = new GenreDAO();
        actorsDAO = new ActorsDAO();
        distributorDAO = new DistributorDAO();

        movieCarousel = new MovieCarousel();
        movieCarousel.loadMovies(movieDAO.getAllMovies(), "posters/");

        // Add movieCarousel to the UI layout
        mainLayout.getChildren().add(movieCarousel);

        // Add genres
        genreFilter.getItems().add(new GenreCBoxItem(-1, "All Genres"));
        for (var genre : genreDAO.getAllGenres()) {
            genreFilter.getItems().add(new GenreCBoxItem(genre.getId(), genre.getName()));
        }

        // Add actors
        actorFilter.getItems().add(new ActorCBoxItem(-1, "All Actors", ""));
        for (var actor : actorsDAO.getAllActors()) {
            actorFilter.getItems().add(new ActorCBoxItem(actor.getId(), actor.getName(), actor.getSurname()));
        }

        // Add distributors
        distributorFilter.getItems().add(new DistributorCBoxItem(-1, "All Distributors"));
        for (var distributor : distributorDAO.getAllDistributors()) {
            distributorFilter.getItems().add(new DistributorCBoxItem(distributor.getId(), distributor.getName()));
        }

        // Search as you type
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            List<Movie> movies = movieDAO.searchMoviesByName(newText);
            movieCarousel.loadMovies(movies, "posters/");
        });

    }

    public void handleAddMovie() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/ppis/widgets/addMovieDialog.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add New Movie");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL); // Block until closed

            stage.setResizable(false);
            stage.setMinWidth(400);
            stage.setMinHeight(400);

            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }

        // Refresh movie list after adding a new movie
        movieCarousel.loadMovies(movieDAO.getAllMovies(), "posters/");

        // Clear filters
        genreFilter.getSelectionModel().clearSelection();
        distributorFilter.getSelectionModel().clearSelection();
        searchField.clear();
    }

    public void handleApplyFilters() {
        Integer genreID = -1;
        if (genreFilter.getValue() != null) {
            genreID = genreFilter.getValue().getId();
        }

        Integer actorID = -1;
        if (actorFilter.getValue() != null) {
            actorID = actorFilter.getValue().getId();
        }

        Integer distributorID = -1;
        if (distributorFilter.getValue() != null) {
            distributorID = distributorFilter.getValue().getId();
        }

        movieCarousel.loadMovies(movieDAO.getFilteredMovies(genreID, distributorID, actorID), "posters/");

        // Clear search field
        searchField.clear();

    }

    public void handleClearFilters() {
        genreFilter.getSelectionModel().clearSelection();
        distributorFilter.getSelectionModel().clearSelection();

        movieCarousel.loadMovies(movieDAO.getAllMovies(), "posters/");
    }

}
