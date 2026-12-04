package controllers;

import com.example.finalproject_patterns.models.Conference;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class AdminDashController {
    @FXML
    private TableView<Conference> conferenceTable;

    @FXML
    private TableColumn<Conference, String> tName;
    @FXML
    private TableColumn<Conference, String> tDate;

    @FXML
    private TableColumn<Conference, String> tLocation;

    @FXML
    private TableColumn<Conference, Integer> tSeats;

    @FXML
    private Button addButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button registrationsButton;

    @FXML
    private Button logout;

    public void addConference(ActionEvent actionEvent) {

    }

    public void editConference(ActionEvent actionEvent) {

    }

    public void deleteConference(ActionEvent actionEvent) {

    }

    public void viewRegistrations(ActionEvent actionEvent) {

    }

    public void logout(ActionEvent actionEvent) {

    }
}
