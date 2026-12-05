module com.example.finalproject_patterns {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.junit.jupiter.api;

    opens com.example.finalproject_patterns.models to javafx.base;
    opens com.example.finalproject_patterns to javafx.fxml;
    opens com.example.finalproject_patterns.service;
    exports com.example.finalproject_patterns;
    exports controllers;
    opens controllers to javafx.fxml;
}