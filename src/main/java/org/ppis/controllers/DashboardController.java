package org.ppis.controllers;

import java.io.IOException;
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
import org.ppis.utils.TicketPopup;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DashboardController {

    private ScreeningDAO screeningDAO;
    private MovieDAO movieDAO;
    private HallDAO hallDAO;
    private TicketDAO ticketDAO;

    private Integer activeMovieCount;

    @FXML
    private VBox mainLayout;

    @FXML
    private Label salesValue;
    @FXML
    private Label ticketsValue;
    @FXML
    private Label moviesValue;
    @FXML
    private Label occupancyValue;

    @FXML
    private TableView<ScreeningView> screeningsTable;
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

    public void initialize() {
        screeningDAO = new ScreeningDAO();
        movieDAO = new MovieDAO();
        hallDAO = new HallDAO();
        ticketDAO = new TicketDAO();

        activeMovieCount = 0;

        // Bind table columns to ScreeningView
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
        movieColumn.setCellValueFactory(new PropertyValueFactory<>("movie"));
        hallColumn.setCellValueFactory(new PropertyValueFactory<>("hall"));
        availableSeatsColumn.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        populateTable();
        calculateStats();
    }

    private void populateTable() {
        // Add latest screenings to the table
        ObservableList<ScreeningView> tableData = FXCollections.observableArrayList();
        for (var screening : screeningDAO.getTodaysScreenings()) {
            Movie movie = movieDAO.getMovieById(screening.getMovie_id());
            Hall hall = hallDAO.getHallById(screening.getHall_id());
            ScreeningView screeningView = new ScreeningView(screening, movie, hall);
            tableData.add(screeningView);

            if (screeningView.getStatus().equals("Ongoing")) {
                activeMovieCount++;
            }
        }
        screeningsTable.setItems(tableData);
    }

    private void calculateStats() {
        Float sales = 0f;
        Integer numTickets = 0;
        Integer activeMovies = 0;
        Integer totalSeats = 0;

        for (var screeningView : screeningsTable.getItems()) {
            Screening screening = screeningView.getScreening();
            Integer screeinigId = screening.getId();
            List<Ticket> soldTickets = ticketDAO.getTicketsForScreening(screeinigId);
            for (var ticket : soldTickets) {
                numTickets = numTickets + 1;
                sales = sales + ticket.getPrice();
            }

            if (screeningView.getStatus().equals("Ongoing")) {
                activeMovies = activeMovies + 1;
            }

            Hall hall = hallDAO.getHallById(screening.getHall_id());
            totalSeats = totalSeats + hall.getCapacity();

        }

        salesValue.setText(sales.toString() + "$");
        moviesValue.setText(activeMovies.toString());
        ticketsValue.setText(numTickets.toString());
        if (totalSeats > 0 && numTickets > 0) {
            float occupancy = (float) numTickets / totalSeats * 100f;
            occupancyValue.setText(String.format("%.2f", occupancy) + "%");
        } else {
            occupancyValue.setText("0%");
        }
    }

    public void handleQuickSale() {
        List<Screening> availableSreenings = new ArrayList<>();
        for (var screeningView : screeningsTable.getItems()) {
            String status = screeningView.getStatus();
            if (status.equals("Upcoming")) {
                availableSreenings.add(screeningView.getScreening());
            }
        }

        TicketPopup ticketPopup = new TicketPopup(availableSreenings);

        ticketPopup.showTicketForm();
        calculateStats();
        populateTable();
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

            // After closing, refresh movies table if you have one
            // refreshMoviesTable();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handleScheduleShow() {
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
        populateTable();
    }

    public void handleViewReports() {
        System.out.println("View Reports button clicked");
        // Implement view reports logic here
    }

}
