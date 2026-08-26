module com.gestion.clientfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.materialdesign;

    opens com.gestion.clientfx       to javafx.fxml;
    opens com.gestion.clientfx.ui    to javafx.fxml;
    opens com.gestion.clientfx.api   to javafx.fxml;
    opens com.gestion.clientfx.model to javafx.fxml;

    exports com.gestion.clientfx;
}
