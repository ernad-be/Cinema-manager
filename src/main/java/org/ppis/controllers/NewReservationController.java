package org.ppis.controllers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.ppis.dao.CustomerDAO;
import org.ppis.dao.EmployeeDAO;
import org.ppis.dao.ReservationDAO;
import org.ppis.models.Customer;
import org.ppis.models.Employee;
import org.ppis.models.Reservation;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class NewReservationController {

    private CustomerDAO customerDAO;
    private EmployeeDAO employeeDAO;
    private ReservationDAO reservationDAO;

    @FXML
    private GridPane formGrid;
    @FXML
    private TextField customerID;
    @FXML
    private TextField customerName;
    @FXML
    private TextField employeeID;
    @FXML
    private TextField employeeName;
    @FXML 
    private Button cancelButton;
    @FXML 
    private Button saveButton;


    @FXML
    public void initialize() {
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(10, 10, 10, 10)); 

        customerDAO = new CustomerDAO();
        employeeDAO = new EmployeeDAO();
        reservationDAO = new ReservationDAO();

        customerName.setEditable(false);
        employeeName.setEditable(false);

        // Search as you type
        customerID.textProperty().addListener((obs, oldText, newText) -> {
            customerName.clear();
            String name = validateCustomerID(newText);
            if (!name.isEmpty()){
                customerName.setText(name);
            }
        });

        // Search as you type
        employeeID.textProperty().addListener((obs, oldText, newText) -> {
            employeeName.clear();
            String name = validateEmpoyeeID(newText);
            if (!name.isEmpty()){
                employeeName.setText(name);
            }
        });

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

    public String validateCustomerID(String id_text) {
        int id;
        try {
            id = Integer.parseInt(id_text);
        } catch (NumberFormatException e) {
            return "";
        }

        Customer customer = customerDAO.getCustomerByID(id);
        if (customer != null) {
            return customer.getName() + " " + customer.getSurname();
        }
        else { return "";}
    }

    @FXML
    public void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void handleSave() {
        if (employeeID.getText().isEmpty() || employeeName.getText().isEmpty() || 
            customerID.getText().isEmpty() || customerName.getText().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please fill all fields!").showAndWait();
                return;
            }

        Reservation newReservation = new Reservation();
        newReservation.setCustomerId(Integer.parseInt(customerID.getText()));
        newReservation.setEmployeeId(Integer.parseInt(employeeID.getText()));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime dt = LocalDateTime.now();
        String dateTime = dt.format(formatter);
        newReservation.setDateTime(dateTime);

        newReservation.setStatus("Pending");

        reservationDAO.insertReservation(newReservation);

        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }

}
