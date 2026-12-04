
package controllers;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.FinalApplication;
import com.example.finalproject_patterns.dao.ConferenceDao;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.models.Conference;
import com.example.finalproject_patterns.util.LanguageManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class FormController {

    private static final DateTimeFormatter DB_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final DateTimeFormatter SHORT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label formTitle;
    @FXML private TextField nameId;
    @FXML private TextField locationId;
    @FXML private TextField startId;
    @FXML private TextField endId;
    @FXML private TextField capacityId;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private final ConferenceDao conferenceDao = new ConferenceDao();

    private Conference editing;

    @FXML
    public void initialize() {
        applyLanguage();
    }

    private void applyLanguage() {
        formTitle.setText(
                LanguageManager.get(
                        editing == null
                                ? "title.conferenceAdd"
                                : "title.conferenceEdit"
                )
        );

        nameId.setPromptText(LanguageManager.get("col.name"));
        locationId.setPromptText(LanguageManager.get("col.location"));
        startId.setPromptText(LanguageManager.get("form.start"));
        endId.setPromptText(LanguageManager.get("form.end"));
        capacityId.setPromptText(LanguageManager.get("form.capacity"));

        saveButton.setText(LanguageManager.get("btn.save"));
        cancelButton.setText(LanguageManager.get("btn.cancelForm"));
    }

    public void setConference(Conference conference) {
        this.editing = conference;

        applyLanguage();

        nameId.setText(conference.getTitle());
        locationId.setText(conference.getVenue());
        startId.setText(conference.getStartDatetime());
        endId.setText(conference.getEndDatetime());
        capacityId.setText(String.valueOf(conference.getCapacity()));
    }

    @FXML
    private void saveClick(ActionEvent event) throws IOException {

        String title = nameId.getText().trim();
        String venue = locationId.getText().trim();
        String startText = startId.getText().trim();
        String endText = endId.getText().trim();
        String capacityText = capacityId.getText().trim();

        if (title.isEmpty() || venue.isEmpty()
                || startText.isEmpty() || endText.isEmpty()
                || capacityText.isEmpty()) {

            showError(LanguageManager.get("form.error.fields"));
            return;
        }

        LocalDateTime start = parseDate(startText);
        LocalDateTime end = parseDate(endText);

        if (start == null || end == null) {
            showError(LanguageManager.get("form.error.dates"));
            return;
        }

        if (!end.isAfter(start)) {
            showError(LanguageManager.get("form.error.endAfterStart"));
            return;
        }

        int capacity;

        try {
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException e) {
            showError(LanguageManager.get("form.error.capacityNumber"));
            return;
        }

        if (capacity <= 0) {
            showError(LanguageManager.get("form.error.capacityPositive"));
            return;
        }

        if (editing != null) {
            int confirmed =
                    editing.getCapacity() - editing.getSeatsLeft();

            if (capacity < confirmed) {
                showError(
                        LanguageManager.format(
                                "form.error.capacityBelowConfirmed",
                                confirmed
                        )
                );
                return;
            }
        }

        try (Connection conn = Database.getConnection()) {

            if (editing == null) {
                conferenceDao.create(
                        conn,
                        new Conference(
                                title,
                                capacity,
                                start.format(DB_FORMAT),
                                end.format(DB_FORMAT),
                                venue
                        )
                );
            } else {
                conferenceDao.update(
                        conn,
                        new Conference(
                                editing.getConferenceId(),
                                title,
                                capacity,
                                start.format(DB_FORMAT),
                                end.format(DB_FORMAT),
                                venue,
                                editing.getSeatsLeft()
                        )
                );
            }

        } catch (SQLException | DataAccessException e) {
            showError(LanguageManager.get("form.error.save"));
            return;
        }

        backToDashboard(event);
    }

    @FXML
    private void cancelClick(ActionEvent event) throws IOException {
        backToDashboard(event);
    }

    private LocalDateTime parseDate(String text) {
        try {
            return LocalDateTime.parse(text, DB_FORMAT);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(text, SHORT_FORMAT);
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    private void backToDashboard(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                FinalApplication.class.getResource("adminDashboard.fxml")
        );

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                FinalApplication.class.getResource("style.css").toExternalForm()
        );

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setTitle(LanguageManager.get("title.admin"));
        stage.setScene(scene);
        stage.show();
    }

    private void showError(String message) {
        Alert alert = new Alert(
                Alert.AlertType.ERROR,
                message,
                ButtonType.OK
        );

        alert.setHeaderText(null);

        alert.setTitle(
                LanguageManager.get(
                        editing == null
                                ? "title.conferenceAdd"
                                : "title.conferenceEdit"
                )
        );

        alert.showAndWait();
    }
}
