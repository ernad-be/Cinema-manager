package org.ppis.controllers;

import java.io.IOException;
import java.util.List;

import org.ppis.dao.HallDAO;
import org.ppis.dao.MovieDAO;
import org.ppis.dao.ScreeningDAO;
import org.ppis.models.HallCBoxItem;
import org.ppis.models.MovieCBoxItem;
import org.ppis.models.Screening;
import org.ppis.models.ScreeningView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.scene.control.TableView;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ScreeningsController {

    private ScreeningDAO screeningDAO;
    private MovieDAO movieDAO;
    private HallDAO hallDAO;

    @FXML
    private ComboBox<MovieCBoxItem> movieFilter;
    @FXML
    private ComboBox<HallCBoxItem> hallFilter;
    @FXML
    private ComboBox<String> statusFilter;
    @FXML
    private DatePicker dateFilterFrom;
    @FXML
    private DatePicker dateFilterTo;

    @FXML
    private TableView<ScreeningView> screeningsTable;
    @FXML
    private TableColumn<ScreeningView, String> dateColumn;
    @FXML
    private TableColumn<ScreeningView, String> timeColumn;
    @FXML
    private TableColumn<ScreeningView, String> movieColumn;
    @FXML
    private TableColumn<ScreeningView, String> hallColumn;
    @FXML
    private TableColumn<ScreeningView, String> availableSeatsColumn;
    @FXML
    private TableColumn<ScreeningView, String> statusColumn;

    @FXML
    private Label totalProjectionsLabel;
    @FXML
    private Label todayProjectionsLabel;
    @FXML
    private Label avgOccupancyLabel;

    public void initialize() {
        // Initialization code here
        screeningDAO = new ScreeningDAO();
        movieDAO = new MovieDAO();
        hallDAO = new HallDAO();

        // Add movies to movieFilter
        movieFilter.getItems().add(new MovieCBoxItem(-1, "All Movies"));
        for (var movie : movieDAO.getAllMovies()) {
            movieFilter.getItems().add(new MovieCBoxItem(movie.getId(), movie.getTitle()));
        }
        movieFilter.getSelectionModel().selectFirst();

        // Add halls to hallFilter
        hallFilter.getItems().add(new HallCBoxItem(-1, "All Halls"));
        for (var hall : hallDAO.getAllHalls()) {
            hallFilter.getItems().add(new HallCBoxItem(hall.getId(), hall.getName()));
        }
        hallFilter.getSelectionModel().selectFirst();

        // Add status options to statusFilter
        statusFilter.getItems().addAll("All Statuses", "Upcoming", "Ongoing", "Completed");
        statusFilter.getSelectionModel().selectFirst();
        

        // Bind table columns to ScreeningView
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
        movieColumn.setCellValueFactory(new PropertyValueFactory<>("movie"));
        hallColumn.setCellValueFactory(new PropertyValueFactory<>("hall"));
        availableSeatsColumn.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        addScreeningsToTable(screeningDAO.getAllScreenings());

    }

    private void addScreeningsToTable(List<Screening> screenings) {
        ObservableList<ScreeningView> tableData = FXCollections.observableArrayList();

        for (var screening : screenings) {
            var movie = movieDAO.getMovieById(screening.getMovie_id());
            var hall = hallDAO.getHallById(screening.getHall_id());
            var screeningView = new ScreeningView(screening, movie, hall);
            tableData.add(screeningView);
        }

        screeningsTable.setItems(tableData);

        updateStatusInfo();
    }

    public void handleAddProjection() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/ppis/widgets/scheduleScreeningDialog.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Schedule Screening");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL); // Block until closed

            stage.setResizable(false);
            stage.setMinWidth(400);
            stage.setMinHeight(400);

            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
        addScreeningsToTable(screeningDAO.getAllScreenings());
        updateStatusInfo();
    }


    public void handleCancelProjection() {
        ScreeningView selectedScreening = screeningsTable.getSelectionModel().getSelectedItem();
        if (selectedScreening != null) {
            String s = selectedScreening.getStatus();
            if (s.equals("Upcoming")) {
                screeningDAO.deleteScreening(selectedScreening.getScreening());
                addScreeningsToTable(screeningDAO.getAllScreenings());
                updateStatusInfo();
            }
            else {
                new Alert(Alert.AlertType.WARNING, String.format("Screening is already %s", s)).showAndWait();
            }
        }
    }

    public void handleExportProjections() {
        System.out.println("Export button clicked");
        // Implement export logic here
    }

    public void handleApplyFilters() {
        Integer movieID = -1;
        if (movieFilter.getValue() != null) {
            movieID = movieFilter.getValue().getId();
        }

        Integer hallID = -1;
        if (hallFilter.getValue() != null) {
            hallID = hallFilter.getValue().getId();
        }

        String lowerDate = null;
        if (dateFilterFrom.getValue() != null) {
            lowerDate = dateFilterFrom.getValue().toString();
        }

        String upperDate = null;
        if (dateFilterTo.getValue() != null) {
            upperDate = dateFilterTo.getValue().toString();
        }

        String status = statusFilter.getValue();

        addScreeningsToTable(screeningDAO.getFilteredScreenings(movieID, hallID, lowerDate, upperDate, status));
    }

    public void handleClearFilters() {
        movieFilter.getSelectionModel().selectFirst();
        hallFilter.getSelectionModel().selectFirst();
        statusFilter.getSelectionModel().selectFirst();
        dateFilterFrom.setValue(null);
        dateFilterTo.setValue(null);    
        addScreeningsToTable(screeningDAO.getAllScreenings());
    }

    private void updateStatusInfo() {
        Integer totalProjectons = screeningsTable.getItems().size();
        totalProjectionsLabel.setText("Total Projections: " + totalProjectons);

        Integer todayProjections = (int) screeningsTable.getItems().stream()
            .filter(s -> s.getDate().equals(java.time.LocalDate.now().toString()))
            .count();
        todayProjectionsLabel.setText("Today's Projections: " + todayProjections);

        Double avgOccupancy = screeningsTable.getItems().stream()
            .mapToDouble(s -> {
                try {
                    Integer availableSeats = s.getAvailableSeats();
                    Integer hallCapacity = s.getHallCapacity();
                    return (double) (hallCapacity - availableSeats) / hallCapacity ;
                } catch (Exception e) {
                    return 0.0;
                }
            })
            .average()
            .orElse(0.0) * 100.0;

        avgOccupancyLabel.setText(String.format("Avg. Occupancy: %.2f%%", avgOccupancy));

    }
    
}
