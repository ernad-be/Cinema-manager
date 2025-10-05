package org.ppis.controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.ppis.dao.HallDAO;
import org.ppis.dao.MovieDAO;
import org.ppis.dao.ScreeningDAO;
import org.ppis.models.Hall;
import org.ppis.models.HallCBoxItem;
import org.ppis.models.Movie;
import org.ppis.models.MovieCBoxItem;
import org.ppis.models.Screening;
import org.ppis.utils.TimePicker;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class ScheduleScreeningController {

    private ScreeningDAO screeningDAO;
    private MovieDAO movieDAO;
    private HallDAO hallDAO;

    @FXML private GridPane formGrid;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<MovieCBoxItem> movieComboBox;
    @FXML private ComboBox<HallCBoxItem> hallComboBox;
    @FXML private Button cancelButton;
    @FXML private Button saveButton;

    private TimePicker timePicker;



    @FXML
    public void initialize() {
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(10, 10, 10, 10)); 

        screeningDAO = new ScreeningDAO();
        movieDAO = new MovieDAO();
        hallDAO = new HallDAO();

        for (var movie : movieDAO.getAllMovies()) {
            movieComboBox.getItems().add(new MovieCBoxItem(movie.getId(), movie.getTitle()));
        }

        for (var hall : hallDAO.getAllHalls()) {
            hallComboBox.getItems().add(new HallCBoxItem(hall.getId(), hall.getName()));
        }

        // Disable all past dates
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee;"); // Optional gray-out style
                }
            }
        }); 

        timePicker = new TimePicker();
        timePicker.setLowerLimit(LocalTime.now());
        formGrid.add(timePicker, 1, 3);

    }

    public void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    public void handleSave() {
        HallCBoxItem hall_item = hallComboBox.getValue();
        if (hall_item == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a hall!").showAndWait();
            return;
        }
        int hall_id = hall_item.getId();
        Hall hall = hallDAO.getHallById(hall_id);

        MovieCBoxItem movie_item = movieComboBox.getValue();
        if (movie_item == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a movie!").showAndWait();
            return;
        }

        int movie_id = movie_item.getId();
        Movie movie = movieDAO.getMovieById(movie_id);
        int movie_duration = movie.getDuration();

        LocalDate date = datePicker.getValue();
        LocalTime startTime = timePicker.getTime();
        LocalTime endTime = startTime.plusMinutes(movie_duration);

        // Combine with LocalDateTime
        LocalDateTime startDateTime = LocalDateTime.of(date, startTime);
        LocalDateTime endDateTime = LocalDateTime.of(date, endTime);

        if (!screeningDAO.isHallAvailable(hall_id, startDateTime, endDateTime)) {
            new Alert(Alert.AlertType.WARNING, "Selected hall reserved in the given time interval").showAndWait();
            return;
        }

        Screening newScreening = new Screening();
        newScreening.setHall_id(hall_id);
        newScreening.setMovie_id(movie_id);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String startStr = startDateTime.format(formatter);
        newScreening.setDate_time(startStr);

        screeningDAO.insertScreening(newScreening);

        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }

}
