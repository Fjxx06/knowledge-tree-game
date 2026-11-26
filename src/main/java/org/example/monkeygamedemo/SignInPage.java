package org.example.monkeygamedemo;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class SignInPage extends BorderPane {

    private final HelloApplication app;

    private TextField usernameField;
    private PasswordField passwordField;

    private TextField passwordVisible;
    private CheckBox showPasswordBox;

    private Text feedbackText;

    public SignInPage(HelloApplication app) {
        this.app = app;

        setBackground(app.imageBackground());
        setPadding(new Insets(0));

        buildUI();
        buildBottomBar();

        Platform.runLater(() -> this.requestFocus());
    }

    private void buildUI() {

        VBox content = new VBox(25);
        content.setAlignment(Pos.CENTER);

        Text title = new Text("Sign In");
        title.setFill(Color.web("#F5F0C8"));
        title.setFont(app.titleFont(46));

        usernameField = makeField("Username");
        passwordField = makePasswordField("Password");

        passwordVisible = makeField("Password");
        passwordVisible.setVisible(false);
        passwordVisible.setManaged(false);

        showPasswordBox = new CheckBox("Show Password");
        showPasswordBox.setTextFill(Color.web("#F5F0C8"));
        showPasswordBox.setFont(app.uiFont(16));
        showPasswordBox.setOnAction(e -> togglePasswordVisibility());

        feedbackText = new Text("");
        feedbackText.setFont(app.uiFont(18));
        feedbackText.setFill(Color.RED);

        Button signInBtn = app.gameButton("Sign In");
        signInBtn.setOnAction(e -> handleLogin());

        Button goToSignUp = app.gameButton("Don't Have an Account? Create One!");
        goToSignUp.setOnAction(e -> app.goToSignUp());

        content.getChildren().addAll(
                title,
                usernameField,
                passwordField,
                passwordVisible,
                showPasswordBox,
                feedbackText,
                signInBtn,
                goToSignUp
        );

        setCenter(content);
    }

    private void handleLogin() {
        feedbackText.setFill(Color.RED);

        String username = usernameField.getText().trim();
        String password = showPasswordBox.isSelected()
                ? passwordVisible.getText()
                : passwordField.getText();

        User u = app.tryLogin(username, password);

        if (u == null) {
            feedbackText.setText("Wrong username or password.\nAre you sure you have an account?");
            return;
        }

        feedbackText.setFill(Color.LIGHTGREEN);
        feedbackText.setText("Login successful!");
    }

    private void buildBottomBar() {
        Button backBtn = app.createBackButton();

        Button btn = app.gameButton(app.isLoggedIn ? "Log Out" : "Sign In / Sign Up");

        btn.setOnAction(e -> {
            if (app.isLoggedIn) app.logOut();
            else app.goToSignIn();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottom = new HBox(10, backBtn, spacer, btn);
        bottom.setPadding(new Insets(20));
        bottom.setAlignment(Pos.CENTER_LEFT);

        setBottom(bottom);
    }

    private TextField makeField(String placeholder) {
        TextField f = new TextField();
        f.setPromptText(placeholder);
        style(f);
        return f;
    }

    private PasswordField makePasswordField(String placeholder) {
        PasswordField p = new PasswordField();
        p.setPromptText(placeholder);
        style(p);
        return p;
    }

    private void style(TextField f) {
        f.setFont(app.uiFont(18));
        f.setMaxWidth(260);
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
            passwordField.setVisible(false);
            passwordField.setManaged(false);

            passwordVisible.setVisible(true);
            passwordVisible.setManaged(true);

        } else {
            passwordField.setText(passwordVisible.getText());
            passwordVisible.setVisible(false);
            passwordVisible.setManaged(false);

            passwordField.setVisible(true);
            passwordField.setManaged(true);
        }
    }
}
