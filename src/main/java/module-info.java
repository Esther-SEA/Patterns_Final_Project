module com.example.finalproject_patterns {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.finalproject_patterns.models to javafx.base;
    opens com.example.finalproject_patterns to javafx.fxml;
    exports com.example.finalproject_patterns;
    exports controllers;
    opens controllers to javafx.fxml;
}