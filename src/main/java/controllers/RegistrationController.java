package controllers;

import com.example.finalproject_patterns.dao.RegistrationDao;
import com.example.finalproject_patterns.models.Registration;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import com.example.finalproject_patterns.models.Conference;
import javafx.scene.control.cell.PropertyValueFactory;

import com.example.finalproject_patterns.service.CurrentSession;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.dao.ConferenceDao;
import com.example.finalproject_patterns.models.User;
import com.example.finalproject_patterns.service.RegistrationService;
import javafx.stage.Stage;

import java.sql.Connection;
import java.util.List;


public class RegistrationController {
    @FXML
    private TableView<Conference> conferenceTable;

    @FXML
    public Button logout;

    @FXML
    private Button register;

    @FXML
    private TableColumn<Conference, String> tName;

    @FXML
    private TableColumn<Conference, String> tDate;

    @FXML
    private TableColumn<Conference, String> tLocation;

    @FXML
    private TableColumn<Conference, Integer> tSeats;

    @FXML
    private Button cancel;

    @FXML
    private ChoiceBox<String> lBox;

    @FXML
    private Label title1;

    @FXML
    private Label title2;

    @FXML
    private TableView<Registration> myRegistrations;

    @FXML
    private TableColumn<Registration, String> conferenceColumn;

    @FXML
    private TableColumn<Registration, String> dateColumn;

    @FXML
    private TableColumn<Registration, String> statusColumn;




    private User currentUser;
    private RegistrationService registrationService = new RegistrationService();

    public void initialize() {
        currentUser = CurrentSession.getCurrentUser();
        lBox.getItems().addAll("EN", "FR");
        lBox.setValue("EN");
        tName.setCellValueFactory(new PropertyValueFactory<>("title"));
        tDate.setCellValueFactory(new PropertyValueFactory<>("startDatetime"));
        tLocation.setCellValueFactory(new PropertyValueFactory<>("venue"));
        tSeats.setCellValueFactory(new PropertyValueFactory<>("seatsLeft"));

        conferenceColumn.setCellValueFactory(cell -> {
            try (Connection conn = Database.getConnection()) {
                Conference conference = new ConferenceDao()
                        .findById(conn, cell.getValue().getConferenceId())
                        .orElse(null);

                return new SimpleStringProperty(
                        conference == null ? "" : conference.getTitle()
                );

            } catch (Exception e) {
                return new SimpleStringProperty("");
            }
        });

        dateColumn.setCellValueFactory(cell -> {
            try (Connection conn = Database.getConnection()) {
                Conference conference = new ConferenceDao()
                        .findById(conn, cell.getValue().getConferenceId())
                        .orElse(null);

                return new SimpleStringProperty(
                        conference == null ? "" : conference.getStartDatetime()
                );

            } catch (Exception e) {
                return new SimpleStringProperty("");
            }
        });

        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus())
        );
        loadConferences();
        loadMyRegistrations();
    }



    @FXML
    void changeLanguage(ActionEvent event) {
        String language = lBox.getValue();

        if (language.equals("EN")) {
            title1.setText("Register");
            register.setText("Register");
            tName.setText("Name");
            tDate.setText("Date");
            tLocation.setText("Location");
            tSeats.setText("Seats Left");
            cancel.setText("Cancel registration");
            logout.setText("Log out");
            title2.setText("My conferences");

        } else if(language.equals("FR")) {
            title1.setText("S'inscrire");
            register.setText("S'inscrire");
            tName.setText("Nom");
            tDate.setText("Date");
            tLocation.setText("Lieu");
            tSeats.setText("Places restantes");
            cancel.setText("Annuler l'inscription");
            logout.setText("Déconnexion");
            title2.setText("Mes conférences");
            conferenceColumn.setText("Conférence");
            dateColumn.setText("Date");
            statusColumn.setText("Status");
        }
    }

    public void setCurrentUser(User user) {
        currentUser = user;
        loadMyRegistrations();
    }

    private void loadConferences() {
        try (Connection conn = Database.getConnection()) {
            ConferenceDao dao = new ConferenceDao();

            List<Conference> conferences = dao.findAll(conn);
            conferenceTable.getItems().setAll(conferences);

        } catch (Exception e) {
            showMessage("Could not load conferences.");
        }
    }

    @FXML
    private void registerForConference(ActionEvent event) {

        Conference selected = conferenceTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Please select a conference");
            return;
        }

        if (currentUser == null) {
            showMessage("Login required");
            return;
        }

        try {
            var registration = RegistrationService.register(
                    currentUser,
                    selected.getConferenceId()
            );

            showMessage("Registration successful! Status: " + registration.getStatus());

            loadConferences();
            loadMyRegistrations();

        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }
    @FXML
    private void cancelRegistration(ActionEvent event) {

        Registration selected = myRegistrations.getSelectionModel().getSelectedItem();

        if (currentUser == null || selected == null) {
            showMessage("Please select a registration to cancel");
            return;
        }

        try {
            registrationService.cancel(currentUser, selected.getConferenceId());

            showMessage("Registration cancelled");

            loadConferences();
            loadMyRegistrations();

        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void loadMyRegistrations() {

        try (Connection conn = Database.getConnection()) {

            RegistrationDao dao = new RegistrationDao();

            var registrations = dao.findByAccount(
                    conn, currentUser.getAccountId()
            );

            myRegistrations.setItems(
                    FXCollections.observableArrayList(registrations)
            );

        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    @FXML
    private void logout(ActionEvent event) {
        try {
            CurrentSession.logout();   // forget who was logged in

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/finalproject_patterns/login.fxml")
            );
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/com/example/finalproject_patterns/style.css").toExternalForm());

            Stage stage = (Stage) logout.getScene().getWindow();
            stage.setTitle("Login");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }


}
