package org.ppis.controllers;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.ppis.dao.DirectorDAO;
import org.ppis.dao.DistributorDAO;
import org.ppis.dao.GenreDAO;
import org.ppis.dao.MovieDAO;
import org.ppis.models.DirectorCBoxItem;
import org.ppis.models.DistributorCBoxItem;
import org.ppis.models.GenreCBoxItem;
import org.ppis.models.Movie;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;


public class AddMovieController {

    @FXML private GridPane formGrid;
    @FXML private TextField titleField;
    @FXML private TextField durationField;
    @FXML private TextField releaseYearField;
    @FXML private ComboBox<GenreCBoxItem> genreComboBox;
    @FXML private ComboBox<DistributorCBoxItem> distributorComboBox;
    @FXML private ComboBox<DirectorCBoxItem> directorComboBox;
    @FXML private TextField posterPathField;
    @FXML private Button browseButton;

    private MovieDAO movieDAO;
    private GenreDAO genreDAO;
    private DistributorDAO distributorDAO;
    private DirectorDAO directorDAO;

    private File posterImage;

    Path destinationDir = Paths.get("posters");

    @FXML
    public void initialize() {
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(10, 10, 10, 10)); 

        movieDAO = new MovieDAO();
        genreDAO = new GenreDAO();
        distributorDAO = new DistributorDAO();
        directorDAO = new DirectorDAO();

        // Load combo data from DB
        for (var genre : genreDAO.getAllGenres()) {
            genreComboBox.getItems().add(new GenreCBoxItem(genre.getId(), genre.getName()));
        }
        for (var distributor : distributorDAO.getAllDistributors()) {
            distributorComboBox.getItems().add(new DistributorCBoxItem(distributor.getId(), distributor.getName()));
        }
        for (var director : directorDAO.getAllDirectors()) {
            directorComboBox.getItems().add(new DirectorCBoxItem(director.getId(), director.getName(), director.getSurname()));
        }
    }

    @FXML
    private void handleSave() {
        String title = titleField.getText();
        int duration = Integer.parseInt(durationField.getText());
        int releaseYear = Integer.parseInt(releaseYearField.getText());
        Integer selectedGenreID = genreComboBox.getValue().getId();
        Integer selectedDistributorID = distributorComboBox.getValue().getId();
        Integer selectedDirectorID = directorComboBox.getValue().getId();

        Movie newMovie = new Movie();
        newMovie.setTitle(title);
        newMovie.setDuration(duration);
        newMovie.setReleaseYear(releaseYear);
        newMovie.setGenreId(selectedGenreID);
        newMovie.setDistributorId(selectedDistributorID);
        newMovie.setDirectorId(selectedDirectorID);

        if (posterImage != null && posterImage.exists()) {
            // Ensure destination directory exists
            try {
                java.nio.file.Files.createDirectories(destinationDir);
                Path destination = destinationDir.resolve(posterImage.getName());
                java.nio.file.Files.copy(posterImage.toPath(), destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                newMovie.setPosterFileName(posterImage.getName());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (newMovie.getPosterFileName() == null) {
            newMovie.setPosterFileName("default_poster.png"); // or any default image name
        }
        
        movieDAO.addMovie(newMovie);

        posterImage = null;

    }

    @FXML
    private void handleCancel() {
        // Close window or clear fields
        titleField.clear();
        durationField.clear();
        releaseYearField.clear();
        genreComboBox.setValue(null);
        distributorComboBox.setValue(null);
        directorComboBox.setValue(null);
    }

    @FXML
    private void handleBrowse() {
        // Open file chooser dialog
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

        File selectedFile = fileChooser.showOpenDialog(this.formGrid.getScene().getWindow());
        if (selectedFile != null) {
            // Destination folder (make sure it exists)
            //Path destinationDir = Paths.get("posters");
            //Files.createDirectories(destinationDir);

            // Destination file
            //Path destination = destinationDir.resolve(selectedFile.getName());

            // Copy file
            //Files.copy(selectedFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

            // Save only filename in DB
            //movie.setPosterFileName(selectedFile.getName());

            posterPathField.setText(selectedFile.getName());
            posterImage = selectedFile;
            
        }
    }
}



