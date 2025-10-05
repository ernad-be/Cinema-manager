package org.ppis.controllers;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.ppis.dao.ActorsDAO;
import org.ppis.dao.DirectorDAO;
import org.ppis.dao.DistributorDAO;
import org.ppis.dao.GenreDAO;
import org.ppis.dao.MovieDAO;
import org.ppis.models.Actor;
import org.ppis.models.ActorCBoxItem;
import org.ppis.models.ActorListView;
import org.ppis.models.Director;
import org.ppis.models.DirectorCBoxItem;
import org.ppis.models.Distributor;
import org.ppis.models.DistributorCBoxItem;
import org.ppis.models.Genre;
import org.ppis.models.GenreCBoxItem;
import org.ppis.models.Movie;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MovieDetailsController {

    @FXML private DialogPane dialogPane;
    @FXML private GridPane gridPane;
    @FXML private TextField titleField;
    @FXML private TextField durationField;
    @FXML private TextField releaseYearField;
    @FXML private ComboBox<GenreCBoxItem> genreComboBox;
    @FXML private ComboBox<DistributorCBoxItem> distributorComboBox;
    @FXML private ComboBox<DirectorCBoxItem> directorComboBox;
    @FXML private TextField posterTextField;
    @FXML private ImageView posterImageView;
    @FXML private ComboBox<ActorCBoxItem> actorComboBox;
    @FXML private ListView<ActorListView> actorsListView;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private File selectedPosterFile;
    private Movie movie;

    private MovieDAO movieDAO;
    private GenreDAO genreDAO;
    private DirectorDAO directorDAO;
    private DistributorDAO distributorDAO;
    private ActorsDAO actorsDAO;

    public void initialize() {
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(10, 10, 10, 10)); 

        movieDAO = new MovieDAO();
        genreDAO = new GenreDAO();
        directorDAO = new DirectorDAO();
        distributorDAO = new DistributorDAO();
        actorsDAO = new ActorsDAO();

        // Load genres into genreComboBox
        for (Genre genre : genreDAO.getAllGenres()) {
            genreComboBox.getItems().add(new GenreCBoxItem(genre.getId(), genre.getName()));
        }

        // Load distributors into distributorComboBox
        for (Distributor distributor : distributorDAO.getAllDistributors()) {
            distributorComboBox.getItems().add(new DistributorCBoxItem(distributor.getId(), distributor.getName()));
        }

        // Load directors into directorComboBox
        for (Director director : directorDAO.getAllDirectors()) {
            directorComboBox.getItems().add(new DirectorCBoxItem(director.getId(), director.getName(), director.getSurname()));
        }

        // Load available actors
        for (Actor actor : actorsDAO.getAllActors()) {
            actorComboBox.getItems().add(new ActorCBoxItem(actor.getId(), actor.getName(), actor.getSurname()));
        }

    }

    public void setMovie(Movie movie) {
        this.movie = movie;
        if (movie != null) {
            titleField.setText(movie.getTitle());
            durationField.setText(String.valueOf(movie.getDuration()));
            releaseYearField.setText(String.valueOf(movie.getReleaseYear()));
            for (GenreCBoxItem item : genreComboBox.getItems()) {
                if (item.getId() == movie.getGenreId()) {
                    genreComboBox.getSelectionModel().select(item);
                    break;
                }
            }

            for (DistributorCBoxItem item : distributorComboBox.getItems()) {
                if (item.getId() == movie.getDistributorId()) {
                    distributorComboBox.getSelectionModel().select(item);
                    break;
                }
            }

            for (DirectorCBoxItem item : directorComboBox.getItems()) {
                if (item.getId() == movie.getDirectorId()) {
                    directorComboBox.getSelectionModel().select(item);
                    break;
                }
            }

            posterTextField.setText(movie.getPosterFileName());

            if (movie.getPosterFileName() != null) {
                selectedPosterFile = new File("posters/" + movie.getPosterFileName());
                if (selectedPosterFile.exists()) {
                    Image posterImage = new Image(selectedPosterFile.toURI().toString());
                    posterImageView.setImage(posterImage);
                }
                else {
                    selectedPosterFile = new File("posters/no-poster-available.png");
                    Image posterImage = new Image(selectedPosterFile.toURI().toString());
                    posterImageView.setImage(posterImage);
                }
            }

            ObservableList<ActorListView> actorsList = FXCollections.observableArrayList();

            for (Actor actor : actorsDAO.getActorsByMovieId(movie.getId())) {
                actorsList.add(new ActorListView(actor.getId(), actor.getName(), actor.getSurname()));
            }

            actorsListView.setItems(actorsList);
        }
    }

    public Movie getMovie() {
        movie.setTitle(titleField.getText());
        movie.setDuration(Integer.parseInt(durationField.getText()));
        movie.setReleaseYear(Integer.parseInt(releaseYearField.getText()));
        movie.setGenreId(genreComboBox.getValue().getId());
        movie.setDistributorId(distributorComboBox.getValue().getId());
        movie.setDirectorId(directorComboBox.getValue().getId());
        if (selectedPosterFile != null) {
            movie.setPosterFileName(selectedPosterFile.getName());
        }
        movie.setActors(getActors());

        return movie;
    }

    public List<Integer> getActors() {
        List<ActorListView> actorsList = actorsListView.getItems();

        List<Integer> actorIDs = new ArrayList<>();
         
        for (var actorView : actorsList) {
            Integer actorID = actorView.getId();
            actorIDs.add(actorID);
        }

        return actorIDs;
    }

    @FXML
    private void handleChoosePoster() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            selectedPosterFile = file;
            posterTextField.setText(file.getName()); // only show name
            Image posterImage = new Image(selectedPosterFile.toURI().toString());
            posterImageView.setImage(posterImage);
        }
    }

    @FXML
    private void handleAddActor() {
        ActorCBoxItem selectedActor = actorComboBox.getValue();
        if (selectedActor != null) {
            ObservableList<ActorListView> currentActors = actorsListView.getItems();
            boolean alreadyAdded = currentActors.stream()
                .anyMatch(actor -> actor.getId().equals(selectedActor.getId()));
            if (!alreadyAdded) {
                currentActors.add(new ActorListView(selectedActor.getId(), selectedActor.getName(), selectedActor.getSurname()));
                actorsListView.setItems(currentActors);
            }
        }
    }

    @FXML
    private void handleRemoveSelectedActor() {
        // Get selected actor from the ListView
        ActorListView selectedActor = actorsListView.getSelectionModel().getSelectedItem();
        if (selectedActor != null) {
            ObservableList<ActorListView> currentActors = actorsListView.getItems();
            currentActors.removeIf(actor -> actor.getId().equals(selectedActor.getId()));
            actorsListView.setItems(currentActors);
        }
    }

}
