package org.ppis.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.ppis.dao.CustomerDAO;
import org.ppis.dao.HallDAO;
import org.ppis.dao.MovieDAO;
import org.ppis.dao.ReservationDAO;
import org.ppis.dao.ScreeningDAO;
import org.ppis.dao.TicketDAO;
import org.ppis.models.Customer;
import org.ppis.models.Movie;
import org.ppis.models.Hall;
import org.ppis.models.Reservation;
import org.ppis.models.ReservationView;
import org.ppis.models.Screening;
import org.ppis.models.Ticket;
import org.ppis.models.TicketView;
import org.ppis.utils.TicketPopup;

import javafx.collections.FXCollections;
import javafx.collections.ObservableArray;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.transform.Scale;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ReservationsController {
    
    private ScreeningDAO screeningDAO;
    private MovieDAO movieDAO;
    private HallDAO hallDAO;
    private ReservationDAO reservationDAO;
    private CustomerDAO customerDAO;
    private TicketDAO ticketDAO;

    @FXML
    private ComboBox<String> filterByStatusCBox;

    @FXML
    private TableView<ReservationView> reservationsTable;
    @FXML
    private TableColumn<ReservationView, String> customer;
    @FXML
    private TableColumn<ReservationView, String> dateTime;
    @FXML
    private TableColumn<ReservationView, String> status;

    @FXML
    private TableView<TicketView> detailsTable;
    @FXML
    private TableColumn<TicketView, String> dateTimeColumn;
    @FXML
    private TableColumn<TicketView, String> movieColumn;
    @FXML
    private TableColumn<TicketView, String> hallColumn;
    @FXML
    private TableColumn<TicketView, String> priceColumn;

    public void initialize() {
        // Initialization code here
        screeningDAO = new ScreeningDAO();
        movieDAO = new MovieDAO();
        hallDAO = new HallDAO();
        reservationDAO = new ReservationDAO();
        customerDAO = new CustomerDAO();
        ticketDAO = new TicketDAO();

        filterByStatusCBox.getItems().addAll("All", "Pending", "Confirmed", "Canceled");

        // Bind table columns to ReservationsView
        customer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        dateTime.setCellValueFactory(new PropertyValueFactory<>("dateTime"));
        status.setCellValueFactory(new PropertyValueFactory<>("status"));

        addReservationsToTable(reservationDAO.getAllReservations());

        // Bind table columns to TicketView
        dateTimeColumn.setCellValueFactory(new PropertyValueFactory<>("dateTime"));
        movieColumn.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        hallColumn.setCellValueFactory(new PropertyValueFactory<>("hallName"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        reservationsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                handleReservationSelected();
            }
        });

        filterByStatusCBox.setOnAction(e -> {filterReservations();});

    }

    private void addReservationsToTable(List<Reservation> reservations) {
        ObservableList<ReservationView> tableData = FXCollections.observableArrayList();

        for (Reservation r : reservations) {
            Customer c = customerDAO.getCustomerByID(r.getCustomerId());
            ReservationView reservationsView = new ReservationView(r, c);
            tableData.add(reservationsView);
        }

        reservationsTable.setItems(tableData);

    }

    private void filterReservations() {
        String status = filterByStatusCBox.getSelectionModel().getSelectedItem();
        if (status == null || status == "All"){
            addReservationsToTable(reservationDAO.getAllReservations());
        }
        else {
            addReservationsToTable(reservationDAO.getReservationsByStatus(status));
        }
    }

    public void handleReservationSelected() {
        ReservationView selectedReservationView = reservationsTable.getSelectionModel().getSelectedItem();
        if (selectedReservationView != null) {
            Reservation selectedReservation = selectedReservationView.getReservation();

            ObservableList<TicketView> tickets = FXCollections.observableArrayList();
            for (var ticket : ticketDAO.getTicketsForReservation(selectedReservation.getId())) {
                Screening s = screeningDAO.getScreeningById(ticket.getScreeningID());
                Movie m = movieDAO.getMovieById(s.getMovie_id());
                Hall h = hallDAO.getHallById(s.getHall_id());

                tickets.add(new TicketView(ticket, s, m, h));
            }

            detailsTable.setItems(tickets);
        }
    }

    public void handleNewReservation() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/ppis/widgets/newReservationDialog.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("New Reservation");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL); // Block until closed

            stage.setResizable(false);
            stage.setMinWidth(400);
            stage.setMinHeight(400);

            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }

        addReservationsToTable(reservationDAO.getAllReservations());
    }

    public void handleConfirmReservation() {
        ReservationView selectedReservationView = reservationsTable.getSelectionModel().getSelectedItem();
        if (selectedReservationView != null) {
            Reservation selectedReservation = selectedReservationView.getReservation();
            String s = selectedReservation.getStatus();

            if (s.equals("Pending")) {
                reservationDAO.setStatus(selectedReservation.getId(), "Confirmed");
                
                // Update reservations table
                addReservationsToTable(reservationDAO.getAllReservations());
            } else {
                new Alert(Alert.AlertType.WARNING, String.format("Reservation is already %s", s)).showAndWait();
            }

        }
    }

    public void handleCancelReservation() {
        ReservationView selectedReservationView = reservationsTable.getSelectionModel().getSelectedItem();
        if (selectedReservationView != null) {
            Reservation selectedReservation = selectedReservationView.getReservation();
            String s = selectedReservation.getStatus();

            if (s.equals("Pending")) {
                // Remove tickets associated with the reservation
                List<Ticket> tickets = ticketDAO.getTicketsForReservation(selectedReservation.getId());
                for (Ticket t : tickets) {
                    ticketDAO.deleteTicketByID(t.getSeatNum(), t.getScreeningID());
                }

                reservationDAO.setStatus(selectedReservation.getId(), "Canceled");
                
                // Update reservations table
                addReservationsToTable(reservationDAO.getAllReservations());
                // Update details table
                handleReservationSelected();
            } else {
                new Alert(Alert.AlertType.WARNING, String.format("Reservation is already %s", s)).showAndWait();
            }

        }
    }

    public void handleAddTicket() {
        ReservationView selectedReservationView = reservationsTable.getSelectionModel().getSelectedItem();
        if (selectedReservationView != null) {
            Reservation selectedReservation = selectedReservationView.getReservation();
            String s = selectedReservation.getStatus();

            if (s.equals("Pending")) {
                List<Screening> availableSreenings = screeningDAO.getUpcomingScreenings();

                TicketPopup ticketPopup = new TicketPopup(availableSreenings, selectedReservation.getId());

                ticketPopup.showTicketForm();

                // Update details table
                handleReservationSelected();
              
            } else {
                new Alert(Alert.AlertType.WARNING, String.format("Reservation is already %s", s)).showAndWait();
            }
        }
    }

    public void handleRemoveTicket() {
        ReservationView selectedReservationView = reservationsTable.getSelectionModel().getSelectedItem();
        if (selectedReservationView != null) {
            Reservation selectedReservation = selectedReservationView.getReservation();
            String s = selectedReservation.getStatus();

            if (s.equals("Pending")) {
                // Remove selected ticket
                TicketView selectedTicketView = detailsTable.getSelectionModel().getSelectedItem();
                if (selectedTicketView != null) {
                    Ticket t = selectedTicketView.getTicket();
                    ticketDAO.deleteTicketByID(t.getSeatNum(), t.getScreeningID());

                    // Update details table
                    handleReservationSelected();
                }
               
            } else {
                new Alert(Alert.AlertType.WARNING, String.format("Reservation is already %s", s)).showAndWait();
            }
        }
    }

}
