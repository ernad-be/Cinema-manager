package org.ppis.controllers;

import org.ppis.dao.ActorsDAO;
import org.ppis.dao.CustomerDAO;
import org.ppis.dao.DirectorDAO;
import org.ppis.dao.DistributorDAO;
import org.ppis.dao.EmployeeDAO;
import org.ppis.dao.GenreDAO;
import org.ppis.models.Actor;
import org.ppis.models.Customer;
import org.ppis.models.Director;
import org.ppis.models.Distributor;
import org.ppis.models.Employee;
import org.ppis.models.Genre;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

public class SettingsController {

    private DistributorDAO distributorDAO;
    private ActorsDAO actorsDAO;
    private GenreDAO genreDAO;
    private EmployeeDAO employeeDAO;
    private CustomerDAO customerDAO;
    private DirectorDAO directorDAO;


    @FXML private TextField customerNameField;
    @FXML private TextField customerSurnameField;
    @FXML private TextField customerPhoneNumber;

    @FXML private TextField employeeNameField;
    @FXML private TextField employeeSurnameField;
    @FXML private TextField employeePosition;

    @FXML private TextField actorNameField;
    @FXML private TextField actorSurnameField;
    @FXML private TextField actorBirthDate;

    @FXML private TextField distributorNameField;

    @FXML private TextField directorNameField;
    @FXML private TextField directorSurnameField;

    @FXML private TextField genreNameField;
    @FXML private TextField genreShortNameField;

    @FXML
    public void initialize() {
        directorDAO = new DirectorDAO();
        actorsDAO = new ActorsDAO();
        genreDAO = new GenreDAO();
        employeeDAO = new EmployeeDAO();
        customerDAO = new CustomerDAO();
        directorDAO = new DirectorDAO();
    }

    public void handleAddCustomer() {
        if (customerNameField.getText().isEmpty() || customerSurnameField.getText().isEmpty() || customerPhoneNumber.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, String.format("Please fill all fields!")).showAndWait();
            return;
        }

        Customer customer = new Customer();
        customer.setName(customerNameField.getText());
        customer.setSurname(customerSurnameField.getText());
        customer.setPhoneNumber(customerPhoneNumber.getText());

        customerDAO.insertCustomer(customer);
        String msg = String.format("Added customer %s %s with ID %s", customer.getName(), customer.getSurname(), customer.getId());
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();

    }

    public void handleAddEmployee() {
        if (employeeNameField.getText().isEmpty() || employeeSurnameField.getText().isEmpty() || employeePosition.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, String.format("Please fill all fields!")).showAndWait();
            return;
        }

        Employee emp = new Employee();
        emp.setName(employeeNameField.getText());
        emp.setSurname(employeeSurnameField.getText());
        emp.setPosition(employeePosition.getText());

        employeeDAO.insertEmployee(emp);

        String msg = String.format("Added empoyee %s %s with ID %s", emp.getName(), emp.getSurname(), emp.getId());
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();

    }

    public void handleAddDirector() {
        if (directorNameField.getText().isEmpty() || directorSurnameField.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, String.format("Please fill all fields!")).showAndWait();
            return;
        }

        Director director = new Director();
        director.setName(directorNameField.getText());
        director.setSurname(directorSurnameField.getText());

        directorDAO.insertDirector(director);

        new Alert(Alert.AlertType.INFORMATION, String.format("Added distributor %s %s", director.getName(), director.getSurname())).showAndWait();
    }

    public void handleAddDistributor() {
        if (distributorNameField.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, String.format("Please fill all fields!")).showAndWait();
            return;
        }

        Distributor dist = new Distributor();
        dist.setName(distributorNameField.getText());

        distributorDAO.insertDistributor(dist);
        new Alert(Alert.AlertType.INFORMATION, String.format("Added distributor %s", dist.getName())).showAndWait();
    }

    public void handleAddActor() {
        if (actorNameField.getText().isEmpty() || actorSurnameField.getText().isEmpty() || actorBirthDate.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, String.format("Please fill all fields!")).showAndWait();
            return;
        }

        Actor actor = new Actor();
        actor.setName(actorNameField.getText());
        actor.setSurname(actorSurnameField.getText());
        actor.setBirthDate(actorBirthDate.getText());

        actorsDAO.insertActor(actor);
        new Alert(Alert.AlertType.INFORMATION, String.format("Added actor %s %s", actor.getName(), actor.getSurname())).showAndWait();
    }

    public void handleAddGenre() {
        if (genreNameField.getText().isEmpty() || genreShortNameField.getText().isEmpty()){
            new Alert(Alert.AlertType.WARNING, String.format("Please fill all fields!")).showAndWait();
            return;
        }

        Genre genre = new Genre();
        genre.setName(genreNameField.getText());
        genre.setShortName(genreShortNameField.getText());

        genreDAO.insertGenre(genre);
        new Alert(Alert.AlertType.INFORMATION, String.format("Added genre %s", genre.getName())).showAndWait();
    }

}
