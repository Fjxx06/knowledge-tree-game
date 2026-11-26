package org.example.monkeygamedemo;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class SettingsPage extends BorderPane {

    private final HelloApplication app;
    private final Runnable backAction;
    private final boolean standalone;

    /**
     * Normal constructor: used by HelloApplication.
     * Back button = app.createBackButton(), bottom bar shows Profile / Sign In.
     */
    public SettingsPage(HelloApplication app) {
        this(app, null);
    }

    /**
     * Standalone constructor: used in-game (e.g., from Level_1).
     * When backAction != null, the Back button will run that callback
     * instead of using HelloApplication navigation.
     *
     * If app is null, the page will use local fonts/styles and a simple
     * dark background, but the main layout is the same.
     */
    public SettingsPage(HelloApplication app, Runnable backAction) {
        this.app = app;
        this.backAction = backAction;
        this.standalone = (app == null);

        if (!standalone) {
            setBackground(app.imageBackground());
        } else {
            // Simple dark overlay-style background for in-game use
            setBackground(new Background(
                    new BackgroundFill(
                            Color.rgb(0, 0, 0, 0.85),
                            CornerRadii.EMPTY,
                            Insets.EMPTY
                    )
            ));
        }

        setPadding(new Insets(0));

        buildUI();
        buildBottomBar();
    }

    // ---------------------------------------------------------------
    // MAIN CONTENT
    // ---------------------------------------------------------------
    private void buildUI() {

        VBox content = new VBox(35);
        content.setAlignment(Pos.CENTER);

        Text title = new Text("Settings");
        title.setFill(Color.web("#F5F0C8"));

        if (!standalone) {
            title.setFont(app.titleFont(48));
        } else {
            title.setFont(Font.font("BoldPixels", 36));
        }

        Button musicButton = standalone
                ? localGameButton("Music Settings")
                : app.gameButton("Music Settings");

        Button sfxButton = standalone
                ? localGameButton("Sound Effects")
                : app.gameButton("Sound Effects");

        musicButton.setOnAction(e -> System.out.println("Music settings (not implemented)"));
        sfxButton.setOnAction(e -> System.out.println("SFX settings (not implemented)"));

        content.getChildren().addAll(title, musicButton, sfxButton);

        setCenter(content);
    }

    // ---------------------------------------------------------------
    // BOTTOM BAR
    // ---------------------------------------------------------------
    private void buildBottomBar() {

        Button backBtn;
        Button authBtn = null;

        // If we have a custom backAction (in-game use), use that
        if (backAction != null) {
            if (standalone) {
                backBtn = localGameButton("Back");
            } else {
                backBtn = app.gameButton("Back");
            }
            backBtn.setOnAction(e -> backAction.run());
        } else {
            // Normal HelloApplication behavior
            backBtn = app.createBackButton();
        }

        if (!standalone) {
            authBtn = app.gameButton(
                    app.currentUser != null ? "Profile" : "Sign In / Sign Up"
            );

            authBtn.setOnAction(e -> {
                if (app.currentUser != null) {
                    app.goToProfile();
                } else {
                    app.goToSignIn();
                }
            });
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottom;
        if (!standalone) {
            bottom = new HBox(10, backBtn, spacer, authBtn);
        } else {
            bottom = new HBox(10, backBtn);
        }

        bottom.setPadding(new Insets(20));
        bottom.setAlignment(Pos.CENTER_LEFT);

        setBottom(bottom);
    }

    // ---------------------------------------------------------------
    // LOCAL BUTTON STYLE (for standalone mode)
    // ---------------------------------------------------------------
    private Button localGameButton(String text) {
        Button b = new Button(text);
        b.setFont(Font.font("BoldPixels", 22));
        b.setTextFill(Color.web("#3A2B12"));
        b.setMinWidth(260);
        b.setPadding(new Insets(10, 20, 10, 20));

        String baseStyle =
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;";

        String hoverStyle =
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;";

        b.setStyle(baseStyle);
        b.setOnMouseEntered(e -> b.setStyle(hoverStyle));
        b.setOnMouseExited(e -> b.setStyle(baseStyle));

        return b;
    }
}