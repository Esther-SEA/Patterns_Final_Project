package controllers;

import com.example.finalproject_patterns.FinalApplication;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.service.AuthService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.regex.Pattern;

public class SignupController {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @FXML
    private Button loginbuttonID;

    @FXML
    private Button signupbuttonID;

    @FXML
    private TextField nameID;

    @FXML
    private TextField emailID;

    @FXML
    private TextField ageId;

    @FXML
    private TextField passwordID;

    @FXML
    private Label welcome;

    @FXML
    private ChoiceBox<String> lBox;

    @FXML
    public void initialize() {
        Platform.runLater(() -> emailID.getParent().requestFocus());
        lBox.getItems().addAll("EN", "FR");
        lBox.setValue("EN");
    }

    @FXML
    void changeLanguage(ActionEvent event) {
        String language = lBox.getValue();

        if (language.equals("EN")) {
            nameID.setPromptText("Name");
            welcome.setText("Create a new Account");
            emailID.setPromptText("Email");
            ageId.setPromptText("Age");
            passwordID.setPromptText("Password");
            loginbuttonID.setText("Login");
            signupbuttonID.setText("Sign up");

        } else if (language.equals("FR")) {
            nameID.setPromptText("Nom");
            welcome.setText("Créer un compte");
            emailID.setPromptText("Courriel");
            ageId.setPromptText("Âge");
            passwordID.setPromptText("Mot de passe");
            loginbuttonID.setText("Connexion");
            signupbuttonID.setText("Inscription");
            welcome.setLayoutX(110);
        }
    }



    @FXML
    private void signupClick(ActionEvent event) throws IOException {
        String name = nameID.getText().trim();
        String ageText = ageId.getText().trim();
        String email = emailID.getText().trim();
        String password = passwordID.getText();

        // 1. Check the form before touching the database
        if (name.isEmpty() || ageText.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Please fill in every field.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            showError("Age must be a number.");
            return;
        }
        if (age < 1 || age > 110) {
            showError("Please enter a valid age.");
            return;
        }

        if (!EMAIL.matcher(email).matches()) {
            showError("Please enter a valid email.");
            return;
        }
        if (password.length() < 8) {
            showError("Password must be at least 8 characters.");
            return;
        }

        // 2. Save the new participant (AuthService hashes the password)
        try {
            AuthService.signUp(name, age, email, password);   // also logs the user in
        } catch (AuthService.AuthException e) {
            showError(e.getMessage());          // "An account with this email already exists."
            return;
        } catch (DataAccessException e) {
            showError("Could not create the account. Please try again.");
            return;
        }

        // 3. New users are participants: open the participant dashboard
        FXMLLoader fxmlLoader = new FXMLLoader(FinalApplication.class.getResource("registration.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        String css = FinalApplication.class.getResource("style.css").toExternalForm();
        scene.getStylesheets().add(css);
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle("Participant Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void loginClick(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(FinalApplication.class.getResource("login.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle("Sign up");
        alert.showAndWait();
    }
}
