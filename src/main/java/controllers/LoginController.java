package controllers;

import com.example.finalproject_patterns.FinalApplication;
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
        stage.setTitle("Sign up");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void loginClick(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(FinalApplication.class.getResource("registration.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        String css = FinalApplication.class.getResource("style.css").toExternalForm();
        scene.getStylesheets().add(css);
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle("Participant Dashboard");
        stage.setScene(scene);
        stage.show();
    }

}
