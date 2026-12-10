module cl.duoc.pasteleria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.pasteleria to javafx.fxml;
    opens cl.duoc.pasteleria.controlador to javafx.fxml;
    opens cl.duoc.pasteleria.modelo to javafx.base;

    exports cl.duoc.pasteleria;
}