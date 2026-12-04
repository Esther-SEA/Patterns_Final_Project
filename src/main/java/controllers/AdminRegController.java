
package controllers;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.dao.RegistrationDao;
import com.example.finalproject_patterns.models.Registration;
import com.example.finalproject_patterns.util.LanguageManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.util.List;

public class AdminRegController {

    @FXML private Label heading;
    @FXML private Label detailsHeading;
    @FXML private Button backButton;

    @FXML private TableView<Registration> registrationTable;
    @FXML private TableColumn<Registration, Integer> idColumn;
    @FXML private TableColumn<Registration, Integer> accountColumn;
    @FXML private TableColumn<Registration, Integer> conferenceColumn;
    @FXML private TableColumn<Registration, String> statusColumn;
    @FXML private TableColumn<Registration, String> dateColumn;
    @FXML private TableColumn<Registration, Integer> waitlistColumn;

    @FXML private TextArea detailsArea;

    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("registrationId"));

        accountColumn.setCellValueFactory(
                new PropertyValueFactory<>("accountId"));

        conferenceColumn.setCellValueFactory(
                new PropertyValueFactory<>("conferenceId"));

        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        LanguageManager.statusText(
                                cell.getValue().getStatus(),
                                cell.getValue().getWaitlistPosition()
                        )
                )
        );

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("registrationDate"));

        waitlistColumn.setCellValueFactory(
                new PropertyValueFactory<>("waitlistPosition"));

        registrationTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, selected) ->
                        showDetails(selected));

        applyLanguage();
        loadRegistrations();
    }

    private void applyLanguage() {
        heading.setText(
                LanguageManager.get("adminReg.heading")
                        .toUpperCase(LanguageManager.getLocale())
        );

        detailsHeading.setText(
                LanguageManager.get("adminReg.details")
                        .toUpperCase(LanguageManager.getLocale())
        );

        backButton.setText(LanguageManager.get("btn.back"));
        detailsArea.setPromptText(
                LanguageManager.get("adminReg.prompt"));

        idColumn.setText(LanguageManager.get("adminReg.id"));
        accountColumn.setText(LanguageManager.get("adminReg.participant"));
        conferenceColumn.setText(LanguageManager.get("adminReg.conference"));
        statusColumn.setText(LanguageManager.get("col.status"));
        dateColumn.setText(LanguageManager.get("adminReg.date"));
        waitlistColumn.setText(LanguageManager.get("adminReg.waitlist"));
    }

    private void loadRegistrations() {
        try (Connection conn = Database.getConnection()) {
            RegistrationDao dao = new RegistrationDao();

            List<Registration> registrations = dao.findAll(conn);

            registrationTable.getItems().setAll(registrations);

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(
                    Alert.AlertType.ERROR,
                    LanguageManager.get("error.loadRegistrations"),
                    ButtonType.OK
            );

            alert.setHeaderText(null);
            alert.setTitle(
                    LanguageManager.get("title.allRegistrations")
            );

            alert.showAndWait();
        }
    }

    private void showDetails(Registration selected) {
        if (selected == null) {
            detailsArea.clear();
            return;
        }

        String waitlistPosition =
                selected.getWaitlistPosition() == null
                        ? LanguageManager.get("adminReg.na")
                        : selected.getWaitlistPosition().toString();

        detailsArea.setText(
                LanguageManager.get("adminReg.id") + ": "
                        + selected.getRegistrationId() + "\n" +

                        LanguageManager.get("adminReg.participant") + ": "
                        + selected.getAccountId() + "\n" +

                        LanguageManager.get("adminReg.conference") + ": "
                        + selected.getConferenceId() + "\n" +

                        LanguageManager.get("col.status") + ": "
                        + LanguageManager.statusText(
                        selected.getStatus(),
                        selected.getWaitlistPosition()
                ) + "\n" +

                        LanguageManager.get("adminReg.date") + ": "
                        + selected.getRegistrationDate() + "\n" +

                        LanguageManager.get("adminReg.waitlist") + ": "
                        + waitlistPosition
        );
    }

    @FXML
    private void goBack() {
        Stage stage =
                (Stage) registrationTable.getScene().getWindow();

        stage.close();
    }
}

