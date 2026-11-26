package org.example.monkeygamedemo;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.scene.shape.Path;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.Rectangle;
import javafx.animation.PathTransition;
import javafx.util.Duration;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.scene.text.Font;
import javafx.geometry.Rectangle2D;

public class Level_4 extends Application {

    private int currentQuestionIndex = 0;
    private String[] questions;
    private String[] correctAnswers;
    private Label questionLabel;
    private TextField answerField;
    private ImageView monkeyView;
    private Path[] paths;

    private Image idleImage1;
    private Image idleImage2;
    private Image readyImage;
    private Image jumpImage;
    private Image bananaFullImage;
    private Image bananaEmptyImage;
    private ImageView[] bananaViews;
    private int bananasLeft = 3;
    private Button restartButton;
    private Button menuButton;
    private Button nextLevelButton;
    private Button resumeButton;
    private Button settingsButton;
    private Button quitButton;
    private Label timerLabel;
    private Image levelCompleteImage;
    private ImageView levelCompleteView;
    private Timeline idleAnimation;
    private Timeline timerTimeline;
    private int elapsedSeconds = 0;
    private boolean menuTimerPaused = false;

    // Progress bar sprites
    private Image progEmptyImage;
    private Image prog1Image;
    private Image prog2Image;
    private Image prog3Image;
    private Image prog4Image;
    private Image prog5Image;
    private ImageView progView;

    private Image gameOverImage;
    private ImageView gameOverView;

    // helper to grab (or create) the stats object for Level 4 for the logged-in user
    private levelStats getLevel4Stats() {

        // if no one is logged in or the current user is missing,
        // we can't read or store any stats for this level
        if (!HelloApplication.globalLoggedIn || HelloApplication.globalCurrentUser == null) {
            return null;
        }

        // get the currently logged-in user from the global application state
        User u = HelloApplication.globalCurrentUser;

        // make sure the levelStats map exists on the user
        // this map stores stats objects for each level by level number
        if (u.levelStats == null) {
            u.levelStats = new java.util.HashMap<>();
        }

        // try to fetch the stats object for Level 4
        // key = 4 corresponds to Level 4
        levelStats stats = u.levelStats.get(4); // Level 4 ID

        // if this is the user's first time playing Level 3,
        // there won't be a stats entry yet, so create one
        if (stats == null) {
            stats = new levelStats();
            u.levelStats.put(4, stats);
        }

        // return the stats object so Level 4 can update best time, completion, etc.
        return stats;
    }


    @Override
    public void start(Stage stage) {
// -------------------- BACKGROUND IMAGE --------------------
// load the jungle background from the resources folder
        Image bgImage = new Image(getClass().getResource("background.jpg").toExternalForm());

// display it using an ImageView so it can be added to the scene graph
        ImageView bgView = new ImageView(bgImage);

// keep the image proportions (later I scale it to cover 1280x720 without distortion)
        bgView.setPreserveRatio(true);

// keep pixel art crisp (no blur smoothing)
        bgView.setSmooth(false);


// -------------------- LOAD ALL SPRITES (MONKEY / UI / BANNERS) --------------------
// monkey idle animation frames
        idleImage1 = new Image(getClass().getResource("Monkey_IDLE_1_FINALL.png").toExternalForm());
        idleImage2 = new Image(getClass().getResource("Monkey_IDLE_2_FINALL.png").toExternalForm());

// monkey "ready" pose (before moving) and "jump" pose (during path transition)
        readyImage = new Image(getClass().getResource("monkey_ready_to.png").toExternalForm());
        jumpImage = new Image(getClass().getResource("monkey_jump.png").toExternalForm());

// banana lives (full = still alive, empty = lost a life)
        bananaFullImage = new Image(getClass().getResource("banana_heart_FINAL.png").toExternalForm());
        bananaEmptyImage = new Image(getClass().getResource("banana_unheart_FINAL.png").toExternalForm());

// progress bar states (empty → 1 → 2 → 3 → 4 → 5)
        progEmptyImage = new Image(getClass().getResource("progempt.png").toExternalForm());
        prog1Image    = new Image(getClass().getResource("prog1.png").toExternalForm());
        prog2Image    = new Image(getClass().getResource("prog2.png").toExternalForm());
        prog3Image    = new Image(getClass().getResource("prog3.png").toExternalForm());
        prog4Image    = new Image(getClass().getResource("prog4.png").toExternalForm());
        prog5Image    = new Image(getClass().getResource("prog5.png").toExternalForm());

// banners shown at end states
        gameOverImage = new Image(getClass().getResource("gameover.png").toExternalForm());
        levelCompleteImage = new Image(getClass().getResource("lvlcomplete.png").toExternalForm());


// -------------------- BANANA LIVES UI SETUP --------------------
// store the 3 banana ImageViews so I can flip them full → empty when the user answers wrong
        bananaViews = new ImageView[3];


// -------------------- BANANA LAYOUT VALUES --------------------
// how big the bananas should look on screen
        double bananaSize = 90;

// spacing between each banana icon
        double bananaSpacing = 5;

// distance from the top-left corner of the window
        double bananaMargin = 10;

// starting position for the banana row (top-left)
        double bananasStartX = bananaMargin;
        double bananasY = bananaMargin;


// -------------------- BANANA IMAGE CROP VALUES --------------------
// the banana images are big and have lots of transparent space,
// so I crop a smaller centered region so the sprite looks clean
        double bananaCropWidth = Math.min(140, bananaFullImage.getWidth());
        double bananaCropHeight = Math.min(140, bananaFullImage.getHeight());

// center the crop box inside the image
        double bananaCropX = (bananaFullImage.getWidth() - bananaCropWidth) / 2.0;
        double bananaCropY = (bananaFullImage.getHeight() - bananaCropHeight) / 2.0;


// -------------------- MONKEY IMAGEVIEW SETUP --------------------
// start the monkey in idle frame 1
        monkeyView = new ImageView(idleImage1);

// crop the monkey sprite sheet to only the monkey area
// (these coords were tuned until the monkey is framed properly)
        monkeyView.setViewport(new Rectangle2D(220, 110, 200, 200));

// scale the cropped monkey to a reasonable size on screen
        monkeyView.setFitWidth(150);
        monkeyView.setFitHeight(150);

// keep aspect ratio so the sprite isn't stretched
        monkeyView.setPreserveRatio(true);

// flip horizontally so he starts facing the direction I want
        monkeyView.setScaleX(-1);

// starting position (on the main branch)
        monkeyView.setLayoutX(600);
        monkeyView.setLayoutY(560);


// -------------------- ROOT NODE + RESTART BUTTON --------------------
// root Group holds everything (background first so it's behind everything)
        Group root = new Group(bgView);

// restart button is only shown after game over happens
        restartButton = new Button("Restart");

// pixel font to match the game UI theme
        restartButton.setFont(Font.font("BoldPixels", 22));

// jungle/brown text color that matches the button theme
        restartButton.setTextFill(Color.web("#3A2B12"));

// consistent button sizing (same width as main menu buttons)
        restartButton.setMinWidth(260);
        restartButton.setPrefWidth(260);
// padding gives it that chunky button look and improves readability
// (top/right/bottom/left padding inside the Restart button)
        restartButton.setPadding(new Insets(10, 20, 10, 20));

// ------------------------------------------------------------------------
// Restart button styling (base + hover)
// We build CSS strings once, then swap them on mouse enter/exit.
// ------------------------------------------------------------------------

// base style = yellow background, dark brown border/text (default look)
        String restartBaseStyle =
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;";

// hover style = darker background, yellow-ish text (hover feedback)
        String restartHoverStyle =
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;";

// apply the default (base) style immediately
        restartButton.setStyle(restartBaseStyle);

// when mouse enters the button, swap to hover style
        restartButton.setOnMouseEntered(e -> restartButton.setStyle(restartHoverStyle));

// when mouse leaves the button, swap back to base style
        restartButton.setOnMouseExited(e -> restartButton.setStyle(restartBaseStyle));

// initially hidden; gameOver() will position it under the game over image
        restartButton.setVisible(false);   // don't show restart until the player loses
        restartButton.setDisable(true);    // prevent clicks until we explicitly enable it

// clicking Restart resets the whole level state (bananas/questions/timer/monkey/etc.)
        restartButton.setOnAction(e -> resetGame());


// ------------------------------------------------------------------------
// Create buttons used during gameplay (menu + next level + pause menu)
// ------------------------------------------------------------------------

// Top-right Menu button (opens the in-game pause menu overlay)
        menuButton = new Button("Menu");
        menuButton.setFont(Font.font("BoldPixels", 22));       // pixel font to match game theme
        menuButton.setTextFill(Color.web("#3A2B12"));          // dark brown text color
        menuButton.setMinWidth(260);                           // consistent width across buttons
        menuButton.setPrefWidth(260);
        menuButton.setPadding(new Insets(10, 20, 10, 20));     // internal padding for chunky feel

// Next Level button (only appears after levelCompleted())
        nextLevelButton = new Button("Next Level");
        nextLevelButton.setFont(Font.font("BoldPixels", 22));
        nextLevelButton.setTextFill(Color.web("#3A2B12"));
        nextLevelButton.setMinWidth(260);
        nextLevelButton.setPrefWidth(260);
        nextLevelButton.setPadding(new Insets(10, 20, 10, 20));

// In-game menu buttons (shown centered when openMenu() is called)
        resumeButton = new Button("Resume");
        resumeButton.setFont(Font.font("BoldPixels", 22));
        resumeButton.setTextFill(Color.web("#3A2B12"));
        resumeButton.setMinWidth(260);
        resumeButton.setPrefWidth(260);
        resumeButton.setPadding(new Insets(10, 20, 10, 20));

        settingsButton = new Button("Settings");
        settingsButton.setFont(Font.font("BoldPixels", 22));
        settingsButton.setTextFill(Color.web("#3A2B12"));
        settingsButton.setMinWidth(260);
        settingsButton.setPrefWidth(260);
        settingsButton.setPadding(new Insets(10, 20, 10, 20));

        quitButton = new Button("Quit");
        quitButton.setFont(Font.font("BoldPixels", 22));
        quitButton.setTextFill(Color.web("#3A2B12"));
        quitButton.setMinWidth(260);
        quitButton.setPrefWidth(260);
        quitButton.setPadding(new Insets(10, 20, 10, 20));


// ------------------------------------------------------------------------
// Shared styling for Menu / NextLevel / Resume / Settings / Quit
// Same CSS strings reused so all buttons look consistent.
// ------------------------------------------------------------------------

// base style for all menu-style buttons
        String menuBaseStyle =
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;";

// hover style for all menu-style buttons
        String menuHoverStyle =
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;";


// ------------------------------------------------------------------------
// Hook Menu button behavior (top-right)
// ------------------------------------------------------------------------

// apply base style to Menu button
        menuButton.setStyle(menuBaseStyle);

// hover effects for Menu button
        menuButton.setOnMouseEntered(e -> menuButton.setStyle(menuHoverStyle));
        menuButton.setOnMouseExited(e -> menuButton.setStyle(menuBaseStyle));

// clicking Menu opens the pause menu and pauses timer (handled in openMenu())
        menuButton.setOnAction(e -> openMenu());


// ------------------------------------------------------------------------
// Next Level button styling + initial state
// ------------------------------------------------------------------------

// apply base style to Next Level button
        nextLevelButton.setStyle(menuBaseStyle);

// hover effects for Next Level button
        nextLevelButton.setOnMouseEntered(e -> nextLevelButton.setStyle(menuHoverStyle));
        nextLevelButton.setOnMouseExited(e -> nextLevelButton.setStyle(menuBaseStyle));

// Initially hidden; will be positioned and shown in levelCompleted()
        nextLevelButton.setVisible(false);   // only show after winning
        nextLevelButton.setDisable(true);    // only enable after winning


// ------------------------------------------------------------------------
// Resume / Settings / Quit styling
// ------------------------------------------------------------------------

// Resume button style + hover
        resumeButton.setStyle(menuBaseStyle);
        resumeButton.setOnMouseEntered(e -> resumeButton.setStyle(menuHoverStyle));
        resumeButton.setOnMouseExited(e -> resumeButton.setStyle(menuBaseStyle));

// Settings button style + hover
        settingsButton.setStyle(menuBaseStyle);
        settingsButton.setOnMouseEntered(e -> settingsButton.setStyle(menuHoverStyle));
        settingsButton.setOnMouseExited(e -> settingsButton.setStyle(menuBaseStyle));

// Quit button style + hover
        quitButton.setStyle(menuBaseStyle);
        quitButton.setOnMouseEntered(e -> quitButton.setStyle(menuHoverStyle));
        quitButton.setOnMouseExited(e -> quitButton.setStyle(menuBaseStyle));


// ------------------------------------------------------------------------
// Wire up button actions for the in-game menu
// ------------------------------------------------------------------------

// Resume = close menu and continue the level (also resumes timer if it was paused)
        resumeButton.setOnAction(e -> closeMenu());

// Settings = open a new Settings window on top of the level
        settingsButton.setOnAction(e -> {

            // Create a separate stage for settings (new window)
            Stage settingsStage = new Stage();

            // SettingsPage takes (something, callback). Callback runs when user closes settings.
            SettingsPage page = new SettingsPage(
                    null,
                    () -> {
                        settingsStage.close();   // close settings window
                        closeMenu();             // return to the level and resume gameplay
                    }
            );

            // Background image for the settings window
            Image welcomeImage = new Image(
                    getClass().getResource("WelcomePage.png").toExternalForm()
            );
            ImageView welcomeView = new ImageView(welcomeImage);
            welcomeView.setPreserveRatio(true);  // keep aspect ratio when scaling

            // Scale the background image to "cover" 1280x720 (no black bars)
            double targetW = 1280;
            double targetH = 720;
            double sx = targetW / welcomeImage.getWidth();
            double sy = targetH / welcomeImage.getHeight();
            double scale = Math.max(sx, sy);
            welcomeView.setFitWidth(welcomeImage.getWidth() * scale);
            welcomeView.setFitHeight(welcomeImage.getHeight() * scale);

            // Use StackPane so the background stays behind and SettingsPage sits on top
            StackPane settingsRoot = new StackPane();
            settingsRoot.getChildren().addAll(welcomeView, page);

            // Center SettingsPage in the window
            StackPane.setAlignment(page, Pos.CENTER);

            // Build and show the settings scene
            Scene settingsScene = new Scene(settingsRoot, 1280, 720);
            settingsStage.setScene(settingsScene);
            settingsStage.setTitle("Settings");
            settingsStage.setResizable(false);
            settingsStage.show();
        });

// Quit = go back to Level_Map and close the current level window
        quitButton.setOnAction(e -> {
            try {
                Level_Map map = new Level_Map();   // create the map screen
                Stage mapStage = new Stage();      // new window for the map
                map.start(mapStage);               // show the map UI
                stage.close();                     // close current level window
            } catch (Exception ex) {
                ex.printStackTrace();              // debug if something goes wrong
            }
        });


// ------------------------------------------------------------------------
// Position the Menu button in the top-right of the 1280x720 window
// ------------------------------------------------------------------------

        double menuMargin = 15;                    // distance from edges
        double menuWidth = menuButton.getPrefWidth();
        menuButton.setLayoutX(1280 - menuWidth - menuMargin);
        menuButton.setLayoutY(menuMargin);


// ------------------------------------------------------------------------
// Add top-right buttons to the root group (visible all game long)
// ------------------------------------------------------------------------

        root.getChildren().add(menuButton);
        root.getChildren().add(nextLevelButton);


// ------------------------------------------------------------------------
// Layout the pause-menu buttons in the center as a vertical stack
// (they start hidden and only appear when openMenu() is called)
// ------------------------------------------------------------------------

        double centerX = 1280 / 2.0;
        double centerY = 720 / 2.0;
        double buttonSpacing = 70;                 // vertical gap between buttons

// compute the X so buttons are centered horizontally
        double stackWidth = resumeButton.getPrefWidth() > 0 ? resumeButton.getPrefWidth() : 200;
        double baseX = centerX - stackWidth / 2.0;

// place each button (same X, different Y)
        resumeButton.setLayoutX(baseX);
        resumeButton.setLayoutY(centerY - buttonSpacing);

        settingsButton.setLayoutX(baseX);
        settingsButton.setLayoutY(centerY);

        quitButton.setLayoutX(baseX);
        quitButton.setLayoutY(centerY + buttonSpacing);

// start hidden/disabled so the menu isn't open at the beginning
        resumeButton.setVisible(false);
        resumeButton.setDisable(true);

        settingsButton.setVisible(false);
        settingsButton.setDisable(true);

        quitButton.setVisible(false);
        quitButton.setDisable(true);

// add pause-menu buttons to the scene graph (they will be shown/hidden later)
        root.getChildren().addAll(resumeButton, settingsButton, quitButton);


// ------------------------------------------------------------------------
// Create the scene and add the Restart button (restart is shown only on game over)
// ------------------------------------------------------------------------

        Scene scene = new Scene(root, 1280, 720);
        root.getChildren().add(restartButton);


// ------------------------------------------------------------------------
// Progress bar UI (bottom-right). Starts empty and updates per question.
// ------------------------------------------------------------------------

// Progress bar in the bottom-right corner of the screen
        progView = new ImageView(progEmptyImage);

// Preserve the image's natural aspect ratio
        progView.setPreserveRatio(true);

// Choose a fixed height and compute width from the image's aspect ratio
        double progHeight = 60;
        double aspect = progEmptyImage.getWidth() / progEmptyImage.getHeight();
        double progWidth = progHeight * aspect;

// apply computed size
        progView.setFitHeight(progHeight);
        progView.setFitWidth(progWidth);

// compute bottom-right position with a margin
        double margin = 10;
        double progX = 1280 - progWidth - margin;
        double progY = 720 - progHeight - margin;

// place the progress bar
        progView.setLayoutX(progX);
        progView.setLayoutY(progY);

// add to scene graph so it appears on screen
        root.getChildren().add(progView);


// ------------------------------------------------------------------------
// Game Over banner (hidden until gameOver() is triggered)
// ------------------------------------------------------------------------

// Game over banner, initially hidden
        gameOverView = new ImageView(gameOverImage);
        gameOverView.setPreserveRatio(true);
        gameOverView.setFitWidth(500);

// center the banner horizontally and place it near the top
        double goX = (1280 - 500) / 2.0;
        double goY = 180;
        gameOverView.setLayoutX(goX);
        gameOverView.setLayoutY(goY);

// start hidden until player loses
        gameOverView.setVisible(false);

// add to root so it can be shown later
        root.getChildren().add(gameOverView);


// ------------------------------------------------------------------------
// Level Complete banner (hidden until levelCompleted() is triggered)
// ------------------------------------------------------------------------

// Level completed banner, initially hidden
        levelCompleteView = new ImageView(levelCompleteImage);
        levelCompleteView.setPreserveRatio(true);
        levelCompleteView.setFitWidth(500);

// center the banner horizontally and place it near the top
        double lcX = (1280 - 500) / 2.0;
        double lcY = 180;
        levelCompleteView.setLayoutX(lcX);
        levelCompleteView.setLayoutY(lcY);

// start hidden until player wins
        levelCompleteView.setVisible(false);

// add to root so it can be shown later
        root.getChildren().add(levelCompleteView);

// ------------------------------------------------------------------------
// Lives UI (3 bananas). Each banana is an ImageView showing a cropped region.
// When the player answers wrong, you swap the rightmost banana to empty.
// ------------------------------------------------------------------------

        for (int i = 0; i < 3; i++) {
            // create one banana image view (starts as "full")
            ImageView bananaView = new ImageView(bananaFullImage);

            // crop to only the center of the big banana image so it looks clean on screen
            bananaView.setViewport(new Rectangle2D(bananaCropX, bananaCropY, bananaCropWidth, bananaCropHeight));

            // force the banana to a consistent on-screen size
            bananaView.setFitWidth(bananaSize);
            bananaView.setFitHeight(bananaSize);

            // keep the original banana aspect ratio while scaling
            bananaView.setPreserveRatio(true);

            // compute X position: start + i * (size + spacing)
            double x = bananasStartX + i * (bananaSize + bananaSpacing);

            // place banana i at (x, bananasY)
            bananaView.setLayoutX(x);
            bananaView.setLayoutY(bananasY);

            // store it so loseBanana() can access and swap images later
            bananaViews[i] = bananaView;

            // add the banana to the scene graph so it appears
            root.getChildren().add(bananaView);
        }


// ------------------------------------------------------------------------
// Timer label under the bananas (format: "Time mm:ss")
// ------------------------------------------------------------------------

// initial label text
        timerLabel = new Label("Time 00:00");

// place it under the banana row
        double timerX = bananasStartX;
        double timerY = bananasY + bananaSize + 10;

// apply label position
        timerLabel.setLayoutX(timerX);
        timerLabel.setLayoutY(timerY);

// make the text visible over dark backgrounds
        timerLabel.setTextFill(Color.WHITE);

// use monospaced font to look pixel-like and keep digits aligned
        timerLabel.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 18; -fx-font-weight: bold;");

// add label to screen
        root.getChildren().add(timerLabel);


// ------------------------------------------------------------------------
// Timer timeline: increments elapsedSeconds every 1 second and updates label
// ------------------------------------------------------------------------

// start the counter from 0
        elapsedSeconds = 0;

// timeline that fires once per second
        timerTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {

                    // add 1 second
                    elapsedSeconds++;

                    // compute mm:ss
                    int minutes = elapsedSeconds / 60;
                    int seconds = elapsedSeconds % 60;

                    // update label with zero padding (e.g., 02:07)
                    timerLabel.setText(String.format("Time %02d:%02d", minutes, seconds));
                })
        );

// repeat forever until you stop it (game over / level complete / menu pause)
        timerTimeline.setCycleCount(Animation.INDEFINITE);

// start the timer
        timerTimeline.play();


// ------------------------------------------------------------------------
// Background image "cover" scaling to fill 1280x720 with no black bars
// (it may crop off edges, same idea as CSS background-size: cover)
// ------------------------------------------------------------------------

        double targetW = 1280;
        double targetH = 720;

// scale needed to reach the target width/height
        double sx = targetW / bgImage.getWidth();
        double sy = targetH / bgImage.getHeight();

// choose the bigger scale so both width AND height are fully covered
        double scale = Math.max(sx, sy);

// apply scaled size to the background ImageView
        bgView.setFitWidth(bgImage.getWidth() * scale);
        bgView.setFitHeight(bgImage.getHeight() * scale);


// ------------------------------------------------------------------------
// Question panel (left side): dark semi-transparent rectangle + gold border
// Then a Label for the question, a TextField for input, and a Submit button.
// ------------------------------------------------------------------------

        double boxX = 60;
        double boxY = 380;
        double boxWidth = 420;
        double boxHeight = 300;

// background panel rectangle
        Rectangle questionBox = new Rectangle(boxX, boxY, boxWidth, boxHeight);

// dark, semi-transparent jungle panel fill
        questionBox.setFill(Color.rgb(20, 15, 5, 0.85));

// gold border outline
        questionBox.setStroke(Color.web("#E7B935"));
        questionBox.setStrokeWidth(3);

// rounded corners
        questionBox.setArcWidth(20);
        questionBox.setArcHeight(20);


// ------------------------------------------------------------------------
// Question bank + correct answers (same index)
// Each question is multiple-choice but user types a/b/c.
// ------------------------------------------------------------------------

        questions = new String[]{
                "Q1. Verification asks:\n" +
                        "\n" +
                        "A. Are we building the product right?\n" +
                        "B. Will the system sell well?\n" +
                        "C. Is the user interface colorful?",
                "Q2. Unit testing focuses on:\n" +
                        "\n" +
                        "A. Testing the database\n" +
                        "B. Testing individual program components\n" +
                        "C. Testing the whole system at once",
                "Q3. The goal of integration testing is to check:\n" +
                        "\n" +
                        "A. How components interact together\n" +
                        "B. How well the UI looks\n" +
                        "C. Only the performance of the system",
                "Q4. Black-box testing means the tester:\n" +
                        "\n" +
                        "A. Has full access to internal code\n" +
                        "B. Tests without knowing internal program details\n" +
                        "C. Only tests the database",
                "Q5. User Acceptance Testing (UAT) is performed to:\n" +
                        "\n" +
                        "A. Test low-level code logic\n" +
                        "B. Ensure the system meets end-user needs\n" +
                        "C. Evaluate developer skills"
        };

// correct answers correspond to each question index
        correctAnswers = new String[]{
                "a",
                "b",
                "a",
                "b",
                "b"
        };


// ------------------------------------------------------------------------
// Question label: shows current question text (starts at Q1)
// ------------------------------------------------------------------------

        questionLabel = new Label(questions[0]);

// place inside the panel with padding
        questionLabel.setLayoutX(boxX + 20);
        questionLabel.setLayoutY(boxY + 20);

// width slightly smaller than the box so it wraps nicely
        questionLabel.setPrefWidth(boxWidth - 40);

// allow multi-line wrapping
        questionLabel.setWrapText(true);

// light gold-ish text so it matches theme
        questionLabel.setTextFill(Color.web("#F8E6B0"));

// pixel font + bold, readable size
        questionLabel.setStyle(
                "-fx-font-family: 'BoldPixels';" +
                        "-fx-font-size: 22;" +
                        "-fx-font-weight: bold;"
        );


// ------------------------------------------------------------------------
// Answer field: player types a/b/c and presses Enter or Submit
// ------------------------------------------------------------------------

        answerField = new TextField();

// place near bottom of the panel
        answerField.setLayoutX(boxX + 20);
        answerField.setLayoutY(boxY + boxHeight - 65);

// width leaves space for Submit button on the right
        answerField.setPrefWidth(boxWidth - 140);

// pressing Enter triggers handleAnswer()
        answerField.setOnAction(e -> handleAnswer());

// themed textfield style
        answerField.setStyle(
                "-fx-font-family: 'BoldPixels';" +
                        "-fx-font-size: 18;" +
                        "-fx-text-fill: #F8E6B0;" +
                        "-fx-control-inner-background: rgba(10,10,10,0.85);" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #E7B935;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-focus-color: #E7B935;" +
                        "-fx-faint-focus-color: transparent;"
        );


// ------------------------------------------------------------------------
// Submit button: calls handleAnswer() and has hover styling like other buttons
// ------------------------------------------------------------------------

        Button submitButton = new Button("Submit");

// position next to the textfield
        submitButton.setLayoutX(boxX + boxWidth - 100);
        submitButton.setLayoutY(boxY + boxHeight - 65);
        submitButton.setPrefWidth(80);

// clicking calls handleAnswer()
        submitButton.setOnAction(e -> handleAnswer());

// pixel font for consistency
        submitButton.setFont(Font.font("BoldPixels", 18));
        submitButton.setTextFill(Color.web("#3A2B12"));

// base style
        submitButton.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        );

// hover style
        submitButton.setOnMouseEntered(ev -> submitButton.setStyle(
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;"
        ));

// return to base style
        submitButton.setOnMouseExited(ev -> submitButton.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        ));

// add the panel + question UI on top of the background
        root.getChildren().addAll(questionBox, questionLabel, answerField, submitButton);


// ------------------------------------------------------------------------
// Paths for monkey jumps (one per question)
// Each path starts from the same relative MoveTo, then jumps by a LineTo.
// ------------------------------------------------------------------------

        Path path1 = new Path();
        path1.getElements().add(new MoveTo(50, 60));
        path1.getElements().add(new LineTo(170, -55));

        Path path2 = new Path();
        path2.getElements().add(new MoveTo(50, 60));
        path2.getElements().add(new LineTo(-50, 0));

        Path path3 = new Path();
        path3.getElements().add(new MoveTo(50, 60));
        path3.getElements().add(new LineTo(170, -25));

        Path path4 = new Path();
        path4.getElements().add(new MoveTo(50, 60));
        path4.getElements().add(new LineTo(-10, -20));

        Path path5 = new Path();
        path5.getElements().add(new MoveTo(50, 60));
        path5.getElements().add(new LineTo(130, -40));

// store them in array so handleAnswer() can use paths[currentQuestionIndex]
        paths = new Path[]{path1, path2, path3, path4, path5};

// ------------------------------------------------------------------------
// Monkey sprite idle animation: swaps between idleImage1 and idleImage2
// ------------------------------------------------------------------------

// add the monkey sprite to the scene
        root.getChildren().add(monkeyView);

// timeline that switches sprite every 0.5 seconds
        idleAnimation = new Timeline(
                new KeyFrame(Duration.seconds(0.5), e -> {
                    if (monkeyView.getImage() == idleImage1) {
                        monkeyView.setImage(idleImage2);
                    } else {
                        monkeyView.setImage(idleImage1);
                    }
                })
        );

// loop forever while idle
        idleAnimation.setCycleCount(Animation.INDEFINITE);

// start idle animation
        idleAnimation.play();


// ------------------------------------------------------------------------
// Progress setup + stage setup
// ------------------------------------------------------------------------

// start at the first question
        currentQuestionIndex = 0;

// progress bar shows empty at start
        updateProgressBar();

// attach scene to stage
        stage.setScene(scene);

// set window title for this level
        stage.setTitle("Level 4");

// keep window size fixed
        stage.setResizable(false);

// show the window
        stage.show();
    }
    // ------------------------------------------------------------------------
// openMenu(): shows the in-game menu + pauses the timer (ONLY if it was running)
// ------------------------------------------------------------------------
    private void openMenu() {

        // if the timer exists and is currently running, pause it and remember we paused it
        if (timerTimeline != null && timerTimeline.getStatus() == Animation.Status.RUNNING) {
            menuTimerPaused = true;
            timerTimeline.stop();
        } else {
            // otherwise, don’t resume it later (because we didn’t pause it)
            menuTimerPaused = false;
        }

        // show + enable Resume button
        if (resumeButton != null) {
            resumeButton.setVisible(true);
            resumeButton.setDisable(false);
        }

        // show + enable Settings button
        if (settingsButton != null) {
            settingsButton.setVisible(true);
            settingsButton.setDisable(false);
        }

        // show + enable Quit button
        if (quitButton != null) {
            quitButton.setVisible(true);
            quitButton.setDisable(false);
        }
    }


    // ------------------------------------------------------------------------
// closeMenu(): hides the in-game menu + resumes the timer (ONLY if we paused it)
// ------------------------------------------------------------------------
    private void closeMenu() {

        // hide + disable Resume button
        if (resumeButton != null) {
            resumeButton.setVisible(false);
            resumeButton.setDisable(true);
        }

        // hide + disable Settings button
        if (settingsButton != null) {
            settingsButton.setVisible(false);
            settingsButton.setDisable(true);
        }

        // hide + disable Quit button
        if (quitButton != null) {
            quitButton.setVisible(false);
            quitButton.setDisable(true);
        }

        // resume timer ONLY if the menu was the reason we paused it
        if (timerTimeline != null && menuTimerPaused) {
            timerTimeline.play();
            menuTimerPaused = false;
        }
    }


    // ------------------------------------------------------------------------
// updateProgressBar(): swaps the progress bar image based on currentQuestionIndex
// ------------------------------------------------------------------------
    private void updateProgressBar() {

        // if the ImageView wasn't created yet, do nothing
        if (progView == null) {
            return;
        }

        // pick the correct progress image based on how many questions completed
        switch (currentQuestionIndex) {

            case 0:
                progView.setImage(progEmptyImage);
                break;

            case 1:
                progView.setImage(prog1Image);
                break;

            case 2:
                progView.setImage(prog2Image);
                break;

            case 3:
                progView.setImage(prog3Image);
                break;

            case 4:
                progView.setImage(prog4Image);
                break;

            case 5:
                progView.setImage(prog5Image);
                break;

            default:
                break;
        }
    }


    // ------------------------------------------------------------------------
// handleAnswer(): checks input, loses banana if wrong, jumps along a path if right
// ------------------------------------------------------------------------
    private void handleAnswer() {

        // stop if we're out of questions or paths aren't ready
        if (currentQuestionIndex >= questions.length || paths == null) {
            return;
        }

        // stop if player already lost all bananas
        if (bananasLeft <= 0) {
            return;
        }

        // stop idle animation while we evaluate / animate
        idleAnimation.stop();

        // read what the player typed (trim spaces)
        String userAnswer = answerField.getText().trim();

        // clear the text field after reading
        answerField.clear();

        // get correct answer for the current question
        String correct = correctAnswers[currentQuestionIndex];

        // if answer is wrong
        if (!userAnswer.equalsIgnoreCase(correct)) {

            // remove one banana
            loseBanana();

            // if that was the last banana, gameOver() was triggered inside loseBanana()
            if (bananasLeft <= 0) {
                return;
            }

            // show retry message + re-display same question
            questionLabel.setText("Try again!\n" + questions[currentQuestionIndex]);

            // make sure input field is empty
            answerField.clear();

            // resume idle animation (because we’re not jumping)
            idleAnimation.play();

            return;
        }

        // correct answer -> choose the path that matches this question index
        int pathIndex = currentQuestionIndex;
        Path currentPath = paths[pathIndex];

        // flip sprite direction depending on which path we took
        setFacingForPath(pathIndex);

        // build the path transition (the jump)
        PathTransition transition = new PathTransition();

        // how long the jump animation lasts
        transition.setDuration(Duration.seconds(0.5));

        // which path to follow
        transition.setPath(currentPath);

        // which node moves (the monkey sprite)
        transition.setNode(monkeyView);

        // don't rotate the sprite along the path
        transition.setOrientation(PathTransition.OrientationType.NONE);

        // what happens after finishing the jump
        transition.setOnFinished(e -> {

            // compute final position (layout + translate)
            double finalX = monkeyView.getLayoutX() + monkeyView.getTranslateX();
            double finalY = monkeyView.getLayoutY() + monkeyView.getTranslateY();

            // lock final position into layoutX/layoutY
            monkeyView.setLayoutX(finalX);
            monkeyView.setLayoutY(finalY);

            // reset translation so next jump starts clean
            monkeyView.setTranslateX(0);
            monkeyView.setTranslateY(0);

            // show ready pose briefly after landing
            monkeyView.setImage(readyImage);

            // short pause before returning to idle animation
            PauseTransition postPause = new PauseTransition(Duration.millis(150));
            postPause.setOnFinished(ev -> idleAnimation.play());
            postPause.play();

            // advance to next question
            currentQuestionIndex++;

            // update progress bar image
            updateProgressBar();

            // if more questions remain, show next question
            if (currentQuestionIndex < questions.length) {
                questionLabel.setText(questions[currentQuestionIndex]);
                answerField.clear();
            } else {
                // otherwise, finish the level
                questionLabel.setText("All questions completed!");
                answerField.setDisable(true);

                // stop timer when level is done
                if (timerTimeline != null) {
                    timerTimeline.stop();
                }

                // run completion screen logic
                levelCompleted();
            }
        });

        // show ready pose before the jump
        monkeyView.setImage(readyImage);

        // small delay before switching to jump image + starting movement
        PauseTransition prePause = new PauseTransition(Duration.millis(150));
        prePause.setOnFinished(ev -> {
            monkeyView.setImage(jumpImage);
            transition.play();
        });
        prePause.play();
    }


    // ------------------------------------------------------------------------
// levelCompleted(): marks the level done, stores best time, shows banner + button
// ------------------------------------------------------------------------
    private void levelCompleted() {

        // mark level 4 as completed
        Level_Map.level4Completed = true;

        // pull stats object (if logged in / exists)
        levelStats stats = getLevel4Stats();

        // save best time only if timer ran and this is better than old best
        if (stats != null && elapsedSeconds > 0 &&
                (stats.bestTimeSeconds == Integer.MAX_VALUE || elapsedSeconds < stats.bestTimeSeconds)) {
            stats.bestTimeSeconds = elapsedSeconds;
        }

        // show level complete banner
        if (levelCompleteView != null) {
            levelCompleteView.setVisible(true);
        }

        // reuse "Next Level" button as "Back to Map"
        if (nextLevelButton != null) {

            // change button text
            nextLevelButton.setText("Back to Map");

            // compute centered X position
            double nbWidth = nextLevelButton.getPrefWidth() > 0 ? nextLevelButton.getPrefWidth() : 160;
            double nbX = (1280 - nbWidth) / 2.0;

            // place the button under the banner
            double nbY = levelCompleteView != null
                    ? levelCompleteView.getLayoutY() + levelCompleteView.getFitHeight() + 180
                    : 720 / 2.0 - 15;

            // apply position
            nextLevelButton.setLayoutX(nbX);
            nextLevelButton.setLayoutY(nbY);

            // show + enable it
            nextLevelButton.setVisible(true);
            nextLevelButton.setDisable(false);

            // clicking returns to level map
            nextLevelButton.setOnAction(e -> {
                try {
                    Level_Map map = new Level_Map();
                    Stage mapStage = new Stage();
                    map.start(mapStage);

                    Stage currentStage = (Stage) nextLevelButton.getScene().getWindow();
                    currentStage.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        }
    }


    // ------------------------------------------------------------------------
// loseBanana(): removes 1 life and triggers gameOver() at 0
// ------------------------------------------------------------------------
    private void loseBanana() {

        // do nothing if already dead or bananas UI not created
        if (bananasLeft <= 0 || bananaViews == null) {
            return;
        }

        // decrement life count
        bananasLeft--;

        // swap the rightmost remaining banana to empty
        ImageView toChange = bananaViews[bananasLeft];
        toChange.setImage(bananaEmptyImage);

        // if no lives left, trigger game over
        if (bananasLeft == 0) {
            gameOver();
        }
    }


    // ------------------------------------------------------------------------
// resetGame(): restores bananas, resets monkey, resets questions, restarts timer
// ------------------------------------------------------------------------
    private void resetGame() {

        // reset bananas count
        bananasLeft = 3;

        // set all banana icons back to "full"
        if (bananaViews != null) {
            for (int i = 0; i < bananaViews.length; i++) {
                if (bananaViews[i] != null) {
                    bananaViews[i].setImage(bananaFullImage);
                }
            }
        }

        // reset monkey to start position
        monkeyView.setLayoutX(600);
        monkeyView.setLayoutY(560);

        // clear translation offsets
        monkeyView.setTranslateX(0);
        monkeyView.setTranslateY(0);

        // set default idle sprite + facing direction
        monkeyView.setImage(idleImage1);
        monkeyView.setScaleX(-1);

        // reset to first question
        currentQuestionIndex = 0;

        // show Q1 text again
        if (questions != null && questions.length > 0) {
            questionLabel.setText(questions[0]);
        }

        // refresh progress bar
        updateProgressBar();

        // reset input
        answerField.clear();
        answerField.setDisable(false);

        // hide restart button
        if (restartButton != null) {
            restartButton.setVisible(false);
            restartButton.setDisable(true);
        }

        // hide banners
        if (gameOverView != null) {
            gameOverView.setVisible(false);
        }
        if (levelCompleteView != null) {
            levelCompleteView.setVisible(false);
        }

        // hide next-level/back-to-map button
        if (nextLevelButton != null) {
            nextLevelButton.setVisible(false);
            nextLevelButton.setDisable(true);
        }

        // hide menu buttons
        if (resumeButton != null) {
            resumeButton.setVisible(false);
            resumeButton.setDisable(true);
        }
        if (settingsButton != null) {
            settingsButton.setVisible(false);
            settingsButton.setDisable(true);
        }
        if (quitButton != null) {
            quitButton.setVisible(false);
            quitButton.setDisable(true);
        }

        // menu is no longer pausing timer
        menuTimerPaused = false;

        // reset timer state
        if (timerTimeline != null) {
            timerTimeline.stop();
        }

        // reset elapsed time to zero
        elapsedSeconds = 0;

        // reset timer label text
        if (timerLabel != null) {
            timerLabel.setText("Time 00:00");
        }

        // resume idle animation
        idleAnimation.play();

        // restart the timer
        if (timerTimeline != null) {
            timerTimeline.play();
        }
    }


    // ------------------------------------------------------------------------
// gameOver(): stops animations, shows banner, shows restart button under banner
// ------------------------------------------------------------------------
    private void gameOver() {

        // stop idle animation
        idleAnimation.stop();

        // stop timer
        if (timerTimeline != null) {
            timerTimeline.stop();
        }

        // show text feedback
        questionLabel.setText("Game Over!");

        // disable answer input
        answerField.setDisable(true);

        // show game over banner image
        if (gameOverView != null) {
            gameOverView.setVisible(true);
        }

        // show + position restart button under banner
        if (restartButton != null) {

            // pick a width so centering works even if prefWidth isn't set
            double rbWidth = restartButton.getPrefWidth() > 0 ? restartButton.getPrefWidth() : 120;

            // center it horizontally
            double rbX = (1280 - rbWidth) / 2.0;

            // place it under the banner (or fallback to center if banner missing)
            double rbY = gameOverView != null
                    ? gameOverView.getLayoutY() + gameOverView.getFitHeight() + 140
                    : 720 / 2.0 - 15;

            // apply position
            restartButton.setLayoutX(rbX);
            restartButton.setLayoutY(rbY);

            // show + enable
            restartButton.setVisible(true);
            restartButton.setDisable(false);
        }
    }


    // ------------------------------------------------------------------------
// setFacingForPath(): flips monkey sprite based on which path is taken
// ------------------------------------------------------------------------
    private void setFacingForPath(int pathIndex) {

        // paths 0,2,4 -> face left (scaleX = 1)
        // paths 1,3   -> face right (scaleX = -1)
        switch (pathIndex) {

            case 0:
            case 2:
            case 4:
                monkeyView.setScaleX(1);
                break;

            case 1:
            case 3:
                monkeyView.setScaleX(-1);
                break;

            default:
                break;
        }
    }


    public static void main(String[] args) {
        launch(args);
    }
}