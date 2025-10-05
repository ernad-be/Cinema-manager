module org.ppis {
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;

    opens org.ppis to javafx.fxml;
    opens org.ppis.controllers to javafx.fxml;
    opens org.ppis.models to javafx.base, javafx.fxml;

    exports org.ppis;
    exports org.ppis.controllers;
    exports org.ppis.models;
}
