module org.example.monkeygamedemo {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.monkeygamedemo to javafx.fxml;
    exports org.example.monkeygamedemo;
}