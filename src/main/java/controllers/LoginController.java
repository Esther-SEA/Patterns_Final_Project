package controllers;

import com.example.finalproject_patterns.service.AuthService;
import com.example.finalproject_patterns.FinalApplication;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.models.User;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.Parent;

public class LoginController {
    @FXML
    private Label welcome;

    @FXML
    private Button loginbuttonID;

    @FXML
    private Button signupbuttonID;

    @FXML
    private TextField emailID;



    @FXML
    private TextField passwordID;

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
            welcome.setText("Login to existing Account");
            emailID.setPromptText("Email");
            passwordID.setPromptText("Password");
            loginbuttonID.setText("Login");
            signupbuttonID.setText("Sign up");

        } else if (language.equals("FR")) {
            welcome.setText("Connectez-vous à votre compte");
            emailID.setPromptText("Courriel");
            passwordID.setPromptText("Mot de passe");
            loginbuttonID.setText("Connexion");
            signupbuttonID.setText("Inscription");
            welcome.setLayoutX(40);
        }
    }

    @FXML
    private void signupClick(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(FinalApplication.class.getResource("signup.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        String css = FinalApplication.class.getResource("style.css").toExternalForm();
        scene.getStylesheets().add(css);
        stage.setTitle("Sign up");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void loginClick(ActionEvent event) throws IOException {
        String email = emailID.getText().trim();
        String password = passwordID.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter your email and password.");
            return;
        }

        // Check the email + password against the database
        User user;
        try {
            user = AuthService.login(email, password);   // also saves the user in Session
        } catch (AuthService.AuthException e) {
            showError(e.getMessage());          // "Wrong email or password"
            return;
        } catch (DataAccessException e) {
            showError("Could not reach the database. Please try again.");
            return;
        }

        // Admins and participants go to different dashboards
        String fxml = "registration.fxml";
        String title = "Participant Dashboard";
        if (user.isAdmin()) {
            fxml = "adminDashboard.fxml";
            title = "Administrator Dashboard";
        }

        FXMLLoader fxmlLoader = new FXMLLoader(FinalApplication.class.getResource(fxml));
        Parent root = fxmlLoader.load();
        if (!user.isAdmin()) {
            RegistrationController controller = fxmlLoader.getController();
            controller.setCurrentUser(user);
        }

        Scene scene = new Scene(root);
        String css = FinalApplication.class.getResource("style.css").toExternalForm();
        scene.getStylesheets().add(css);
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
    }
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle("Login");
        alert.showAndWait();
    }

}
