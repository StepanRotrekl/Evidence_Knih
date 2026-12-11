module com.example.evidancos {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.evidancos to javafx.fxml;
    exports com.example.evidancos;
}