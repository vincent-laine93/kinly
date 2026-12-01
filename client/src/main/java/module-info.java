module com.kinly.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;

    opens com.kinly.client to javafx.fxml;
    exports com.kinly.client;
}