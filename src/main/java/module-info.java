module com.example.oncheck {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // Allow FXML to access controllers via reflection
    opens com.example.oncheck.Controller to javafx.fxml;
    opens com.example.oncheck to javafx.fxml; // for FXML files in the root package

    exports com.example.oncheck;
}
