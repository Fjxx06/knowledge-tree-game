package org.example.monkeygamedemo;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class ProfilePage extends BorderPane {

    private final HelloApplication app;

    private TextField nameField;
    private TextField emailField;
    private TextField phoneField;
    private PasswordField newPasswordField;

    private ImageView profileImageView;
    private ComboBox<String> pictureCombo;

    private Text feedbackText;

    private String selectedProfileImage = "blue.png";

    public ProfilePage(HelloApplication app) {
        this.app = app;

        setBackground(app.imageBackground());
        setPadding(new Insets(0));

        buildUI();
        buildBottomBar();

        Platform.runLater(this::requestFocus);
    }

    // UI ---------------------------------------------------------------

    private void buildUI() {

        VBox content = new VBox(30);
        content.setAlignment(Pos.CENTER);

        // TITLE
        Text title = new Text("Profile");
        title.setFill(Color.web("#F5F0C8"));
        title.setFont(app.titleFont(46));

        // PROFILE IMAGE
        profileImageView = new ImageView();
        profileImageView.setFitWidth(140);
        profileImageView.setFitHeight(140);
        profileImageView.setPreserveRatio(true);

        // PROFILE TYPE DROPDOWN
        pictureCombo = new ComboBox<>();
        pictureCombo.getItems().addAll(
                "Green Monkey",
                "Pink Monkey",
                "Blue Monkey",
                "Yellow Monkey"
        );
        pictureCombo.setPrefWidth(240);

        pictureCombo.setStyle(
                "-fx-background-color: rgba(0,0,0,0.70);" +
                        "-fx-border-color: #F5F0C8;" +
                        "-fx-border-width: 2;" +
                        "-fx-background-radius: 4;" +
                        "-fx-border-radius: 4;" +
                        "-fx-font-size: 18;" +
                        "-fx-text-fill: #F5F0C8;"
        );

        pictureCombo.setOnAction(e -> changePicture());

        HBox imageRow = new HBox(25, profileImageView, pictureCombo);
        imageRow.setAlignment(Pos.CENTER);

        // FIELDS
        nameField  = field();
        emailField = field();
        phoneField = field();
        newPasswordField = passwordField();

        GridPane grid = new GridPane();
        grid.setVgap(22);
        grid.setHgap(45);
        grid.setAlignment(Pos.CENTER);

        addRow(grid, "Full Name:", nameField, 0);
        addRow(grid, "Email:", emailField, 1);
        addRow(grid, "Phone:", phoneField, 2);
        addRow(grid, "New Password:", newPasswordField, 3);

        // FEEDBACK TEXT
        feedbackText = new Text("");
        feedbackText.setFont(app.uiFont(20));
        feedbackText.setFill(Color.RED);

        // BUTTONS
        Button saveBtn = app.gameButton("Save");
        saveBtn.setOnAction(e -> saveUpdates());

        Button cancelBtn = app.gameButton("Cancel");
        cancelBtn.setOnAction(e -> reloadUser());

        HBox btnRow = new HBox(20, cancelBtn, saveBtn);
        btnRow.setAlignment(Pos.CENTER);

        content.getChildren().addAll(title, imageRow, grid, feedbackText, btnRow);

        setCenter(content);
    }

    // LOAD USER DATA ---------------------------------------------------

    public void loadUser(User u) {

        app.currentUser = u;  // sync

        nameField.setText(u.name);
        emailField.setText(u.email);
        phoneField.setText(u.phone);

        newPasswordField.clear();

        selectedProfileImage = u.profilePicture;

        Image img = new Image(getClass().getResource(selectedProfileImage).toExternalForm());
        profileImageView.setImage(img);

        switch (selectedProfileImage) {
            case "green.png" -> pictureCombo.setValue("Green Monkey");
            case "pink.png"  -> pictureCombo.setValue("Pink Monkey");
            case "blue.png"  -> pictureCombo.setValue("Blue Monkey");
            case "yellow.png"-> pictureCombo.setValue("Yellow Monkey");
            default -> pictureCombo.setValue("Blue Monkey");
        }
    }

    private void reloadUser() {
        loadUser(app.currentUser);
        feedbackText.setText("");
    }

    // CHANGE PROFILE PICTURE -------------------------------------------

    private void changePicture() {
        String choice = pictureCombo.getValue();

        switch (choice) {
            case "Green Monkey" -> selectedProfileImage = "green.png";
            case "Pink Monkey" -> selectedProfileImage = "pink.png";
            case "Blue Monkey" -> selectedProfileImage = "blue.png";
            case "Yellow Monkey" -> selectedProfileImage = "yellow.png";
        }

        Image img = new Image(getClass().getResource(selectedProfileImage).toExternalForm());
        profileImageView.setImage(img);
    }

    // SAVE UPDATES -----------------------------------------------------

    private void saveUpdates() {

        feedbackText.setFill(Color.RED);
        feedbackText.setText("");

        User u = app.currentUser;

        String newName = nameField.getText().trim();
        String newEmail = emailField.getText().trim();
        String newPhone = phoneField.getText().trim();
        String newPw    = newPasswordField.getText().trim();

        if (newName.isEmpty() || newEmail.isEmpty() || newPhone.isEmpty()) {
            feedbackText.setText("All fields must be filled.");
            return;
        }

        // UPDATE FILE: name, email, phone
        UserDatabase.updateUser(u.username, newName, newEmail, newPhone);

        // UPDATE PASSWORD IF TYPED
        if (!newPw.isEmpty()) {
            UserDatabase.updatePassword(u.username, newPw);
            u.password = newPw;
        }

        // UPDATE PROFILE PICTURE
        UserDatabase.updateProfilePicture(u.username, selectedProfileImage);

        // UPDATE CURRENT USER IN MEMORY
        u.name = newName;
        u.email = newEmail;
        u.phone = newPhone;
        u.profilePicture = selectedProfileImage;

        feedbackText.setFill(Color.LIGHTGREEN);
        feedbackText.setText("Profile updated successfully!");

        newPasswordField.clear();
    }

    // BOTTOM BAR -------------------------------------------------------

    private void buildBottomBar() {

        Button backBtn = app.createBackButton();

        Button logoutBtn = app.gameButton("Log Out");
        logoutBtn.setOnAction(e -> app.showSignOutPopup());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottom = new HBox(10, backBtn, spacer, logoutBtn);
        bottom.setPadding(new Insets(20));
        bottom.setAlignment(Pos.CENTER_LEFT);

        setBottom(bottom);
    }

    // FIELD HELPERS ----------------------------------------------------

    private TextField field() {
        TextField f = new TextField();
        styleField(f);
        return f;
    }

    private PasswordField passwordField() {
        PasswordField p = new PasswordField();
        styleField(p);
        return p;
    }

    private void styleField(TextField f) {
        f.setFont(app.uiFont(18));
        f.setPrefWidth(350);
        f.setPadding(new Insets(12));

        f.setStyle(
                "-fx-background-color: rgba(0,0,0,0.65);" +
                        "-fx-background-radius: 4;" +
                        "-fx-border-color: #2A2416;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 4;" +
                        "-fx-text-fill: #F5F0C8;" +
                        "-fx-prompt-text-fill: #CFC8A0;"
        );
    }

    private void addRow(GridPane grid, String labelText, TextField field, int row) {
        Text label = new Text(labelText);
        label.setFill(Color.web("#F5F0C8"));
        label.setFont(app.uiFont(20));

        grid.add(label, 0, row);
        grid.add(field, 1, row);
    }
}