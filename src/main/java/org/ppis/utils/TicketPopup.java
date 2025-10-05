package org.ppis.utils;

import java.util.ArrayList;
import java.util.List;

import org.ppis.dao.EmployeeDAO;
import org.ppis.dao.HallDAO;
import org.ppis.dao.MovieDAO;
import org.ppis.dao.ScreeningDAO;
import org.ppis.dao.TicketDAO;
import org.ppis.models.Employee;
import org.ppis.models.Hall;
import org.ppis.models.Movie;
import org.ppis.models.Screening;
import org.ppis.models.ScreeningCBoxItem;
import org.ppis.models.Ticket;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

public class TicketPopup {
    private ScreeningDAO screeningDAO;
    private MovieDAO movieDAO;
    private HallDAO hallDAO;
    private TicketDAO ticketDAO;
    private EmployeeDAO employeeDAO;

    private List<Screening> availableScreenings;
    private HallLayout hallLayoutWidget;

    private Integer reservationID = null;

    public TicketPopup(List<Screening> screenings) {
        availableScreenings = screenings;

        screeningDAO = new ScreeningDAO();
        movieDAO = new MovieDAO();
        hallDAO = new HallDAO();
        ticketDAO = new TicketDAO();
        employeeDAO = new EmployeeDAO();

    }
    
    public TicketPopup(List<Screening> screenings, Integer reserveationID) {
        availableScreenings = screenings;

        screeningDAO = new ScreeningDAO();
        movieDAO = new MovieDAO();
        hallDAO = new HallDAO();
        ticketDAO = new TicketDAO();
        employeeDAO = new EmployeeDAO();

        this.reservationID = reserveationID;
    }
    
    public void showTicketForm() {
        Stage dialog = new Stage();
        dialog.setMinHeight(600);
        dialog.setMinWidth(600);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("New Ticket");

        VBox ticket = new VBox(15);
        ticket.setPadding(new Insets(20));
        ticket.setAlignment(Pos.CENTER);
        ticket.setStyle("""
            -fx-background-color: white;
            -fx-border-color: black;
            -fx-border-width: 2;
            -fx-border-style: segments(10, 5) line-cap round;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 10, 0, 3, 3);
            -fx-background-radius: 10;
        """);

        VBox upperPartLayout = new VBox(10);
        upperPartLayout.setMaxHeight(300);
        upperPartLayout.setMinHeight(300);
        upperPartLayout.setAlignment(Pos.CENTER);

        ImageView ticket_icon = new ImageView(new Image(getClass().getResourceAsStream("/org/ppis/icons/ticket.png")));
        Label title = new Label("Ticket", ticket_icon);
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ComboBox<ScreeningCBoxItem> screeningComboBox = new ComboBox<>();
        screeningComboBox.setPromptText("Select Screening");
        for (Screening screening : availableScreenings) {
            Movie movie = movieDAO.getMovieById(screening.getMovie_id());
            Hall hall = hallDAO.getHallById(screening.getHall_id());
            String name = String.format("%s - %s - %s", movie.getTitle(), hall.getName(), screening.date_time);
            screeningComboBox.getItems().add(new ScreeningCBoxItem(screening, name));
        }
        screeningComboBox.setOnAction(e -> {
            ScreeningCBoxItem selected = screeningComboBox.getValue();
            if (selected != null) {
                Screening s = selected.getScreening();
                handleScreeningSelected(s);
            }
        });

        TextField seatNumField = new TextField();
        seatNumField.setPromptText("Seat Number");
        seatNumField.setEditable(false);

        TextField priceField = new TextField();
        priceField.setPromptText("Price");

        HBox employeeLayout = new HBox(10);
        employeeLayout.setAlignment(Pos.CENTER);
        TextField employeeIdField = new TextField();
        employeeIdField.setPromptText("Employee ID");
        TextField employeeNameField = new TextField();
        employeeNameField.setPromptText("Employee name");
        employeeNameField.setEditable(false);

        // Search as you type
        employeeIdField.textProperty().addListener((obs, oldText, newText) -> {
            employeeNameField.clear();
            String name = validateEmpoyeeID(newText);
            if (!name.isEmpty()){
                employeeNameField.setText(name);
            }
        });

        employeeLayout.getChildren().addAll(employeeIdField, employeeNameField);
        for (Node child : employeeLayout.getChildren()) {
            HBox.setHgrow(child, Priority.ALWAYS);
            if (child instanceof Region region) {
                region.setMaxWidth(Double.MAX_VALUE);
            }
        }

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);
        Button confirm = new Button("Confirm");
        confirm.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button cancel = new Button("Cancel");
        cancel.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white;");
        buttons.getChildren().addAll(confirm, cancel);

        upperPartLayout.getChildren().addAll(title, screeningComboBox, seatNumField, priceField, employeeLayout, buttons);

        hallLayoutWidget = new HallLayout(0);
        hallLayoutWidget.setOnSeatClicked(seatNum -> {seatNumField.setText(seatNum.toString());});

        ticket.getChildren().addAll(upperPartLayout, hallLayoutWidget);

        Scene scene = new Scene(ticket, 300, 500);
        dialog.setScene(scene);
        dialog.centerOnScreen();

        // --- Fade In ---
        FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), ticket);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        // Confirm button closes modal with fade-out
        confirm.setOnAction(e -> {
            if (seatNumField.getText().isEmpty() || screeningComboBox.getValue() == null
             || priceField.getText().isEmpty() || employeeIdField.getText().isEmpty() 
             || employeeNameField.getText().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please fill all fields!").showAndWait();
                return;
            }

            Ticket newTicket = new Ticket();
            newTicket.setSeatNum(Integer.parseInt(seatNumField.getText()));
            newTicket.setScreeningID(screeningComboBox.getValue().getScreening().getId());
            newTicket.setPrice(Float.parseFloat(priceField.getText()));
            newTicket.setEmployeeId(Integer.parseInt(employeeIdField.getText()));

            if (reservationID != null) {
                newTicket.setReservationId(reservationID);
            }

            ticketDAO.insertTicket(newTicket);

            fadeOutAndClose(dialog, ticket);
        });

        cancel.setOnAction(e -> fadeOutAndClose(dialog, ticket));

        dialog.showAndWait();
    }
    
    public void handleScreeningSelected(Screening selectedScreening) {
        if (selectedScreening != null) {
            int screeningID = selectedScreening.getId();

            Hall h = hallDAO.getHallById(selectedScreening.getHall_id());
            hallLayoutWidget.populateLayout(h.getCapacity());

            List<Integer> usedSeats = new ArrayList<>();

            for (var ticket : ticketDAO.getTicketsForScreening(screeningID)) {
                usedSeats.add(ticket.getSeatNum());
            }

            hallLayoutWidget.setUsedSeats(usedSeats);
        }
    }

    public String validateEmpoyeeID(String id_text) {
        int id;
        try {
            id = Integer.parseInt(id_text);
        } catch (NumberFormatException e) {
            return "";
        }

        Employee empolyee = employeeDAO.getEmpolyeeByID(id);
        if (empolyee != null) {
            return empolyee.getName() + " " + empolyee.getSurname();
        }
        else { return "";}
    }


    private static void fadeOutAndClose(Stage dialog, VBox ticket) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), ticket);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(ev -> dialog.close());
        fadeOut.play();
    }
}
