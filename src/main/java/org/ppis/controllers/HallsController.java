package org.ppis.controllers;

import java.util.ArrayList;
import java.util.List;

import org.ppis.dao.HallDAO;
import org.ppis.dao.MovieDAO;
import org.ppis.dao.ScreeningDAO;
import org.ppis.dao.TicketDAO;
import org.ppis.models.Hall;
import org.ppis.models.Movie;
import org.ppis.models.Screening;
import org.ppis.models.ScreeningView;
import org.ppis.models.Ticket;
import org.ppis.utils.HallLayout;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.Light;
import javafx.scene.layout.VBox;

public class HallsController {

    private HallDAO hallDAO;
    private MovieDAO movieDAO;
    private ScreeningDAO screeningDAO;
    private TicketDAO ticketDAO;

    @FXML
    private VBox mainLayout;
    @FXML
    private TableView<Hall> hallsTable;
    @FXML
    private TableColumn<Hall, String> nameColumn;
    @FXML
    private TableColumn<Hall, Integer> capacityColumn;

    @FXML
    private TableView<ScreeningView> screeningsTable;
    @FXML
    private TableColumn<ScreeningView, String> dateColumn;
    @FXML
    private TableColumn<ScreeningView, String> timeColumn;
    @FXML
    private TableColumn<ScreeningView, String> movieColumn;
    @FXML
    private TableColumn<ScreeningView, String> availableSeatsColumn;

    private HallLayout hallLayoutWidget;

    public void initialize() {
        hallDAO = new HallDAO();
        movieDAO = new MovieDAO();
        screeningDAO = new ScreeningDAO();
        ticketDAO = new TicketDAO();

        // Bind table columns to Hall properties
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity")); 

        ObservableList<Hall> hallTableData = FXCollections.observableArrayList(hallDAO.getAllHalls());
        hallsTable.setItems(hallTableData);


        hallsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                handleHallSelected();
            }
        });

        screeningsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                handleScreeningSelected();
            }
        });

        // Bind table columns to Screening properties
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
        movieColumn.setCellValueFactory(new PropertyValueFactory<>("movie"));
        availableSeatsColumn.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));

        hallLayoutWidget = new HallLayout(0);
        mainLayout.getChildren().add(hallLayoutWidget);

    }

    public void handleHallSelected() {
        Hall selectedHall = hallsTable.getSelectionModel().getSelectedItem();
        if (selectedHall != null) {
            ObservableList<ScreeningView> screeningViews = FXCollections.observableArrayList();
            for (var screening : screeningDAO.getScreeningsByHallID(selectedHall.getId())) {
                Movie movie = movieDAO.getMovieById(screening.getMovie_id());
                screeningViews.add(new ScreeningView(screening, movie, selectedHall));
               }
            screeningsTable.setItems(screeningViews);

            hallLayoutWidget.populateLayout(selectedHall.getCapacity());
        }

    }

    public void handleScreeningSelected() {
        ScreeningView selectedScreening = screeningsTable.getSelectionModel().getSelectedItem();
        if (selectedScreening != null) {
            int screeningID = selectedScreening.getScreening().getId();
            List<Integer> usedSeats = new ArrayList<>();

            for (var ticket : ticketDAO.getTicketsForScreening(screeningID)) {
                usedSeats.add(ticket.getSeatNum());
            }

            hallLayoutWidget.setUsedSeats(usedSeats);
        }
    }

}
