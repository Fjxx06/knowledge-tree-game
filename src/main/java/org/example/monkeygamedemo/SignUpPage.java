package org.example.monkeygamedemo;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class SignUpPage extends BorderPane {

    private final HelloApplication app;

    private TextField nameField;
    private TextField usernameField;
    private TextField emailField;
    private TextField phoneField;

    private PasswordField passwordField;
    private PasswordField confirmPasswordField;

    private TextField passwordVisible;
    private TextField confirmPasswordVisible;

    private CheckBox showPasswordBox;

    private ComboBox<String> pictureChooser;
    private Text feedbackText;

    public SignUpPage(HelloApplication app) {
        this.app = app;

        setBackground(app.imageBackground());
        setPadding(new Insets(0));

        buildUI();
        buildBottomBar();
    }

    private void buildUI() {

        VBox content = new VBox(25);
        content.setAlignment(Pos.CENTER);

        Text title = new Text("Sign Up");
        title.setFill(Color.web("#F5F0C8"));
        title.setFont(app.titleFont(46));

        // 3×2 Grid
        GridPane grid = new GridPane();
        grid.setHgap(25);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);

        // Row 1
        nameField = makeField("Full Name");
        usernameField = makeField("Username");

        // Row 2
        emailField = makeField("Email");
        phoneField = makeField("Phone Number");

        // Row 3
        passwordField = makePasswordField("Password");
        confirmPasswordField = makePasswordField("Confirm Password");

        // Visible password fields for "Show Password"
        passwordVisible = makeField("Password");
        passwordVisible.setVisible(false);
        passwordVisible.setManaged(false);

        confirmPasswordVisible = makeField("Confirm Password");
        confirmPasswordVisible.setVisible(false);
        confirmPasswordVisible.setManaged(false);

        // Add to grid
        grid.add(nameField, 0, 0);
        grid.add(usernameField, 1, 0);

        grid.add(emailField, 0, 1);
        grid.add(phoneField, 1, 1);

        grid.add(passwordField, 0, 2);
        grid.add(confirmPasswordField, 1, 2);

        grid.add(passwordVisible, 0, 2);
        grid.add(confirmPasswordVisible, 1, 2);

        // Show Password checkbox
        showPasswordBox = new CheckBox("Show Password");
        showPasswordBox.setTextFill(Color.web("#F5F0C8"));
        showPasswordBox.setFont(app.uiFont(16));
        showPasswordBox.setOnAction(e -> togglePasswordVisibility());

        // Picture chooser (friendly names)
        pictureChooser = new ComboBox<>();
        pictureChooser.getItems().addAll(
                "Blue Monkey",
                "Green Monkey",
                "Pink Monkey",
                "Yellow Monkey"
        );
        pictureChooser.setPromptText("Choose Profile Picture");
        pictureChooser.setMaxWidth(260);
        pictureChooser.setStyle(
                "-fx-background-color: rgba(0,0,0,0.65);" +
                        "-fx-border-color:#2A2416; -fx-border-width:2;" +
                        "-fx-text-fill:#F5F0C8;"
        );

        feedbackText = new Text("");
        feedbackText.setFont(app.uiFont(18));
        feedbackText.setFill(Color.RED);

        Button signUpButton = app.gameButton("Create Account");
        signUpButton.setOnAction(e -> handleSignUp());

        Button goToSignIn = app.gameButton("Already Have an Account? Sign In");
        goToSignIn.setOnAction(e -> app.goToSignIn());

        content.getChildren().addAll(
                title,
                grid,
                showPasswordBox,
                pictureChooser,
                feedbackText,
                signUpButton,
                goToSignIn
        );

        setCenter(content);
    }

    private TextField makeField(String placeholder) {
        TextField f = new TextField();
        f.setPromptText(placeholder);

        style(f);

        // FIXED WIDTH — EXACTLY 260px
        f.setPrefWidth(260);
        f.setMinWidth(260);
        f.setMaxWidth(260);

        return f;
    }

    private PasswordField makePasswordField(String placeholder) {
        PasswordField p = new PasswordField();
        p.setPromptText(placeholder);

        style(p);

        p.setPrefWidth(260);
        p.setMinWidth(260);
        p.setMaxWidth(260);

        return p;
    }

    private void style(TextField f) {
        f.setFont(app.uiFont(18));
        f.setPadding(new Insets(12));
        f.setStyle(
                "-fx-background-color: rgba(0,0,0,0.65);" +
                        "-fx-border-color:#2A2416; -fx-border-width:2;" +
                        "-fx-text-fill:#F5F0C8;"
        );
    }

    private void togglePasswordVisibility() {
        boolean show = showPasswordBox.isSelected();

        if (show) {
            passwordVisible.setText(passwordField.getText());
            confirmPasswordVisible.setText(confirmPasswordField.getText());

            passwordField.setManaged(false);
            passwordField.setVisible(false);
            confirmPasswordField.setManaged(false);
            confirmPasswordField.setVisible(false);

            passwordVisible.setManaged(true);
            passwordVisible.setVisible(true);
            confirmPasswordVisible.setManaged(true);
            confirmPasswordVisible.setVisible(true);

        } else {
            passwordField.setText(passwordVisible.getText());
            confirmPasswordField.setText(confirmPasswordVisible.getText());

            passwordVisible.setManaged(false);
            passwordVisible.setVisible(false);
            confirmPasswordVisible.setManaged(false);
            confirmPasswordVisible.setVisible(false);

            passwordField.setManaged(true);
            passwordField.setVisible(true);
            confirmPasswordField.setManaged(true);
            confirmPasswordField.setVisible(true);
        }
    }

    private void handleSignUp() {

        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        String password = showPasswordBox.isSelected()
                ? passwordVisible.getText()
                : passwordField.getText();

        String confirmPassword = showPasswordBox.isSelected()
                ? confirmPasswordVisible.getText()
                : confirmPasswordField.getText();

        if (!password.equals(confirmPassword)) {
            feedbackText.setFill(Color.RED);
            feedbackText.setText("Passwords do not match.");
            return;
        }

        if (name.isEmpty() || username.isEmpty() ||
                email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            feedbackText.setFill(Color.RED);
            feedbackText.setText("All fields are required.");
            return;
        }

        if (UserDatabase.userExists(username)) {
            feedbackText.setFill(Color.RED);
            feedbackText.setText("Username already exists.");
            return;
        }

        // Friendly → actual PNG mapping
        String picture = switch (pictureChooser.getValue()) {
            case "Blue Monkey" -> "blue.png";
            case "Green Monkey" -> "green.png";
            case "Pink Monkey" -> "pink.png";
            case "Yellow Monkey" -> "yellow.png";
            default -> User.DEFAULT_PICTURE;
        };

        User user = new User(name, username, email, phone, password, picture);
        UserDatabase.saveUser(user);

        feedbackText.setFill(Color.LIGHTGREEN);
        feedbackText.setText("Account created successfully!");

        app.goToSignIn();
    }

    private void buildBottomBar() {
        Button backBtn = app.createBackButton();

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btn = app.gameButton("Sign In / Sign Up");
        btn.setOnAction(e -> app.goToSignIn());

        HBox bottom = new HBox(10, backBtn, spacer, btn);
        bottom.setPadding(new Insets(20));
        bottom.setAlignment(Pos.CENTER_LEFT);

        setBottom(bottom);
    }
}