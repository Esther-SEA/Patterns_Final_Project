
package controllers;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.FinalApplication;
import com.example.finalproject_patterns.dao.ConferenceDao;
import com.example.finalproject_patterns.models.Conference;
import com.example.finalproject_patterns.service.CurrentSession;
import com.example.finalproject_patterns.util.LanguageManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.util.List;

public class AdminDashController {

    private ConferenceDao conferenceDao = new ConferenceDao();

    @FXML private TableView<Conference> conferenceTable;
    @FXML private TableColumn<Conference, String> tName;
    @FXML private TableColumn<Conference, String> tDate;
    @FXML private TableColumn<Conference, String> tLocation;
    @FXML private TableColumn<Conference, Integer> tSeats;

    @FXML private Label title;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button registrationsButton;
    @FXML private Button logout;
    @FXML private ChoiceBox<String> lBox;

    @FXML
    public void initialize() {
        tName.setCellValueFactory(new PropertyValueFactory<>("title"));
        tDate.setCellValueFactory(new PropertyValueFactory<>("startDatetime"));
        tLocation.setCellValueFactory(new PropertyValueFactory<>("venue"));
        tSeats.setCellValueFactory(new PropertyValueFactory<>("seatsLeft"));

        loadConferences();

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
        title.setText(LanguageManager.get("admin.heading"));
        tName.setText(LanguageManager.get("col.name"));
        tDate.setText(LanguageManager.get("col.date"));
        tLocation.setText(LanguageManager.get("col.location"));
        tSeats.setText(LanguageManager.get("col.seatsLeft"));

        addButton.setText(LanguageManager.get("btn.add"));
        editButton.setText(LanguageManager.get("btn.edit"));
        deleteButton.setText(LanguageManager.get("btn.delete"));
        registrationsButton.setText(LanguageManager.get("btn.viewRegistrations"));
        logout.setText(LanguageManager.get("btn.logout"));

        if (logout.getScene() != null &&
                logout.getScene().getWindow() instanceof Stage stage) {
            stage.setTitle(LanguageManager.get("title.admin"));
        }
    }

    public void addConference(ActionEvent event) throws IOException {
        openForm(event, null);
    }

    public void editConference(ActionEvent event) throws IOException {
        Conference selected =
                conferenceTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION,
                    LanguageManager.get("admin.selectEdit"));
            return;
        }

        openForm(event, selected);
    }

    public void deleteConference(ActionEvent event) {
        Conference selected =
                conferenceTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING,
                    LanguageManager.get("admin.selectDelete"));
            return;
        }

        try (Connection conn = Database.getConnection()) {
            conferenceDao.delete(conn, selected.getConferenceId());

            loadConferences();

            showAlert(Alert.AlertType.INFORMATION,
                    LanguageManager.get("admin.deleted"));

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    LanguageManager.get("error.deleteConference"));
        }
    }

    @FXML
    public void viewRegistrations(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/finalproject_patterns/adminRegistrations.fxml"
                    )
            );

            Parent root = loader.load();
            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource(
                            "/com/example/finalproject_patterns/style.css"
                    ).toExternalForm()
            );

            Stage stage = new Stage();
            stage.setTitle(LanguageManager.get("title.allRegistrations"));
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    LanguageManager.get("error.openRegistrations"));
        }
    }

    private void loadConferences() {
        try (Connection conn = Database.getConnection()) {
            List<Conference> conferences =
                    conferenceDao.findAll(conn);

            conferenceTable.getItems().setAll(conferences);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    LanguageManager.get("error.loadConferences"));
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
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    LanguageManager.get("error.logout"));
        }
    }

    private void openForm(ActionEvent event, Conference conference)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                FinalApplication.class.getResource("conferenceForm.fxml")
        );

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                FinalApplication.class.getResource("style.css").toExternalForm()
        );

        if (conference != null) {
            FormController form = loader.getController();
            form.setConference(conference);
        }

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setTitle(LanguageManager.get(
                conference == null
                        ? "title.conferenceAdd"
                        : "title.conferenceEdit"
        ));

        stage.setScene(scene);
        stage.show();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle(LanguageManager.get("title.admin"));
        alert.showAndWait();
    }
}