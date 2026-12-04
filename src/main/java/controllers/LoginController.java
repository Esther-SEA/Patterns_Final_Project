package controllers;

import com.example.finalproject_patterns.FinalApplication;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.models.User;
import com.example.finalproject_patterns.service.AuthService;
import com.example.finalproject_patterns.util.LanguageManager;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private Label welcome;
    @FXML private Button loginbuttonID;
    @FXML private Button signupbuttonID;
    @FXML private TextField emailID;
    @FXML private TextField passwordID;
    @FXML private ChoiceBox<String> lBox;

    @FXML
    public void initialize() {
        Platform.runLater(() -> emailID.getParent().requestFocus());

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
        welcome.setText(LanguageManager.get("login.welcome"));
        emailID.setPromptText(LanguageManager.get("field.email"));
        passwordID.setPromptText(LanguageManager.get("field.password"));

        loginbuttonID.setText(LanguageManager.get("login.button"));
        signupbuttonID.setText(LanguageManager.get("login.signupLink"));

        if (welcome.getScene() != null &&
                welcome.getScene().getWindow() instanceof Stage stage) {
            stage.setTitle(LanguageManager.get("title.login"));
        }
    }

    @FXML
    private void signupClick(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                FinalApplication.class.getResource("signup.fxml")
        );

        Scene scene = new Scene(loader.load());

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        String css = FinalApplication.class
                .getResource("style.css").toExternalForm();

        scene.getStylesheets().add(css);

        stage.setTitle(LanguageManager.get("title.signup"));
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void loginClick(ActionEvent event) throws IOException {

        String email = emailID.getText().trim();
        String password = passwordID.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError(LanguageManager.get("login.error.fields"));
            return;
        }

        User user;

        try {
            user = AuthService.login(email, password);

        } catch (AuthService.AuthException e) {
            showError(LanguageManager.get(e.getMessageKey()));
            return;

        } catch (DataAccessException e) {
            showError(LanguageManager.get("login.error.database"));
            return;
        }

        String fxml = "registration.fxml";
        String titleKey = "title.participant";

        if (user.isAdmin()) {
            fxml = "adminDashboard.fxml";
            titleKey = "title.admin";
        }

        FXMLLoader loader = new FXMLLoader(
                FinalApplication.class.getResource(fxml)
        );

        Parent root = loader.load();

        if (!user.isAdmin()) {
            RegistrationController controller = loader.getController();
            controller.setCurrentUser(user);
        }

        Scene scene = new Scene(root);

        String css = FinalApplication.class
                .getResource("style.css").toExternalForm();

        scene.getStylesheets().add(css);

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setTitle(LanguageManager.get(titleKey));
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
        alert.setTitle(LanguageManager.get("title.login"));
        alert.showAndWait();
    }
}
