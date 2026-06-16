module com.example.vermillion {
    requires javafx.controls;
    requires java.sql;
    requires javafx.fxml;


    opens com.example.vermillion to javafx.fxml;
    exports com.example.vermillion;
}