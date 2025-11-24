module com.eventsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires javafx.graphics;
    requires javafx.web;
    requires org.slf4j;
    requires org.mindrot.jbcrypt;

    opens com.eventsystem to javafx.graphics;
    opens com.eventsystem.controller to javafx.fxml;
    opens com.eventsystem.model to javafx.base;

    exports com.eventsystem;
}
