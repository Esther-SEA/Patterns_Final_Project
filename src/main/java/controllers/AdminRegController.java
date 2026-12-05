
package controllers;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.dao.ConferenceDao;
import com.example.finalproject_patterns.dao.RegistrationDao;
import com.example.finalproject_patterns.models.Conference;
import com.example.finalproject_patterns.models.Registration;
import com.example.finalproject_patterns.util.LanguageManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.util.List;
import java.util.stream.Collectors;

public class AdminRegController {

    @FXML
    private Label heading;

    @FXML
    private Label detailsHeading;

    @FXML
    private Button backButton;

    @FXML
    private TableView<Conference> conferenceTable;

    @FXML
    private TableColumn<Conference, String> conferenceTitleColumn;

    @FXML
    private TableColumn<Conference, String> startDateColumn;

    @FXML
    private TableColumn<Conference, String> venueColumn;

    @FXML
    private TableColumn<Conference, String> capacityColumn;

    @FXML
    private TextArea detailsArea;

    @FXML
    public void initialize() {

        // Conference title
        conferenceTitleColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getTitle()
                )
        );

        // Conference start date
        startDateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getStartDatetime()
                )
        );

        // Conference venue
        venueColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getVenue() == null
                                ? "N/A"
                                : cell.getValue().getVenue()
                )
        );

        // Conference capacity
        capacityColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        String.valueOf(cell.getValue().getCapacity())
                )
        );

        // When a conference is selected, show its participants
        conferenceTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldConference, selectedConference) -> {
                    showParticipants(selectedConference);
                });

        applyLanguage();
        loadConferences();
    }

    private void applyLanguage() {

        heading.setText(
                "ALL CONFERENCES"
        );

        detailsHeading.setText(
                "PARTICIPANTS IN SELECTED CONFERENCE"
        );

        backButton.setText(
                LanguageManager.get("btn.back")
        );

        conferenceTitleColumn.setText("Conference");
        startDateColumn.setText("Start Date");
        venueColumn.setText("Venue");
        capacityColumn.setText("Capacity");
    }

    // Load all conferences into the table
    private void loadConferences() {

        try (Connection conn = Database.getConnection()) {

            ConferenceDao dao = new ConferenceDao();

            List<Conference> conferences = dao.findAll(conn);

            conferenceTable.getItems().setAll(conferences);

            detailsArea.clear();

        } catch (Exception e) {

            e.printStackTrace();

            Alert alert = new Alert(
                    Alert.AlertType.ERROR,
                    "Could not load conferences.",
                    ButtonType.OK
            );

            alert.setHeaderText(null);
            alert.setTitle("Error");
            alert.showAndWait();
        }
    }

    // Display every participant registered for the selected conference
    private void showParticipants(Conference conference) {

        if (conference == null) {
            detailsArea.clear();
            return;
        }

        StringBuilder details = new StringBuilder();

        details.append("CONFERENCE: ")
                .append(conference.getTitle())
                .append("\n");

        details.append("====================================\n\n");

        try (Connection conn = Database.getConnection()) {

            RegistrationDao dao = new RegistrationDao();

            List<Registration> allRegistrations =
                    dao.findAllWithDetails(conn);

            List<Registration> participants = allRegistrations.stream()
                    .filter(registration ->
                            registration.getConferenceId()
                                    == conference.getConferenceId())
                    .collect(Collectors.toList());

            if (participants.isEmpty()) {

                details.append("No participants registered for this conference.");

            } else {

                details.append("TOTAL PARTICIPANTS: ")
                        .append(participants.size())
                        .append("\n\n");

                for (int i = 0; i < participants.size(); i++) {

                    Registration registration = participants.get(i);

                    details.append("PARTICIPANT ")
                            .append(i + 1)
                            .append("\n");

                    details.append("Name: ")
                            .append(registration.getParticipantName())
                            .append("\n");

                    details.append("Status: ")
                            .append(LanguageManager.statusText(
                                    registration.getStatus(),
                                    registration.getWaitlistPosition()
                            ))
                            .append("\n");

                    details.append("Registration Date: ")
                            .append(registration.getRegistrationDate())
                            .append("\n");

                    details.append("Waitlist Position: ")
                            .append(registration.getWaitlistPosition() == null
                                    ? "N/A"
                                    : registration.getWaitlistPosition())
                            .append("\n");

                    details.append("------------------------------------\n\n");
                }
            }

            detailsArea.setText(details.toString());

        } catch (Exception e) {

            e.printStackTrace();

            detailsArea.setText(
                    "Could not load participants for this conference."
            );
        }
    }

    @FXML
    private void goBack() {

        Stage stage = (Stage) conferenceTable.getScene().getWindow();

        stage.close();
    }
}
