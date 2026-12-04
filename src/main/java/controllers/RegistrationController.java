
package controllers;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.dao.ConferenceDao;
import com.example.finalproject_patterns.dao.RegistrationDao;
import com.example.finalproject_patterns.models.Conference;
import com.example.finalproject_patterns.models.Registration;
import com.example.finalproject_patterns.models.User;
import com.example.finalproject_patterns.service.CurrentSession;
import com.example.finalproject_patterns.service.RegistrationService;
import com.example.finalproject_patterns.util.LanguageManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.util.List;

public class RegistrationController {

    @FXML private TableView<Conference> conferenceTable;
    @FXML public Button logout;
    @FXML private Button register;

    @FXML private TableColumn<Conference, String> tName;
    @FXML private TableColumn<Conference, String> tDate;
    @FXML private TableColumn<Conference, String> tLocation;
    @FXML private TableColumn<Conference, Integer> tSeats;

    @FXML private Button cancel;
    @FXML private ChoiceBox<String> lBox;
    @FXML private Label title1;
    @FXML private Label title2;

    @FXML private TableView<Registration> myRegistrations;
    @FXML private TableColumn<Registration, String> conferenceColumn;
    @FXML private TableColumn<Registration, String> dateColumn;
    @FXML private TableColumn<Registration, String> statusColumn;

    private User currentUser;
    private RegistrationService registrationService =
            new RegistrationService();

    @FXML
    public void initialize() {
        currentUser = CurrentSession.getCurrentUser();

        tName.setCellValueFactory(
                new PropertyValueFactory<>("title"));

        tDate.setCellValueFactory(
                new PropertyValueFactory<>("startDatetime"));

        tLocation.setCellValueFactory(
                new PropertyValueFactory<>("venue"));

        tSeats.setCellValueFactory(
                new PropertyValueFactory<>("seatsLeft"));

        conferenceColumn.setCellValueFactory(cell -> {
            try (Connection conn = Database.getConnection()) {
                Conference conference = new ConferenceDao()
                        .findById(
                                conn,
                                cell.getValue().getConferenceId()
                        )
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
                        .findById(
                                conn,
                                cell.getValue().getConferenceId()
                        )
                        .orElse(null);

                return new SimpleStringProperty(
                        conference == null
                                ? ""
                                : conference.getStartDatetime()
                );

            } catch (Exception e) {
                return new SimpleStringProperty("");
            }
        });

        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        LanguageManager.statusText(
                                cell.getValue().getStatus(),
                                cell.getValue().getWaitlistPosition()
                        )
                )
        );

        loadConferences();
        loadMyRegistrations();

        lBox.getItems().addAll("EN", "FR");
        lBox.setValue(LanguageManager.getLanguageCode());

        applyLanguage();
    }

    @FXML
    void changeLanguage(ActionEvent event) {
        if (lBox.getValue() == null) return;

        LanguageManager.setLanguage(lBox.getValue());
        applyLanguage();
    }

    private void applyLanguage() {
        title1.setText(LanguageManager.get("label.register"));

        register.setText(LanguageManager.get("btn.register"));
        cancel.setText(LanguageManager.get("btn.cancel"));
        logout.setText(LanguageManager.get("btn.logout"));

        title2.setText(LanguageManager.get("label.myRegistrations"));

        tName.setText(LanguageManager.get("col.name"));
        tDate.setText(LanguageManager.get("col.date"));
        tLocation.setText(LanguageManager.get("col.location"));
        tSeats.setText(LanguageManager.get("col.seatsLeft"));

        conferenceColumn.setText(LanguageManager.get("col.conference"));
        dateColumn.setText(LanguageManager.get("col.date"));
        statusColumn.setText(LanguageManager.get("col.status"));

        myRegistrations.setPlaceholder(
                new Label(LanguageManager.get("label.noRegistrations"))
        );

        myRegistrations.refresh();

        if (logout.getScene() != null &&
                logout.getScene().getWindow() instanceof Stage stage) {
            stage.setTitle(LanguageManager.get("title.participant"));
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
            showError(LanguageManager.get("error.loadConferences"));
        }
    }

    @FXML
    private void registerForConference(ActionEvent event) {

        Conference selected =
                conferenceTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError(LanguageManager.get("error.selectConference"));
            return;
        }

        if (currentUser == null) {
            showError(LanguageManager.get("error.loginRequired"));
            return;
        }

        try {
            Registration registration = RegistrationService.register(
                    currentUser,
                    selected.getConferenceId()
            );

            if ("WAITLISTED".equalsIgnoreCase(registration.getStatus())) {
                showInfo(
                        LanguageManager.format(
                                "info.waitlisted",
                                String.valueOf(
                                        registration.getWaitlistPosition()
                                )
                        )
                );
            } else {
                showInfo(LanguageManager.get("info.registered"));
            }

            loadConferences();
            loadMyRegistrations();

        } catch (Exception e) {
            showError(LanguageManager.messageOf(e));
        }
    }

    @FXML
    private void cancelRegistration(ActionEvent event) {

        Registration selected =
                myRegistrations.getSelectionModel().getSelectedItem();

        if (currentUser == null || selected == null) {
            showError(LanguageManager.get("error.selectRegistration"));
            return;
        }

        try {
            registrationService.cancel(
                    currentUser,
                    selected.getConferenceId()
            );

            showInfo(LanguageManager.get("info.cancelled"));

            loadConferences();
            loadMyRegistrations();

        } catch (Exception e) {
            showError(LanguageManager.messageOf(e));
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(
                Alert.AlertType.INFORMATION,
                message,
                ButtonType.OK
        );

        alert.setHeaderText(null);
        alert.setTitle(LanguageManager.get("title.participant"));
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(
                Alert.AlertType.ERROR,
                message,
                ButtonType.OK
        );

        alert.setHeaderText(null);
        alert.setTitle(LanguageManager.get("title.participant"));
        alert.showAndWait();
    }

    private void loadMyRegistrations() {
        if (currentUser == null) return;

        try (Connection conn = Database.getConnection()) {
            RegistrationDao dao = new RegistrationDao();

            var registrations = dao.findByAccount(
                    conn,
                    currentUser.getAccountId()
            );

            myRegistrations.setItems(
                    FXCollections.observableArrayList(registrations)
            );

        } catch (Exception e) {
            showError(LanguageManager.messageOf(e));
        }
    }

    @FXML
    private void logout(ActionEvent event) {
        try {
            CurrentSession.logout();

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/finalproject_patterns/login.fxml"
                    )
            );

            Parent root = loader.load();
            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource(
                            "/com/example/finalproject_patterns/style.css"
                    ).toExternalForm()
            );

            Stage stage = (Stage) logout.getScene().getWindow();

            stage.setTitle(LanguageManager.get("title.login"));
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showError(LanguageManager.get("error.logout"));
        }
    }
}
