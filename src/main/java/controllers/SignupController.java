
package controllers;

import com.example.finalproject_patterns.FinalApplication;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.service.AuthService;
import com.example.finalproject_patterns.util.LanguageManager;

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

    private static final Pattern EMAIL =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private static final int MIN_PASSWORD_LENGTH = 8;

    @FXML private Button loginbuttonID;
    @FXML private Button signupbuttonID;
    @FXML private TextField nameID;
    @FXML private TextField emailID;
    @FXML private TextField ageId;
    @FXML private TextField passwordID;
    @FXML private Label welcome;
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
        welcome.setText(LanguageManager.get("signup.welcome"));

        nameID.setPromptText(LanguageManager.get("field.name"));
        ageId.setPromptText(LanguageManager.get("field.age"));
        emailID.setPromptText(LanguageManager.get("field.email"));
        passwordID.setPromptText(LanguageManager.get("field.password"));

        signupbuttonID.setText(LanguageManager.get("signup.button"));
        loginbuttonID.setText(LanguageManager.get("signup.loginLink"));

        if (welcome.getScene() != null &&
                welcome.getScene().getWindow() instanceof Stage stage) {
            stage.setTitle(LanguageManager.get("title.signup"));
        }
    }

    @FXML
    private void signupClick(ActionEvent event) throws IOException {

        String name = nameID.getText().trim();
        String ageText = ageId.getText().trim();
        String email = emailID.getText().trim();
        String password = passwordID.getText();

        if (name.isEmpty() || ageText.isEmpty()
                || email.isEmpty() || password.isEmpty()) {
            showError(LanguageManager.get("signup.error.fields"));
            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            showError(LanguageManager.get("signup.error.ageNumber"));
            return;
        }

        if (age < 1 || age > 110) {
            showError(LanguageManager.get("signup.error.ageInvalid"));
            return;
        }

        if (!EMAIL.matcher(email).matches()) {
            showError(LanguageManager.get("signup.error.email"));
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            showError(
                    LanguageManager.format(
                            "signup.error.password",
                            MIN_PASSWORD_LENGTH
                    )
            );
            return;
        }

        try {
            AuthService.signUp(name, age, email, password);

        } catch (AuthService.AuthException e) {
            showError(LanguageManager.get(e.getMessageKey()));
            return;

        } catch (DataAccessException e) {
            showError(LanguageManager.get("signup.error.database"));
            return;
        }

        FXMLLoader loader = new FXMLLoader(
                FinalApplication.class.getResource("registration.fxml")
        );

        Scene scene = new Scene(loader.load());

        String css = FinalApplication.class
                .getResource("style.css").toExternalForm();

        scene.getStylesheets().add(css);

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setTitle(LanguageManager.get("title.participant"));
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void loginClick(ActionEvent event) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                FinalApplication.class.getResource("login.fxml")
        );

        Scene scene = new Scene(loader.load());

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setTitle(LanguageManager.get("title.login"));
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
        alert.setTitle(LanguageManager.get("title.signup"));
        alert.showAndWait();
    }
}
