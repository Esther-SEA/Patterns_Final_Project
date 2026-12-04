package com.example.finalproject_patterns;

import com.example.finalproject_patterns.util.LanguageManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class FinalApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DatabaseInitializer.initializeIfNeeded();

        FXMLLoader fxmlLoader = new FXMLLoader(
                FinalApplication.class.getResource("login.fxml")
        );

        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle(LanguageManager.get("title.login"));
        stage.setScene(scene);
        stage.show();
    }
}