package controllers;

import com.example.finalproject_patterns.models.Conference;
import com.example.finalproject_patterns.service.CurrentSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.dao.ConferenceDao;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.Connection;
import java.util.List;

import com.example.finalproject_patterns.dao.RegistrationDao;
import com.example.finalproject_patterns.models.Registration;
import javafx.collections.FXCollections;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class AdminDashController {

    private ConferenceDao conferenceDao = new ConferenceDao();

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

    @FXML
    public void initialize() {

        tName.setCellValueFactory(new PropertyValueFactory<>("title"));
        tDate.setCellValueFactory(new PropertyValueFactory<>("startDatetime"));
        tLocation.setCellValueFactory(new PropertyValueFactory<>("venue"));
        tSeats.setCellValueFactory(new PropertyValueFactory<>("seatsLeft"));

        loadConferences();
    }

    public void addConference(ActionEvent actionEvent) {

    }

    public void editConference(ActionEvent actionEvent) {

    }

    public void deleteConference(ActionEvent actionEvent) {

        Conference selected = conferenceTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please select a conference to delete.");
            alert.showAndWait();
            return;
        }

        try (Connection conn = Database.getConnection()) {

            conferenceDao.delete(conn, selected.getConferenceId());

            loadConferences();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Conference deleted successfully!");
            alert.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not delete conference.");
            alert.showAndWait();
        }
    }

    @FXML
    public void viewRegistrations(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/finalproject_patterns/adminRegistrations.fxml")
            );

            Parent root = loader.load();

            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource("/com/example/finalproject_patterns/style.css").toExternalForm()
            );

            Stage stage = new Stage();
            stage.setTitle("All Registrations");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not open registrations.");
            alert.showAndWait();
        }
    }

    private void loadConferences() {
        try (Connection conn = Database.getConnection()) {

            ConferenceDao dao = new ConferenceDao();

            List<Conference> conferences = dao.findAll(conn);
            conferenceTable.getItems().setAll(conferences);

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not load conferences.");
            alert.showAndWait();
        }
    }

    private List<Registration> loadRegistrations(int conferenceId) {

        try (Connection conn = Database.getConnection()) {

            RegistrationDao dao = new RegistrationDao();

            List<Registration> registrations = new ArrayList<>();

            registrations.addAll(dao.findConfirmed(conn, conferenceId));
            registrations.addAll(dao.findWaitlist(conn, conferenceId));

            return registrations;

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @FXML
    private void logout(ActionEvent event) {
        try {
            CurrentSession.logout();

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/finalproject_patterns/login.fxml")
            );

            Parent root = loader.load();
            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource("/com/example/finalproject_patterns/style.css").toExternalForm()
            );

            Stage stage = (Stage) logout.getScene().getWindow();

            stage.setTitle("Login");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not log out.");
            alert.showAndWait();
        }
    }
}
