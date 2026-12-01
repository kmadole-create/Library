module com.cscfinal {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.cscfinal to javafx.fxml;
    exports com.cscfinal;
}
