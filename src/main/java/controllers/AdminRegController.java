package controllers;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.dao.RegistrationDao;
import com.example.finalproject_patterns.models.Registration;

import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.util.List;

public class AdminRegController {

    @FXML
    private TableView<Registration> registrationTable;

    @FXML
    private TableColumn<Registration, Integer> idColumn;

    @FXML
    private TableColumn<Registration, Integer> accountColumn;

    @FXML
    private TableColumn<Registration, Integer> conferenceColumn;

    @FXML
    private TableColumn<Registration, String> statusColumn;

    @FXML
    private TableColumn<Registration, String> dateColumn;

    @FXML
    private TableColumn<Registration, Integer> waitlistColumn;

    @FXML
    private TextArea detailsArea;


    @FXML
    public void initialize() {

        // Connect the columns to the Registration attributes
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("registrationId"));

        accountColumn.setCellValueFactory(
                new PropertyValueFactory<>("accountId"));

        conferenceColumn.setCellValueFactory(
                new PropertyValueFactory<>("conferenceId"));

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("registrationDate"));

        waitlistColumn.setCellValueFactory(
                new PropertyValueFactory<>("waitlistPosition"));

        registrationTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, selected) -> {
                    showDetails(selected);
                });

        loadRegistrations();
    }


    private void loadRegistrations() {

        try (Connection conn = Database.getConnection()) {

            RegistrationDao dao = new RegistrationDao();

            List<Registration> registrations = dao.findAll(conn);

            registrationTable.getItems().setAll(registrations);

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not load registrations.");
            alert.showAndWait();
        }
    }


    private void showDetails(Registration selected) {

        if (selected == null) {
            detailsArea.clear();
            return;
        }

        String waitlistPosition = selected.getWaitlistPosition() == null
                ? "N/A"
                : selected.getWaitlistPosition().toString();

        detailsArea.setText(
                "Registration ID: " + selected.getRegistrationId() + "\n" +
                        "Participant ID: " + selected.getAccountId() + "\n" +
                        "Conference ID: " + selected.getConferenceId() + "\n" +
                        "Status: " + selected.getStatus() + "\n" +
                        "Registration Date: " + selected.getRegistrationDate() + "\n" +
                        "Waitlist Position: " + waitlistPosition
        );
    }


    @FXML
    private void goBack() {
        Stage stage = (Stage) registrationTable.getScene().getWindow();
        stage.close();
    }
}
