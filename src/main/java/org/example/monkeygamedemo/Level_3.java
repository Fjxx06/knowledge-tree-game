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

public class Level_3 extends Application {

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

    // helper to grab (or create) the stats object for Level 3 for the logged-in user
    private levelStats getLevel3Stats() {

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

        // try to fetch the stats object for Level 3
        // key = 3 corresponds to Level 3
        levelStats stats = u.levelStats.get(3); // Level 3 ID

        // if this is the user's first time playing Level 3,
        // there won't be a stats entry yet, so create one
        if (stats == null) {
            stats = new levelStats();
            u.levelStats.put(3, stats);
        }

        // return the stats object so Level 3 can update best time, completion, etc.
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
        restartButton.setPadding(new Insets(10, 20, 10, 20));


// ========================================================================
// RESTART BUTTON STYLES (NORMAL + HOVER)
// These strings hold CSS so the Restart button looks like your theme.
// ========================================================================

// base style (yellow button with dark border)
        String restartBaseStyle =
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;";

// hover style (darker background + yellow text)
        String restartHoverStyle =
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;";

// apply the default style right away
        restartButton.setStyle(restartBaseStyle);

// when mouse enters: switch to hover style
        restartButton.setOnMouseEntered(e -> restartButton.setStyle(restartHoverStyle));

// when mouse exits: switch back to base style
        restartButton.setOnMouseExited(e -> restartButton.setStyle(restartBaseStyle));

// initially hidden; gameOver() will position it under the game over image
        restartButton.setVisible(false);
        restartButton.setDisable(true);

// clicking restart calls resetGame() which resets bananas/questions/timer/positions
        restartButton.setOnAction(e -> resetGame());


// ========================================================================
// CREATE BUTTONS: MENU, NEXT LEVEL, RESUME, SETTINGS, QUIT
// These are all JavaFX Buttons used for pause menu + level navigation.
// ========================================================================

// Top-right Menu button (same style as main screen buttons)
        menuButton = new Button("Menu");
        menuButton.setFont(Font.font("BoldPixels", 22));          // pixel font to match game style
        menuButton.setTextFill(Color.web("#3A2B12"));             // dark brown text color
        menuButton.setMinWidth(260);                              // consistent width for UI
        menuButton.setPrefWidth(260);
        menuButton.setPadding(new Insets(10, 20, 10, 20));        // internal spacing

// Next Level button (will be shown under level-completed banner)
        nextLevelButton = new Button("Next Level");
        nextLevelButton.setFont(Font.font("BoldPixels", 22));
        nextLevelButton.setTextFill(Color.web("#3A2B12"));
        nextLevelButton.setMinWidth(260);
        nextLevelButton.setPrefWidth(260);
        nextLevelButton.setPadding(new Insets(10, 20, 10, 20));

// In-game menu buttons (centered when menu is opened)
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


// ========================================================================
// MENU BUTTON STYLES (NORMAL + HOVER)
// Reuse the same style for Menu/NextLevel/Resume/Settings/Quit.
// ========================================================================

        String menuBaseStyle =
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;";

        String menuHoverStyle =
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;";


// ========================================================================
// MENU BUTTON (TOP-RIGHT)
// Open menu overlays when clicked.
// ========================================================================

// Menu button (top-right)
        menuButton.setStyle(menuBaseStyle);                                        // default look
        menuButton.setOnMouseEntered(e -> menuButton.setStyle(menuHoverStyle));    // hover look
        menuButton.setOnMouseExited(e -> menuButton.setStyle(menuBaseStyle));      // revert on exit
        menuButton.setOnAction(e -> openMenu());                                   // open pause menu


// ========================================================================
// NEXT LEVEL BUTTON (HIDDEN UNTIL YOU WIN)
// It appears inside levelCompleted() and then launches the next level.
// ========================================================================

// Apply same style/hover to Next Level button
        nextLevelButton.setStyle(menuBaseStyle);
        nextLevelButton.setOnMouseEntered(e -> nextLevelButton.setStyle(menuHoverStyle));
        nextLevelButton.setOnMouseExited(e -> nextLevelButton.setStyle(menuBaseStyle));

// Initially hidden; will be positioned and shown in levelCompleted()
        nextLevelButton.setVisible(false);
        nextLevelButton.setDisable(true);


// ========================================================================
// RESUME / SETTINGS / QUIT (PAUSE MENU BUTTONS)
// These are hidden until openMenu() shows them.
// ========================================================================

// Apply same style/hover to Resume, Settings, and Quit buttons
        resumeButton.setStyle(menuBaseStyle);
        resumeButton.setOnMouseEntered(e -> resumeButton.setStyle(menuHoverStyle));
        resumeButton.setOnMouseExited(e -> resumeButton.setStyle(menuBaseStyle));

        settingsButton.setStyle(menuBaseStyle);
        settingsButton.setOnMouseEntered(e -> settingsButton.setStyle(menuHoverStyle));
        settingsButton.setOnMouseExited(e -> settingsButton.setStyle(menuBaseStyle));

        quitButton.setStyle(menuBaseStyle);
        quitButton.setOnMouseEntered(e -> quitButton.setStyle(menuHoverStyle));
        quitButton.setOnMouseExited(e -> quitButton.setStyle(menuBaseStyle));


// ========================================================================
// RESUME ACTION
// Close the menu and continue the level (timer resumes if it was paused).
// ========================================================================

// Wire resume to close the menu and continue the game
        resumeButton.setOnAction(e -> closeMenu());


// ========================================================================
// SETTINGS ACTION
// Opens SettingsPage in a new Stage (window) and closes menu when done.
// ========================================================================

// Settings and Quit will be hooked later; for now they do nothing functional
        settingsButton.setOnAction(e -> {

            // Create a separate window for settings so the level window stays intact
            Stage settingsStage = new Stage();

            // Build SettingsPage and pass a callback that closes settings + returns to game
            SettingsPage page = new SettingsPage(
                    null,
                    () -> {
                        settingsStage.close();   // close the settings window
                        closeMenu();             // resume the level (unpause timer if needed)
                    }
            );

            // Background image behind the settings UI (same as welcome screen theme)
            Image welcomeImage = new Image(
                    getClass().getResource("WelcomePage.png").toExternalForm()
            );

            ImageView welcomeView = new ImageView(welcomeImage);
            welcomeView.setPreserveRatio(true);  // keep image proportions so it doesn't stretch weird

            // Scale image to cover 1280x720 (cover mode)
            double targetW = 1280;
            double targetH = 720;
            double sx = targetW / welcomeImage.getWidth();
            double sy = targetH / welcomeImage.getHeight();
            double scale = Math.max(sx, sy);

            // Apply scaled size
            welcomeView.setFitWidth(welcomeImage.getWidth() * scale);
            welcomeView.setFitHeight(welcomeImage.getHeight() * scale);

            // Use StackPane so background goes behind and SettingsPage sits on top
            StackPane settingsRoot = new StackPane();
            settingsRoot.getChildren().addAll(welcomeView, page);

            // Center the settings UI over the background
            StackPane.setAlignment(page, Pos.CENTER);

            // Build and show settings scene
            Scene settingsScene = new Scene(settingsRoot, 1280, 720);
            settingsStage.setScene(settingsScene);
            settingsStage.setTitle("Settings");
            settingsStage.setResizable(false);
            settingsStage.show();
        });


// ========================================================================
// QUIT ACTION
// Goes back to Level_Map and closes the current level window.
// ========================================================================

        quitButton.setOnAction(e -> {
            try {
                // Create the map screen again
                Level_Map map = new Level_Map();
                Stage mapStage = new Stage();
                map.start(mapStage);

                // Close this level's stage (so we don't have multiple windows open)
                stage.close();

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });


// ========================================================================
// POSITION MENU BUTTON (TOP RIGHT)
// Manually place it since you're using Group (no layout manager).
// ========================================================================

// Place menu button in top-right corner
        double menuMargin = 15;
        double menuWidth = menuButton.getPrefWidth();
        menuButton.setLayoutX(1280 - menuWidth - menuMargin);
        menuButton.setLayoutY(menuMargin);

// Add Menu + Next Level buttons into the scene graph
        root.getChildren().add(menuButton);
        root.getChildren().add(nextLevelButton);


// ========================================================================
// POSITION PAUSE MENU BUTTONS (CENTER STACK)
// Manually set positions for Resume/Settings/Quit.
// ========================================================================

// Centered vertical stack for in-game menu buttons (hidden until menu is opened)
        double centerX = 1280 / 2.0;
        double centerY = 720 / 2.0;
        double buttonSpacing = 70;

// Determine stack width to center properly
        double stackWidth = resumeButton.getPrefWidth() > 0 ? resumeButton.getPrefWidth() : 200;
        double baseX = centerX - stackWidth / 2.0;

// Place buttons vertically spaced
        resumeButton.setLayoutX(baseX);
        resumeButton.setLayoutY(centerY - buttonSpacing);

        settingsButton.setLayoutX(baseX);
        settingsButton.setLayoutY(centerY);

        quitButton.setLayoutX(baseX);
        quitButton.setLayoutY(centerY + buttonSpacing);

// Hide them until openMenu() is called
        resumeButton.setVisible(false);
        resumeButton.setDisable(true);

        settingsButton.setVisible(false);
        settingsButton.setDisable(true);

        quitButton.setVisible(false);
        quitButton.setDisable(true);

// Add pause menu buttons to the root
        root.getChildren().addAll(resumeButton, settingsButton, quitButton);


// ========================================================================
// SCENE CREATION + ADD RESTART BUTTON
// Restart is hidden until gameOver() sets it visible and positions it.
// ========================================================================

// Create scene for the level
        Scene scene = new Scene(root, 1280, 720);

// Add restart button to root (it’s hidden until game over)
        root.getChildren().add(restartButton);


// ========================================================================
// PROGRESS BAR (BOTTOM RIGHT)
// This ImageView switches between progEmpty/prog1/... based on progress.
// ========================================================================

// Progress bar in the bottom-right corner of the screen
        progView = new ImageView(progEmptyImage);

// Preserve the image's natural aspect ratio
        progView.setPreserveRatio(true);

// Choose a fixed height and compute width from the image's aspect ratio
        double progHeight = 60;
        double aspect = progEmptyImage.getWidth() / progEmptyImage.getHeight();
        double progWidth = progHeight * aspect;

// Apply calculated size
        progView.setFitHeight(progHeight);
        progView.setFitWidth(progWidth);

// Position it bottom-right with margin
        double margin = 10;
        double progX = 1280 - progWidth - margin;
        double progY = 720 - progHeight - margin;

        progView.setLayoutX(progX);
        progView.setLayoutY(progY);

// Add progress bar to scene graph
        root.getChildren().add(progView);


// ========================================================================
// GAME OVER BANNER (HIDDEN)
// Shown when bananas reach 0.
// ========================================================================

// Game over banner, initially hidden
        gameOverView = new ImageView(gameOverImage);
        gameOverView.setPreserveRatio(true);
        gameOverView.setFitWidth(500);

// Center horizontally, fixed Y
        double goX = (1280 - 500) / 2.0;
        double goY = 180;

        gameOverView.setLayoutX(goX);
        gameOverView.setLayoutY(goY);

// Start hidden
        gameOverView.setVisible(false);

// Add to root
        root.getChildren().add(gameOverView);


// ========================================================================
// LEVEL COMPLETE BANNER (HIDDEN)
// Shown when all questions are answered correctly.
// ========================================================================

// Level completed banner, initially hidden
        levelCompleteView = new ImageView(levelCompleteImage);
        levelCompleteView.setPreserveRatio(true);
        levelCompleteView.setFitWidth(500);

// Center horizontally, fixed Y
        double lcX = (1280 - 500) / 2.0;
        double lcY = 180;

        levelCompleteView.setLayoutX(lcX);
        levelCompleteView.setLayoutY(lcY);

// Start hidden
        levelCompleteView.setVisible(false);

// Add to root
        root.getChildren().add(levelCompleteView);


// ========================================================================
// BANANA LIVES UI (TOP LEFT)
// 3 bananas = 3 lives. Wrong answer removes one banana (turns empty).
// ========================================================================

        for (int i = 0; i < 3; i++) {

            ImageView bananaView = new ImageView(bananaFullImage);

            // Use only the central region of the large banana image so the banana is visible
            bananaView.setViewport(new Rectangle2D(bananaCropX, bananaCropY, bananaCropWidth, bananaCropHeight));

            // Set banana display size
            bananaView.setFitWidth(bananaSize);
            bananaView.setFitHeight(bananaSize);
            bananaView.setPreserveRatio(true);

            // Position bananas in a row using spacing
            double x = bananasStartX + i * (bananaSize + bananaSpacing);
            bananaView.setLayoutX(x);
            bananaView.setLayoutY(bananasY);

            // Save it into array so loseBanana() can update images later
            bananaViews[i] = bananaView;

            // Add banana to root
            root.getChildren().add(bananaView);
        }


// ========================================================================
// TIMER LABEL + TIMER TIMELINE
// Timeline increments elapsedSeconds every second and updates mm:ss label.
// ========================================================================

// Timer label under the bananas (mm:ss)
        timerLabel = new Label("Time 00:00");

        double timerX = bananasStartX;
        double timerY = bananasY + bananaSize + 10;

        timerLabel.setLayoutX(timerX);
        timerLabel.setLayoutY(timerY);
        timerLabel.setTextFill(Color.WHITE);

// Use a monospaced font to give a pixelated-style look
        timerLabel.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 18; -fx-font-weight: bold;");

// Add label to UI
        root.getChildren().add(timerLabel);

// Timer that counts from the start of the level until the end
        elapsedSeconds = 0;

        timerTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    elapsedSeconds++;

                    int minutes = elapsedSeconds / 60;
                    int seconds = elapsedSeconds % 60;

                    // Display as mm:ss with leading zeros
                    timerLabel.setText(String.format("Time %02d:%02d", minutes, seconds));
                })
        );

        timerTimeline.setCycleCount(Animation.INDEFINITE);
        timerTimeline.play();


// ========================================================================
// BACKGROUND "COVER MODE" SCALING
// Scale background so it fills 1280x720 without black bars.
// ========================================================================

// ---- COVER MODE: fill 1280x720 with no bars ----
        double targetW = 1280;
        double targetH = 720;

        double sx = targetW / bgImage.getWidth();
        double sy = targetH / bgImage.getHeight();

// scale so we cover both width & height (may crop overflow)
        double scale = Math.max(sx, sy);

        bgView.setFitWidth(bgImage.getWidth() * scale);
        bgView.setFitHeight(bgImage.getHeight() * scale);
// ------------------------------------------------


// ========================================================================
// QUESTION PANEL (LEFT SIDE)
// Rectangle background + Label for question + TextField for answer + Submit.
// ========================================================================

// --- Question panel (semi-transparent box on the left) ---
        double boxX = 60;
        double boxY = 380;
        double boxWidth = 420;
        double boxHeight = 300;

// Rectangle background for question panel
        Rectangle questionBox = new Rectangle(boxX, boxY, boxWidth, boxHeight);

// Dark, semi-transparent jungle panel with golden border
        questionBox.setFill(Color.rgb(20, 15, 5, 0.85));
        questionBox.setStroke(Color.web("#E7B935"));
        questionBox.setStrokeWidth(3);
        questionBox.setArcWidth(20);
        questionBox.setArcHeight(20);

// Array of questions (one per path)
        questions = new String[]{
                "Q1. What does a compiler do?\n" +
                        "\n" +
                        "A. Executes code line by line\n" +
                        "B. Translates source code into object/machine code\n" +
                        "C. Manages project tasks",
                "Q2. Which describes an interpreter?\n" +
                        "\n" +
                        "A. Converts an entire program before execution\n" +
                        "B. Runs and translates code line by line\n" +
                        "C. Only works with binary files",
                "Q3. Which of the following is an algorithm type?\n" +
                        "\n" +
                        "A. Divide and Conquer\n" +
                        "B. Laser Algorithm\n" +
                        "C. Quantum Sorting",
                "Q4. What is version control used for?\n" +
                        "\n" +
                        "A. Managing memory\n" +
                        "B. Scheduling development tasks\n" +
                        "C. Tracking and recording changes over time",
                "Q5. What is parallel implementation?\n" +
                        "\n" +
                        "A. Replacing the old system instantly with the new one\n" +
                        "B. Running old and new systems together temporarily\n" +
                        "C. Running implementation on two computers at once"
        };

// Matching correct answers for each question (same index as questions)
        correctAnswers = new String[]{
                "b",  // correct answer for Question 1
                "b",  // correct answer for Question 2
                "a",  // correct answer for Question 3
                "c",  // correct answer for Question 4
                "b"   // correct answer for Question 5
        };

// Single question label (starts with question 0)
        questionLabel = new Label(questions[0]);
        questionLabel.setLayoutX(boxX + 20);
        questionLabel.setLayoutY(boxY + 20);
        questionLabel.setPrefWidth(boxWidth - 40);
        questionLabel.setWrapText(true);
        questionLabel.setTextFill(Color.web("#F8E6B0"));

// Text style for question label
        questionLabel.setStyle(
                "-fx-font-family: 'BoldPixels';" +
                        "-fx-font-size: 22;" +
                        "-fx-font-weight: bold;"
        );

// Answer input field
        answerField = new TextField();
        answerField.setLayoutX(boxX + 20);
        answerField.setLayoutY(boxY + boxHeight - 65);
        answerField.setPrefWidth(boxWidth - 140);

// Pressing Enter triggers handleAnswer()
        answerField.setOnAction(e -> handleAnswer());

// Styling for input field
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

// Submit button triggers handleAnswer() too
        Button submitButton = new Button("Submit");
        submitButton.setLayoutX(boxX + boxWidth - 100);
        submitButton.setLayoutY(boxY + boxHeight - 65);
        submitButton.setPrefWidth(80);
        submitButton.setOnAction(e -> handleAnswer());
        submitButton.setFont(Font.font("BoldPixels", 18));
        submitButton.setTextFill(Color.web("#3A2B12"));

// Default style for submit button
        submitButton.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        );

// Hover style for submit button
        submitButton.setOnMouseEntered(ev -> submitButton.setStyle(
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;"
        ));

// Revert style when mouse leaves
        submitButton.setOnMouseExited(ev -> submitButton.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        ));

// Add the box and the question UI on top of the scene
        root.getChildren().addAll(questionBox, questionLabel, answerField, submitButton);


// ========================================================================
// PATHS FOR MOVEMENT (1 PATH PER QUESTION)
// These paths are used in handleAnswer() -> PathTransition to move the monkey.
// ========================================================================

// Path 1 + Question 1
        Path path1 = new Path();
        path1.getElements().add(new MoveTo(50, 60));
        path1.getElements().add(new LineTo(170, -55));

// Path 2 + Question 2
        Path path2 = new Path();
        path2.getElements().add(new MoveTo(50, 60));
        path2.getElements().add(new LineTo(-50, 0));

// Path 3 + Question 3
        Path path3 = new Path();
        path3.getElements().add(new MoveTo(50, 60));
        path3.getElements().add(new LineTo(170, -25));

// Path 4 + Question 4
        Path path4 = new Path();
        path4.getElements().add(new MoveTo(50, 60));
        path4.getElements().add(new LineTo(-10, -20));

// Path 5 + Question 5
        Path path5 = new Path();
        path5.getElements().add(new MoveTo(50, 60));
        path5.getElements().add(new LineTo(130, -40));

// Optional debug colors (only visible if you add the paths to root)
        path1.setStroke(Color.RED);
        path2.setStroke(Color.BLUE);
        path3.setStroke(Color.GREEN);
        path4.setStroke(Color.YELLOW);
        path5.setStroke(Color.PURPLE);

// Thicker lines for visibility during debug
        path1.setStrokeWidth(3);
        path2.setStrokeWidth(3);
        path3.setStrokeWidth(3);
        path4.setStrokeWidth(3);
        path5.setStrokeWidth(3);

// Store paths into array so handleAnswer() can pick by question index
        paths = new Path[]{path1, path2, path3, path4, path5};

// If you want to see the paths for debugging, uncomment the next line:
// root.getChildren().addAll(path1, path2, path3, path4, path5);


// ========================================================================
// MONKEY IDLE ANIMATION SETUP
// Swap between idle sprites every 0.5s forever.
// ========================================================================

        root.getChildren().add(monkeyView);

        idleAnimation = new Timeline(
                new KeyFrame(Duration.seconds(0.5), e -> {

                    // Toggle idle sprite frame each tick
                    if (monkeyView.getImage() == idleImage1) {
                        monkeyView.setImage(idleImage2);
                    } else {
                        monkeyView.setImage(idleImage1);
                    }
                })
        );

        idleAnimation.setCycleCount(Animation.INDEFINITE);
        idleAnimation.play();


// ========================================================================
// INIT PROGRESS BAR + SHOW STAGE
// ========================================================================

// Initialize progress bar to empty state
        currentQuestionIndex = 0;
        updateProgressBar();

// Apply scene and show window
        stage.setScene(scene);
        stage.setTitle("Level 3");
        stage.setResizable(false);
        stage.show();
    }
    // ========================================================================
// openMenu()
// Shows the in-game pause menu buttons and pauses the timer (if it was running).
// ========================================================================
    private void openMenu() {

        // Pause timer only if it is currently running
        // (so we don't accidentally "pause" something that is already stopped)
        if (timerTimeline != null && timerTimeline.getStatus() == Animation.Status.RUNNING) {
            menuTimerPaused = true;          // remember we paused it because of the menu
            timerTimeline.stop();            // pause the timer while the menu is open
        } else {
            menuTimerPaused = false;         // timer wasn't running, so we shouldn't resume later
        }

        // Show + enable the Resume button so the player can continue the level
        if (resumeButton != null) {
            resumeButton.setVisible(true);
            resumeButton.setDisable(false);
        }

        // Show + enable the Settings button so the player can open settings
        if (settingsButton != null) {
            settingsButton.setVisible(true);
            settingsButton.setDisable(false);
        }

        // Show + enable the Quit button so the player can return to the level map
        if (quitButton != null) {
            quitButton.setVisible(true);
            quitButton.setDisable(false);
        }
    }


    // ========================================================================
// closeMenu()
// Hides the pause menu buttons and resumes the timer only if we paused it.
// ========================================================================
    private void closeMenu() {

        // Hide + disable the Resume button so it can't be clicked while menu is closed
        if (resumeButton != null) {
            resumeButton.setVisible(false);
            resumeButton.setDisable(true);
        }

        // Hide + disable the Settings button
        if (settingsButton != null) {
            settingsButton.setVisible(false);
            settingsButton.setDisable(true);
        }

        // Hide + disable the Quit button
        if (quitButton != null) {
            quitButton.setVisible(false);
            quitButton.setDisable(true);
        }

        // Resume timer only if we paused it because of the menu
        // (this prevents "starting" the timer if it was already stopped by game over / win)
        if (timerTimeline != null && menuTimerPaused) {
            timerTimeline.play();            // resume counting seconds
            menuTimerPaused = false;         // reset the flag so we don't resume twice
        }
    }


    // ========================================================================
// updateProgressBar()
// Updates the progress bar image based on currentQuestionIndex.
// ========================================================================
    private void updateProgressBar() {

        // If the progress ImageView isn't created yet, we cannot update anything
        if (progView == null) {
            return;
        }

        // Pick the progress sprite based on how many questions were completed
        switch (currentQuestionIndex) {
            case 0:
                progView.setImage(progEmptyImage); // no progress yet
                break;
            case 1:
                progView.setImage(prog1Image);     // 1 question done
                break;
            case 2:
                progView.setImage(prog2Image);     // 2 questions done
                break;
            case 3:
                progView.setImage(prog3Image);     // 3 questions done
                break;
            case 4:
                progView.setImage(prog4Image);     // 4 questions done
                break;
            case 5:
                progView.setImage(prog5Image);     // all 5 questions done
                break;
            default:
                // If index goes out of expected range, do nothing
                break;
        }
    }


    // ========================================================================
// handleAnswer()
// Reads the player's answer, checks correctness, handles banana lives,
// and animates monkey movement using the matching PathTransition.
// ========================================================================
    private void handleAnswer() {

        // If we finished all questions OR paths array is missing, stop here
        if (currentQuestionIndex >= questions.length || paths == null) {
            return;
        }

        // If no bananas left, player is already "dead" so do nothing
        if (bananasLeft <= 0) {
            return;
        }

        // Stop idle animation because we are about to either punish or move the monkey
        idleAnimation.stop();

        // Read and check the user's answer
        String userAnswer = answerField.getText().trim();          // take the typed answer
        answerField.clear();                                       // clear input box after reading
        String correct = correctAnswers[currentQuestionIndex];     // correct answer for the current question

        // If answer is wrong...
        if (!userAnswer.equalsIgnoreCase(correct)) {

            // Lose one banana (if any left) when the player answers incorrectly
            loseBanana();

            // If bananas reached 0, gameOver() was called inside loseBanana(), so stop here
            if (bananasLeft <= 0) {
                return;
            }

            // Show "Try again!" but keep the same question
            questionLabel.setText("Try again!\n" + questions[currentQuestionIndex]);

            // Clear again just to be safe
            answerField.clear();

            // Resume idle since we are not animating a path (player must try again)
            idleAnimation.play();

            return;
        }

        // Determine which path we are using for this question
        int pathIndex = currentQuestionIndex;    // path index matches question index
        Path currentPath = paths[pathIndex];     // the path that matches this question

        // Set facing direction for this path (and for after it finishes)
        setFacingForPath(pathIndex);

        // Prepare the path transition (monkey movement animation)
        PathTransition transition = new PathTransition();
        transition.setDuration(Duration.seconds(0.5));                  // how long the movement takes
        transition.setPath(currentPath);                                // which path to follow
        transition.setNode(monkeyView);                                 // what node moves (the monkey sprite)
        transition.setOrientation(PathTransition.OrientationType.NONE);  // don't rotate with the path

        // After movement finishes, update position, update question/progress, and check for win
        transition.setOnFinished(e -> {

            // lock in final position and clear translate so future paths start from here
            // PathTransition uses translateX/translateY internally, so we convert it into layoutX/layoutY
            double finalX = monkeyView.getLayoutX() + monkeyView.getTranslateX();
            double finalY = monkeyView.getLayoutY() + monkeyView.getTranslateY();
            monkeyView.setLayoutX(finalX);
            monkeyView.setLayoutY(finalY);
            monkeyView.setTranslateX(0);
            monkeyView.setTranslateY(0);

            // After the jump, briefly show the ready pose, then resume idle animation
            monkeyView.setImage(readyImage);
            PauseTransition postPause = new PauseTransition(Duration.millis(150));
            postPause.setOnFinished(ev -> idleAnimation.play());
            postPause.play();

            // Move to next question
            currentQuestionIndex++;
            updateProgressBar();

            // If there are still questions left, show the next one
            if (currentQuestionIndex < questions.length) {
                questionLabel.setText(questions[currentQuestionIndex]);
                answerField.clear();
            } else {

                // All questions finished: disable answering and stop timer
                questionLabel.setText("All questions completed!");
                answerField.setDisable(true);

                // Stop timer so final time stays fixed
                if (timerTimeline != null) {
                    timerTimeline.stop();
                }

                // Trigger level completion UI + unlock next level
                levelCompleted();
            }
        });

        // Show ready pose briefly before the jump, then switch to jump sprite while moving
        monkeyView.setImage(readyImage);
        PauseTransition prePause = new PauseTransition(Duration.millis(150));
        prePause.setOnFinished(ev -> {
            monkeyView.setImage(jumpImage);   // switch sprite to jumping
            transition.play();               // start movement along the path
        });
        prePause.play();
    }


    // ========================================================================
// levelCompleted()
// Marks level as completed, saves best time, shows completion banner,
// and enables Next Level button to launch the next level.
// ========================================================================
    private void levelCompleted() {

        // Mark this level as completed so Level 4 unlocks on the map
        Level_Map.level3Completed = true;

        // Get the stats object for Level 3 (creates it if needed)
        levelStats stats = getLevel3Stats();

        // Save best time (only if logged in, only if elapsedSeconds is valid, only if it's better)
        if (stats != null && elapsedSeconds > 0 &&
                (stats.bestTimeSeconds == Integer.MAX_VALUE || elapsedSeconds < stats.bestTimeSeconds)) {
            stats.bestTimeSeconds = elapsedSeconds;
        }

        // Show the "level completed" banner image
        if (levelCompleteView != null) {
            levelCompleteView.setVisible(true);
        }

        // Show + enable the Next Level button and place it under the banner
        if (nextLevelButton != null) {

            // compute a safe width to center the button
            double nbWidth = nextLevelButton.getPrefWidth() > 0 ? nextLevelButton.getPrefWidth() : 160;
            double nbX = (1280 - nbWidth) / 2.0;

            // Match restart button placement: put it below the banner with extra spacing
            double nbY = levelCompleteView != null
                    ? levelCompleteView.getLayoutY() + levelCompleteView.getFitHeight() + 180
                    : 720 / 2.0 - 15;

            // apply position + make it clickable
            nextLevelButton.setLayoutX(nbX);
            nextLevelButton.setLayoutY(nbY);
            nextLevelButton.setVisible(true);
            nextLevelButton.setDisable(false);

            // Link to Level 4
            nextLevelButton.setOnAction(e -> {
                try {
                    // Create next level and show in a new Stage
                    Level_4 level4 = new Level_4();
                    Stage s = new Stage();
                    level4.start(s);

                    // Close the current level window
                    Stage currentStage = (Stage) nextLevelButton.getScene().getWindow();
                    currentStage.close();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        }
    }


    // ========================================================================
// loseBanana()
// Decreases banana lives by 1 and updates the UI (banana image).
// Triggers gameOver() when bananas reach 0.
// ========================================================================
    private void loseBanana() {

        // If already dead or banana UI not ready, do nothing
        if (bananasLeft <= 0 || bananaViews == null) {
            return;
        }

        // remove one life
        bananasLeft--;

        // Turn the rightmost remaining banana into an empty one
        // (because bananasLeft is now the index of the banana to change)
        ImageView toChange = bananaViews[bananasLeft];
        toChange.setImage(bananaEmptyImage);

        // If no lives left, trigger game over
        if (bananasLeft == 0) {
            gameOver();
        }
    }


    // ========================================================================
// resetGame()
// Resets all gameplay state: bananas, monkey position, questions, progress,
// UI banners/buttons, timer, and resumes animations.
// ========================================================================
    private void resetGame() {

        // reset bananas back to 3 lives
        bananasLeft = 3;

        // set all banana images back to full hearts
        if (bananaViews != null) {
            for (int i = 0; i < bananaViews.length; i++) {
                if (bananaViews[i] != null) {
                    bananaViews[i].setImage(bananaFullImage);
                }
            }
        }

        // reset monkey position and state (start position + idle sprite + default facing)
        monkeyView.setLayoutX(600);
        monkeyView.setLayoutY(560);
        monkeyView.setTranslateX(0);
        monkeyView.setTranslateY(0);
        monkeyView.setImage(idleImage1);
        monkeyView.setScaleX(-1);

        // reset questions back to the first question
        currentQuestionIndex = 0;
        if (questions != null && questions.length > 0) {
            questionLabel.setText(questions[0]);
        }

        // reset progress bar and input state
        updateProgressBar();
        answerField.clear();
        answerField.setDisable(false);

        // hide restart button and banners/buttons that should not show in fresh run
        if (restartButton != null) {
            restartButton.setVisible(false);
            restartButton.setDisable(true);
        }
        if (gameOverView != null) {
            gameOverView.setVisible(false);
        }
        if (levelCompleteView != null) {
            levelCompleteView.setVisible(false);
        }
        if (nextLevelButton != null) {
            nextLevelButton.setVisible(false);
            nextLevelButton.setDisable(true);
        }

        // hide pause menu buttons too (menu should start closed)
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

        // reset pause flag
        menuTimerPaused = false;

        // reset timer
        if (timerTimeline != null) {
            timerTimeline.stop();
        }
        elapsedSeconds = 0;
        if (timerLabel != null) {
            timerLabel.setText("Time 00:00");
        }

        // resume idle animation and restart timer
        idleAnimation.play();
        if (timerTimeline != null) {
            timerTimeline.play();
        }
    }


    // ========================================================================
// gameOver()
// Stops gameplay, shows game over banner, disables answers,
// and shows Restart button.
// ========================================================================
    private void gameOver() {

        // stop animations and timer so the game state is frozen
        idleAnimation.stop();
        if (timerTimeline != null) {
            timerTimeline.stop();
        }

        // update UI text and prevent further answers
        questionLabel.setText("Game Over!");
        answerField.setDisable(true);

        // show the game over banner
        if (gameOverView != null) {
            gameOverView.setVisible(true);
        }

        // show and position the restart button under the game over banner
        if (restartButton != null) {

            // ensure a reasonable width for centering (fallback if pref width is not set)
            double rbWidth = restartButton.getPrefWidth() > 0 ? restartButton.getPrefWidth() : 120;

            // center horizontally
            double rbX = (1280 - rbWidth) / 2.0;

            // place the button just below the banner
            double rbY = gameOverView != null
                    ? gameOverView.getLayoutY() + gameOverView.getFitHeight() + 140  // extra space below banner
                    : 720 / 2.0 - 15;

            // apply placement and enable it
            restartButton.setLayoutX(rbX);
            restartButton.setLayoutY(rbY);
            restartButton.setVisible(true);
            restartButton.setDisable(false);
        }
    }


    // ========================================================================
// setFacingForPath(int pathIndex)
// Flips the monkey horizontally so it faces left/right depending on the path.
// Uses scaleX = 1 for left-facing, scaleX = -1 for right-facing.
// ========================================================================
    private void setFacingForPath(int pathIndex) {

        // Path indices: 0..4 correspond to paths 1..5
        // After path 1 ends: face left
        // After path 2 ends: face right
        // After path 3 ends: face left
        // After path 4 ends: face right
        // After path 5 ends: face left
        switch (pathIndex) {

            case 0:
            case 2:
            case 4:
                // face left
                monkeyView.setScaleX(1);
                break;

            case 1:
            case 3:
                // face right
                monkeyView.setScaleX(-1);
                break;

            default:
                // if something unexpected happens, do nothing
                break;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}