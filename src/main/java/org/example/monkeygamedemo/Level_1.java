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

public class Level_1 extends Application {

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
    private Image readyImage1;

    // helper to grab (or create) the stats object for Level 1 for the logged-in user
    private levelStats getLevel1Stats() {

        // if no one is logged in OR there is no current user loaded,
        // we don't track stats for this session
        if (!HelloApplication.globalLoggedIn || HelloApplication.globalCurrentUser == null) {
            return null;
        }

        // get the currently logged-in user from the global app state
        User u = HelloApplication.globalCurrentUser;

        // make sure the user's levelStats map exists
        // this map stores a stats object for each level the user has played
        if (u.levelStats == null) {
            u.levelStats = new java.util.HashMap<>();
        }

        // try to get the stats object for Level 1
        // key = 1 represents Level 1
        levelStats stats = u.levelStats.get(1); // Level 1 ID

        // if the user has never played Level 1 before,
        // there will be no stats object yet, so create one
        if (stats == null) {
            stats = new levelStats();
            u.levelStats.put(1, stats);
        }

        // return the stats object so Level 1 can update best time, completion, etc.
        return stats;
    }

    @Override
    public void start(Stage stage) {
// -------------------- BACKGROUND SETUP --------------------
// load the jungle background image from resources
        Image bgImage = new Image(
                getClass().getResource("background.jpg").toExternalForm()
        );

// show the background using an ImageView (this is what actually gets added to the scene)
        ImageView bgView = new ImageView(bgImage);

// keep the image proportions so it doesn't stretch weird (we later scale it to cover 1280x720)
        bgView.setPreserveRatio(true);

// turn off smoothing so the pixel art stays crisp instead of blurry
        bgView.setSmooth(false);


// -------------------- SPRITE / UI IMAGE LOADING --------------------
// load monkey sprites (idle 1/2 for breathing effect, ready pose, and jump pose)
        idleImage1 = new Image(getClass().getResource("Monkey_IDLE_1_FINALL.png").toExternalForm());
        idleImage2 = new Image(getClass().getResource("Monkey_IDLE_2_FINALL.png").toExternalForm());
        readyImage = new Image(getClass().getResource("monkey_ready_to.png").toExternalForm());
        jumpImage = new Image(getClass().getResource("monkey_jump.png").toExternalForm());

// load banana sprites (full = life, empty = lost life)
        bananaFullImage = new Image(getClass().getResource("banana_heart_FINAL.png").toExternalForm());
        bananaEmptyImage = new Image(getClass().getResource("banana_unheart_FINAL.png").toExternalForm());

// load progress bar sprites (empty → prog1 → ... → prog5 as player answers correctly)
        progEmptyImage = new Image(getClass().getResource("progempt.png").toExternalForm());
        prog1Image    = new Image(getClass().getResource("prog1.png").toExternalForm());
        prog2Image    = new Image(getClass().getResource("prog2.png").toExternalForm());
        prog3Image    = new Image(getClass().getResource("prog3.png").toExternalForm());
        prog4Image    = new Image(getClass().getResource("prog4.png").toExternalForm());
        prog5Image    = new Image(getClass().getResource("prog5.png").toExternalForm());

// load banner images (game over + level complete)
        gameOverImage = new Image(getClass().getResource("gameover.png").toExternalForm());
        levelCompleteImage = new Image(getClass().getResource("lvlcomplete.png").toExternalForm());


// -------------------- BANANA LIVES (TOP LEFT) --------------------
// store the banana ImageViews in an array so we can flip them from full → empty as lives are lost
        bananaViews = new ImageView[3];

// sizing + spacing for banana lives UI
        double bananaSize = 90;        // how big each banana appears on screen
        double bananaSpacing = 5;      // space between each banana
        double bananaMargin = 10;      // margin from the top-left corner

// top-left placement start point
        double bananasStartX = bananaMargin;
        double bananasY = bananaMargin;


// -------------------- BANANA IMAGE CROPPING --------------------
// the banana PNG has a lot of transparent empty space, so we crop the center region
// then use that cropped region as the displayed sprite so it actually looks like a banana
        double bananaCropWidth = Math.min(140, bananaFullImage.getWidth());
        double bananaCropHeight = Math.min(140, bananaFullImage.getHeight());

// center the crop window inside the original image
        double bananaCropX = (bananaFullImage.getWidth() - bananaCropWidth) / 2.0;
        double bananaCropY = (bananaFullImage.getHeight() - bananaCropHeight) / 2.0;


// -------------------- MONKEY IMAGEVIEW SETUP --------------------
// create the monkey ImageView starting in idle pose
        monkeyView = new ImageView(idleImage1);

// the monkey sprite image is large, so we crop the section where the monkey actually is
// (these numbers are tuned until the monkey fits nicely inside the box)
        monkeyView.setViewport(new Rectangle2D(220, 110, 200, 200));

// scale the cropped monkey region to the size we want on screen
        monkeyView.setFitWidth(150);
        monkeyView.setFitHeight(150);

// preserve ratio so the monkey doesn’t stretch
        monkeyView.setPreserveRatio(true);

// flip horizontally so he starts facing the direction we want (scaleX = -1 mirrors it)
        monkeyView.setScaleX(-1);

// place monkey on the level (this is the starting branch position)
        monkeyView.setLayoutX(600);
        monkeyView.setLayoutY(560);


// -------------------- ROOT + UI BUTTON SETUP --------------------
// root group holds everything in this level (background first, then UI, then monkey, etc.)
        Group root = new Group(bgView);

// restart button only appears when player loses (game over)
        restartButton = new Button("Restart");

// use your pixel font so it matches the game's theme
        restartButton.setFont(Font.font("BoldPixels", 22));

// brown-ish text color to match the jungle theme
        restartButton.setTextFill(Color.web("#3A2B12"));

// keep button width consistent with your main menu styling
        restartButton.setMinWidth(260);
        restartButton.setPrefWidth(260);

// padding makes it look chunky and readable (fits the pixel game UI style)
        restartButton.setPadding(new Insets(10, 20, 10, 20));
// -------------------- RESTART BUTTON STYLING --------------------
// base look for the restart button (banana-yellow background with dark border)
        String restartBaseStyle =
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;";

// hover look for the restart button (darker jungle tone + inverted text color)
        String restartHoverStyle =
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;";

// apply the base style initially
        restartButton.setStyle(restartBaseStyle);

// when mouse enters the button, switch to hover style
        restartButton.setOnMouseEntered(e -> restartButton.setStyle(restartHoverStyle));

// when mouse leaves the button, switch back to base style
        restartButton.setOnMouseExited(e -> restartButton.setStyle(restartBaseStyle));

// hide and disable the restart button at first
// it only becomes visible after gameOver() is triggered
        restartButton.setVisible(false);
        restartButton.setDisable(true);

// clicking restart fully resets the level back to its initial state
        restartButton.setOnAction(e -> resetGame());


// -------------------- TOP-RIGHT MENU BUTTON --------------------
// menu button that opens the in-game pause menu
        menuButton = new Button("Menu");
        menuButton.setFont(Font.font("BoldPixels", 22));
        menuButton.setTextFill(Color.web("#3A2B12"));
        menuButton.setMinWidth(260);
        menuButton.setPrefWidth(260);
        menuButton.setPadding(new Insets(10, 20, 10, 20));


// -------------------- NEXT LEVEL BUTTON --------------------
// shown after the level is completed, under the "Level Complete" banner
        nextLevelButton = new Button("Next Level");
        nextLevelButton.setFont(Font.font("BoldPixels", 22));
        nextLevelButton.setTextFill(Color.web("#3A2B12"));
        nextLevelButton.setMinWidth(260);
        nextLevelButton.setPrefWidth(260);
        nextLevelButton.setPadding(new Insets(10, 20, 10, 20));


// -------------------- IN-GAME MENU BUTTONS --------------------
// buttons that appear in the center of the screen when Menu is opened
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


// -------------------- SHARED MENU BUTTON STYLES --------------------
// base style used by Menu, Next Level, Resume, Settings, and Quit buttons
        String menuBaseStyle =
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;";

// hover style for all menu-related buttons
        String menuHoverStyle =
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;";


// -------------------- MENU BUTTON BEHAVIOR --------------------
// apply styling and hover effects to the top-right Menu button
        menuButton.setStyle(menuBaseStyle);
        menuButton.setOnMouseEntered(e -> menuButton.setStyle(menuHoverStyle));
        menuButton.setOnMouseExited(e -> menuButton.setStyle(menuBaseStyle));

// clicking Menu pauses the game and shows Resume / Settings / Quit
        menuButton.setOnAction(e -> openMenu());


// -------------------- NEXT LEVEL BUTTON BEHAVIOR --------------------
// apply the same style and hover behavior as other menu buttons
        nextLevelButton.setStyle(menuBaseStyle);
        nextLevelButton.setOnMouseEntered(e -> nextLevelButton.setStyle(menuHoverStyle));
        nextLevelButton.setOnMouseExited(e -> nextLevelButton.setStyle(menuBaseStyle));

// hide and disable the Next Level button initially
// it will be positioned and shown inside levelCompleted()
        nextLevelButton.setVisible(false);
        nextLevelButton.setDisable(true);
// -------------------- NEXT LEVEL BUTTON ACTION --------------------
// when the player finishes Level 1 and clicks "Next Level", we launch Level 2 in a new window
        nextLevelButton.setOnAction(e -> {
            try {
                // create a new Level_2 instance (Level 2 is its own Application class)
                Level_2 level2 = new Level_2();

                // open Level 2 in a brand new Stage (new window)
                Stage level2Stage = new Stage();

                // start Level 2 inside that Stage (sets its scene + shows it)
                level2.start(level2Stage);

                // close the current Level 1 window so we don't have two levels open at once
                stage.close();  // close Level 1 window
            } catch (Exception ex) {
                // if anything fails (missing resources, crash in Level_2.start, etc.) show the error
                ex.printStackTrace();
            }
        });


// -------------------- RESUME BUTTON STYLING --------------------
// apply the shared menu base style + hover style to Resume
        resumeButton.setStyle(menuBaseStyle);
        resumeButton.setOnMouseEntered(e -> resumeButton.setStyle(menuHoverStyle));
        resumeButton.setOnMouseExited(e -> resumeButton.setStyle(menuBaseStyle));


// -------------------- SETTINGS BUTTON STYLING --------------------
// apply the same style + hover behavior to Settings
        settingsButton.setStyle(menuBaseStyle);
        settingsButton.setOnMouseEntered(e -> settingsButton.setStyle(menuHoverStyle));
        settingsButton.setOnMouseExited(e -> settingsButton.setStyle(menuBaseStyle));


// -------------------- SETTINGS BUTTON ACTION --------------------
// clicking Settings opens a separate settings window (Stage) on top of the game
        settingsButton.setOnAction(e -> {

            // new Stage = separate window
            Stage settingsStage = new Stage();

            // create the settings UI page
            // I pass a callback (lambda) so that SettingsPage can "return" back to the level
            SettingsPage page = new SettingsPage(
                    null,
                    () -> {
                        // when the user clicks return/back inside Settings:
                        // close the settings window
                        settingsStage.close();

                        // also close the in-game menu overlay + resume the timer
                        closeMenu();
                    }
            );

            // -------------------- SETTINGS BACKGROUND IMAGE --------------------
            // load the same WelcomePage background so Settings matches the theme
            Image welcomeImage = new Image(
                    getClass().getResource("WelcomePage.png").toExternalForm()
            );

            // show the background image behind the settings page
            ImageView welcomeView = new ImageView(welcomeImage);
            welcomeView.setPreserveRatio(true);

            // -------------------- SCALE BACKGROUND TO COVER 1280x720 --------------------
            // cover mode: scale enough to fill the whole screen with no black bars
            double targetW = 1280;
            double targetH = 720;
            double sx = targetW / welcomeImage.getWidth();
            double sy = targetH / welcomeImage.getHeight();
            double scale = Math.max(sx, sy);

            // apply the scaled size to the ImageView
            welcomeView.setFitWidth(welcomeImage.getWidth() * scale);
            welcomeView.setFitHeight(welcomeImage.getHeight() * scale);

            // -------------------- STACKPANE LAYOUT --------------------
            // StackPane lets me stack nodes on top of each other:
            // background image first, then the settings UI on top
            StackPane settingsRoot = new StackPane();
            settingsRoot.getChildren().addAll(welcomeView, page);

            // make sure the settings UI is centered on top of the background
            StackPane.setAlignment(page, Pos.CENTER);

            // -------------------- SETTINGS WINDOW SCENE + STAGE --------------------
            // create a Scene for the settings window with the same size as the game
            Scene settingsScene = new Scene(settingsRoot, 1280, 720);

            // attach scene to the settings stage
            settingsStage.setScene(settingsScene);

            // window title (not super important, but good for debugging)
            settingsStage.setTitle("Settings");

            // lock window size to keep layouts consistent
            settingsStage.setResizable(false);

            // finally show the settings window
            settingsStage.show();
        });


// -------------------- QUIT BUTTON STYLING --------------------
// apply shared menu style + hover behavior to Quit
        quitButton.setStyle(menuBaseStyle);
        quitButton.setOnMouseEntered(e -> quitButton.setStyle(menuHoverStyle));
        quitButton.setOnMouseExited(e -> quitButton.setStyle(menuBaseStyle));


// -------------------- RESUME + QUIT BUTTON ACTIONS --------------------
// resume just hides the menu buttons and continues the game (timer resumes inside closeMenu)
        resumeButton.setOnAction(e -> closeMenu());

// quit sends the player back to the Level Map screen
        quitButton.setOnAction(e -> {
            try {
                // create level map and open it in a new Stage
                Level_Map map = new Level_Map();
                Stage mapStage = new Stage();
                map.start(mapStage);

                // close the current level window so we don't have level + map both open
                stage.close();
            } catch (Exception ex) {
                // print errors so we can see what broke
                ex.printStackTrace();
            }
        });


// -------------------- MENU BUTTON POSITIONING (TOP RIGHT) --------------------
// manual layout: place the Menu button in the top-right corner
        double menuMargin = 15;
        double menuWidth = menuButton.getPrefWidth();
        menuButton.setLayoutX(1280 - menuWidth - menuMargin);
        menuButton.setLayoutY(menuMargin);

// add Menu and Next Level buttons to the root
        root.getChildren().add(menuButton);
        root.getChildren().add(nextLevelButton);


// -------------------- IN-GAME MENU BUTTON POSITIONING (CENTERED STACK) --------------------
// center point of the screen
        double centerX = 1280 / 2.0;
        double centerY = 720 / 2.0;

// vertical spacing between resume/settings/quit buttons
        double buttonSpacing = 70;

// figure out button width so we can center them properly
        double stackWidth = resumeButton.getPrefWidth() > 0 ? resumeButton.getPrefWidth() : 200;

// x position so the stack is horizontally centered
        double baseX = centerX - stackWidth / 2.0;

// place each button in a vertical column
        resumeButton.setLayoutX(baseX);
        resumeButton.setLayoutY(centerY - buttonSpacing);

        settingsButton.setLayoutX(baseX);
        settingsButton.setLayoutY(centerY);

        quitButton.setLayoutX(baseX);
        quitButton.setLayoutY(centerY + buttonSpacing);


// -------------------- HIDE MENU BUTTONS INITIALLY --------------------
// these buttons only show when the user clicks the top-right "Menu" button
        resumeButton.setVisible(false);
        resumeButton.setDisable(true);

        settingsButton.setVisible(false);
        settingsButton.setDisable(true);

        quitButton.setVisible(false);
        quitButton.setDisable(true);
// -------------------- ADD IN-GAME MENU BUTTONS TO THE SCENE --------------------
// these are the Resume / Settings / Quit buttons that appear only when "Menu" is clicked
        root.getChildren().addAll(resumeButton, settingsButton, quitButton);


// -------------------- CREATE THE MAIN SCENE --------------------
// this is the main scene for the whole level (everything is inside "root")
        Scene scene = new Scene(root, 1280, 720);


// -------------------- ADD RESTART BUTTON TO ROOT --------------------
// restartButton is already configured earlier (hidden by default)
// we still add it now so it can be shown later during gameOver()
        root.getChildren().add(restartButton);


// -------------------- PROGRESS BAR SETUP (BOTTOM RIGHT) --------------------
// progress bar starts empty and updates as the player answers questions correctly
        progView = new ImageView(progEmptyImage);

// keep the progress bar image from getting stretched weird
        progView.setPreserveRatio(true);

// choose a fixed height for the bar, then calculate width based on image aspect ratio
        double progHeight = 60;
        double aspect = progEmptyImage.getWidth() / progEmptyImage.getHeight();
        double progWidth = progHeight * aspect;

// apply the size to the ImageView
        progView.setFitHeight(progHeight);
        progView.setFitWidth(progWidth);

// margin away from screen edges
        double margin = 10;

// place bottom-right: (windowWidth - barWidth - margin, windowHeight - barHeight - margin)
        double progX = 1280 - progWidth - margin;
        double progY = 720 - progHeight - margin;

        progView.setLayoutX(progX);
        progView.setLayoutY(progY);

// add progress bar to the game
        root.getChildren().add(progView);


// -------------------- GAME OVER BANNER SETUP --------------------
// create the game over ImageView (hidden until the player loses all bananas)
        gameOverView = new ImageView(gameOverImage);
        gameOverView.setPreserveRatio(true);

// set banner width (height auto adjusts because preserveRatio is true)
        gameOverView.setFitWidth(500);

// center it horizontally near the top
        double goX = (1280 - 500) / 2.0;
        double goY = 180;

        gameOverView.setLayoutX(goX);
        gameOverView.setLayoutY(goY);

// start hidden, only becomes visible in gameOver()
        gameOverView.setVisible(false);

// add it to root so it can be shown later
        root.getChildren().add(gameOverView);


// -------------------- LEVEL COMPLETE BANNER SETUP --------------------
// create the level complete ImageView (hidden until all questions are finished)
        levelCompleteView = new ImageView(levelCompleteImage);
        levelCompleteView.setPreserveRatio(true);

// same sizing/placement style as game over banner
        levelCompleteView.setFitWidth(500);

// center it horizontally near the top
        double lcX = (1280 - 500) / 2.0;
        double lcY = 180;

        levelCompleteView.setLayoutX(lcX);
        levelCompleteView.setLayoutY(lcY);

// start hidden, only becomes visible in levelCompleted()
        levelCompleteView.setVisible(false);

// add it to root so it can be shown later
        root.getChildren().add(levelCompleteView);


// -------------------- BANANA LIVES CREATION (3 HEARTS) --------------------
// create 3 banana ImageViews and place them in the top-left
        for (int i = 0; i < 3; i++) {

            // start each banana as a "full" banana (life available)
            ImageView bananaView = new ImageView(bananaFullImage);

            // crop the huge image so we only display the banana sprite in the center
            bananaView.setViewport(new Rectangle2D(bananaCropX, bananaCropY, bananaCropWidth, bananaCropHeight));

            // scale the banana sprite to the on-screen size
            bananaView.setFitWidth(bananaSize);
            bananaView.setFitHeight(bananaSize);
            bananaView.setPreserveRatio(true);

            // calculate each banana X position based on its index
            double x = bananasStartX + i * (bananaSize + bananaSpacing);

            // set banana position
            bananaView.setLayoutX(x);
            bananaView.setLayoutY(bananasY);

            // store this banana in the array so we can flip it full → empty later
            bananaViews[i] = bananaView;

            // add banana to the scene graph
            root.getChildren().add(bananaView);
        }


// -------------------- TIMER LABEL (UNDER BANANAS) --------------------
// create a label that displays the elapsed time in mm:ss
        timerLabel = new Label("Time 00:00");

// position timer under the banana row
        double timerX = bananasStartX;
        double timerY = bananasY + bananaSize + 10;

        timerLabel.setLayoutX(timerX);
        timerLabel.setLayoutY(timerY);

// white text to stand out on jungle background
        timerLabel.setTextFill(Color.WHITE);

// pixel-ish style font (monospaced looks more retro/pixel)
        timerLabel.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 18; -fx-font-weight: bold;");

// add timer label to the scene
        root.getChildren().add(timerLabel);


// -------------------- TIMER LOGIC (COUNTS UP EVERY SECOND) --------------------
// reset elapsed time at the start of the level
        elapsedSeconds = 0;

// Timeline runs a KeyFrame every 1 second and updates the label text
        timerTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {

                    // increment the raw seconds counter
                    elapsedSeconds++;

                    // convert total seconds into minutes and seconds
                    int minutes = elapsedSeconds / 60;
                    int seconds = elapsedSeconds % 60;

                    // format the timer as "Time mm:ss"
                    timerLabel.setText(String.format("Time %02d:%02d", minutes, seconds));
                })
        );

// make it run forever until we stop it (game over or level complete)
        timerTimeline.setCycleCount(Animation.INDEFINITE);

// start the timer immediately when the level starts
        timerTimeline.play();


// -------------------- BACKGROUND "COVER MODE" SCALING --------------------
// goal: fill the full 1280x720 window with the background with NO black bars
        double targetW = 1280;
        double targetH = 720;

// compute how much we need to scale to reach target width and target height
        double sx = targetW / bgImage.getWidth();
        double sy = targetH / bgImage.getHeight();

// use the larger scale so both dimensions are covered (cover mode)
        double scale = Math.max(sx, sy);      // scale so we cover both width & height

// apply the scaled size to the background ImageView
        bgView.setFitWidth(bgImage.getWidth() * scale);
        bgView.setFitHeight(bgImage.getHeight() * scale);
// ------------------------------------------------


        // -------------------- QUESTION PANEL (LEFT SIDE UI) --------------------
// this panel is the "quiz box" where the current question + answer input appears

// x position of the panel (distance from left edge)
        double boxX = 60;

// y position of the panel (distance from top edge)
        double boxY = 380;

// width of the panel (how wide the quiz box is)
        double boxWidth = 420;

// height of the panel (how tall the quiz box is)
        double boxHeight = 300;


// -------------------- PANEL BACKGROUND SHAPE --------------------
// Rectangle is used as the background "card" behind the text + textfield + submit button
        Rectangle questionBox = new Rectangle(boxX, boxY, boxWidth, boxHeight);

// dark semi-transparent fill so it matches the jungle theme and still lets background show a bit
        questionBox.setFill(Color.rgb(20, 15, 5, 0.85));

// golden border to match the game's yellow button theme
        questionBox.setStroke(Color.web("#E7B935"));

// border thickness
        questionBox.setStrokeWidth(3);

// rounded corners (so it looks like a UI card, not a sharp rectangle)
        questionBox.setArcWidth(20);
        questionBox.setArcHeight(20);


// -------------------- QUESTIONS ARRAY --------------------
// these are the questions shown one-by-one (index = 0..4)
// IMPORTANT: each question is tied to a path with the same index
// (Q1 uses path[0], Q2 uses path[1], etc.)
        questions = new String[]{
                "Q1. What is the main purpose of requirements engineering?\n" +
                        "\n" +
                        "A. To write the final program code\n" +
                        "B. To define system needs and constraints\n" +
                        "C. To test the implemented system",

                "2. Which statement best describes user requirements?\n" +
                        "\n" +
                        "A. Detailed technical specifications\n" +
                        "B. High-level descriptions understandable by customers\n" +
                        "C. Database design and schemas\n",

                "3. Which of the following is a non-functional requirement?\n" +
                        "\n" +
                        "A. The system must allow password reset\n" +
                        "B. The system must generate invoices\n" +
                        "C. The system must respond within 2 seconds",

                "4. What are emergent requirements?\n" +
                        "\n" +
                        "A. Requirements that are discovered only after users begin interacting with the system\n" +
                        "B. Requirements that developers decide on without user input\n" +
                        "C. Requirements that are always included in the first document",

                "5. Which of the following is a valid requirements elicitation technique?\n" +
                        "\n" +
                        "A. Encryption\n" +
                        "B. Brainstorming\n" +
                        "C. Memory profiling"
        };


// -------------------- CORRECT ANSWERS ARRAY --------------------
// correctAnswers[i] matches questions[i]
// since the player types a letter, answers are stored as "a", "b", "c"
        correctAnswers = new String[]{
                "b",  // correct answer for Question 1 (matches Q1)
                "b",  // correct answer for Question 2 (matches Q2)
                "c",  // correct answer for Question 3 (matches Q3)
                "a",  // correct answer for Question 4 (matches Q4)
                "b"   // correct answer for Question 5 (matches Q5)
        };


// -------------------- QUESTION LABEL --------------------
// this Label displays the current question text inside the question panel
        questionLabel = new Label(questions[0]); // start by showing the first question

// position the label inside the panel with padding (20px from left edge of the box)
        questionLabel.setLayoutX(boxX + 20);

// position the label inside the panel with padding (20px from top edge of the box)
        questionLabel.setLayoutY(boxY + 20);

// make the label width slightly smaller than the box so it wraps cleanly
        questionLabel.setPrefWidth(boxWidth - 40);

// enable wrapping so long questions go to multiple lines instead of going off-screen
        questionLabel.setWrapText(true);

// light text color to stand out on the dark panel
        questionLabel.setTextFill(Color.web("#F8E6B0"));

// use the pixel font + make it bigger/bold so it looks like game UI text
        questionLabel.setStyle(
                "-fx-font-family: 'BoldPixels';" +
                        "-fx-font-size: 22;" +
                        "-fx-font-weight: bold;"
        );


// -------------------- ANSWER TEXT FIELD --------------------
// this is where the player types the letter (a/b/c)
        answerField = new TextField();

// position textfield inside the panel with padding
        answerField.setLayoutX(boxX + 20);

// place it near the bottom of the panel
// (boxY + boxHeight - 65) means "65px up from the bottom edge of the panel"
        answerField.setLayoutY(boxY + boxHeight - 65);

// make it wide enough to fit, leaving space for the Submit button on the right
        answerField.setPrefWidth(boxWidth - 140);

// pressing Enter in the textfield triggers the same logic as clicking Submit
// this makes the UI smoother because player doesn’t need to use the mouse
        answerField.setOnAction(e -> handleAnswer());

// style the textfield to match the game theme (pixel font + dark input box + yellow border)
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


// -------------------- SUBMIT BUTTON --------------------
// Submit button is optional since Enter works, but it’s good UI for clarity
        Button submitButton = new Button("Submit");

// place submit button on the bottom-right inside the panel
        submitButton.setLayoutX(boxX + boxWidth - 100);
        submitButton.setLayoutY(boxY + boxHeight - 65);

// size the button so it aligns nicely next to the textfield
        submitButton.setPrefWidth(80);

// clicking Submit triggers answer checking + animations
        submitButton.setOnAction(e -> handleAnswer());

// apply pixel font to match the theme
        submitButton.setFont(Font.font("BoldPixels", 18));

// text color matches other UI buttons
        submitButton.setTextFill(Color.web("#3A2B12"));

// base style (yellow background + dark border)
        submitButton.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        );

// hover style makes the button darker when mouse is over it (visual feedback)
        submitButton.setOnMouseEntered(ev -> submitButton.setStyle(
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;"
        ));

// restore normal look when the mouse leaves the button
        submitButton.setOnMouseExited(ev -> submitButton.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        ));


// -------------------- ADD QUESTION UI TO THE GAME --------------------
// order matters: questionBox first (background), then label/textfield/button on top
        root.getChildren().addAll(questionBox, questionLabel, answerField, submitButton);

        // -------------------- PATHS (ONE PATH PER QUESTION) --------------------
// each Path represents a movement route the monkey will take after answering a question correctly
// IMPORTANT: these coordinates are RELATIVE because PathTransition moves using translateX/translateY
// - MoveTo(50, 60) is the "start point" of the path
// - LineTo(...) is the "end point" relative to that path space

// Path 1 matches Question 1 (index 0)
        Path path1 = new Path();
        path1.getElements().add(new MoveTo(50, 60));      // start of the path
        path1.getElements().add(new LineTo(170, -55));    // end of the path (monkey moves right + up)

// Path 2 matches Question 2 (index 1)
        Path path2 = new Path();
        path2.getElements().add(new MoveTo(50, 60));      // start of the path
        path2.getElements().add(new LineTo(-50, 0));      // end of the path (monkey moves left)

// Path 3 matches Question 3 (index 2)
        Path path3 = new Path();
        path3.getElements().add(new MoveTo(50, 60));      // start of the path
        path3.getElements().add(new LineTo(170, -25));    // end of the path (mostly right, slightly up)

// Path 4 matches Question 4 (index 3)
        Path path4 = new Path();
        path4.getElements().add(new MoveTo(50, 60));      // start of the path
        path4.getElements().add(new LineTo(-10, -20));    // end of the path (slightly left + up)

// Path 5 matches Question 5 (index 4)
        Path path5 = new Path();
        path5.getElements().add(new MoveTo(50, 60));      // start of the path
        path5.getElements().add(new LineTo(130, -40));    // end of the path (right + up)


// -------------------- STORE PATHS IN AN ARRAY --------------------
// paths[] index matches questions[] index and correctAnswers[] index
// example: question 0 -> paths[0] -> correctAnswers[0]
        paths = new Path[]{path1, path2, path3, path4, path5};

// -------------------- ADD MONKEY TO THE SCENE --------------------
// monkeyView gets added on top of the background and UI so it's visible
        root.getChildren().add(monkeyView);


// -------------------- IDLE ANIMATION (BREATHING EFFECT) --------------------
// Timeline swaps monkey sprite between idleImage1 and idleImage2 every 0.5 seconds
// this makes it look like the monkey is moving slightly while standing still
        idleAnimation = new Timeline(
                new KeyFrame(Duration.seconds(0.5), e -> {

                    // if currently on idle frame 1 -> switch to idle frame 2
                    if (monkeyView.getImage() == idleImage1) {
                        monkeyView.setImage(idleImage2);
                    } else {
                        // otherwise switch back to idle frame 1
                        monkeyView.setImage(idleImage1);
                    }
                })
        );

// make the idle animation run forever until we stop it manually
        idleAnimation.setCycleCount(Animation.INDEFINITE);

// start the idle animation immediately
        idleAnimation.play();


// -------------------- PROGRESS BAR INIT --------------------
// start at question index 0 (no progress yet)
        currentQuestionIndex = 0;

// set the progress bar image to the correct starting sprite (empty bar)
        updateProgressBar();


// -------------------- SHOW THE LEVEL WINDOW --------------------
// attach the scene to the stage (window)
        stage.setScene(scene);

// window title shown in the top bar
        stage.setTitle("Level 1");

// lock the size so UI doesn't break due to resizing
        stage.setResizable(false);

// show the window
        stage.show();
    }


// ========================================================================
// IN-GAME MENU LOGIC (PAUSE MENU)
// ========================================================================

    private void openMenu() {

        // -------------------- TIMER PAUSE LOGIC --------------------
        // only pause the timer if it was actively running
        // menuTimerPaused is a flag so we only resume if WE paused it
        if (timerTimeline != null && timerTimeline.getStatus() == Animation.Status.RUNNING) {
            menuTimerPaused = true;   // remember we paused it intentionally
            timerTimeline.stop();     // pause timer
        } else {
            menuTimerPaused = false;  // timer wasn't running, so don't auto-resume later
        }

        // -------------------- SHOW MENU BUTTONS --------------------
        // make Resume/Settings/Quit visible and clickable
        if (resumeButton != null) {
            resumeButton.setVisible(true);
            resumeButton.setDisable(false);
        }
        if (settingsButton != null) {
            settingsButton.setVisible(true);
            settingsButton.setDisable(false);
        }
        if (quitButton != null) {
            quitButton.setVisible(true);
            quitButton.setDisable(false);
        }
    }

    private void closeMenu() {

        // -------------------- HIDE MENU BUTTONS --------------------
        // hide and disable buttons so the user can't click them during gameplay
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

        // -------------------- TIMER RESUME LOGIC --------------------
        // resume ONLY if we paused it via openMenu()
        // this prevents bugs like restarting a timer that was stopped for game over or win
        if (timerTimeline != null && menuTimerPaused) {
            timerTimeline.play();
            menuTimerPaused = false;  // clear flag after resuming
        }
    }


// ========================================================================
// PROGRESS BAR UPDATE
// ========================================================================

    private void updateProgressBar() {

        // if progView hasn't been created yet, nothing to update
        if (progView == null) {
            return;
        }

        // change the progress bar sprite based on currentQuestionIndex
        // currentQuestionIndex = how many questions have been completed so far
        switch (currentQuestionIndex) {

            case 0:
                // no questions done yet -> empty bar
                progView.setImage(progEmptyImage);
                break;

            case 1:
                // 1 question done
                progView.setImage(prog1Image);
                break;

            case 2:
                // 2 questions done
                progView.setImage(prog2Image);
                break;

            case 3:
                // 3 questions done
                progView.setImage(prog3Image);
                break;

            case 4:
                // 4 questions done
                progView.setImage(prog4Image);
                break;

            case 5:
                // all 5 questions done
                progView.setImage(prog5Image);
                break;

            default:
                // default case is just safety (shouldn't happen normally)
                break;
        }
    }


// ========================================================================
// HANDLE ANSWER (CORE GAME LOOP)
// ========================================================================

    private void handleAnswer() {

        // -------------------- SAFETY CHECKS --------------------
        // if we've already finished all questions, or paths were never created, stop
        if (currentQuestionIndex >= questions.length || paths == null) {
            return;
        }

        // if no bananas left, the level is already over, so don't accept answers
        if (bananasLeft <= 0) {
            return;
        }

        // stop idle animation so the monkey doesn't keep "breathing" during movement
        idleAnimation.stop();


        // -------------------- READ USER INPUT --------------------
        // get the player's input letter from the textfield (example: "a", "b", "c")
        String userAnswer = answerField.getText().trim();

        // clear input immediately so the player can't spam enter / keep old answers visible
        answerField.clear();

        // get the correct answer letter for the current question
        String correct = correctAnswers[currentQuestionIndex];


        // -------------------- WRONG ANSWER LOGIC --------------------
        if (!userAnswer.equalsIgnoreCase(correct)) {

            // remove a banana (life) if the answer is wrong
            loseBanana();

            // if that was the last banana, loseBanana() already triggered gameOver()
            if (bananasLeft <= 0) {
                return;
            }

            // show "Try again" but keep the same question (they must retry the same one)
            questionLabel.setText("Try again!\n" + questions[currentQuestionIndex]);

            // make sure input is empty again and restart idle animation since no movement happens
            answerField.clear();
            idleAnimation.play(); // resume idle because we aren't playing a path transition
            return;
        }


        // -------------------- CORRECT ANSWER LOGIC --------------------
        // the path index is tied directly to the question index
        int pathIndex = currentQuestionIndex;

        // grab the correct movement path for this question
        Path currentPath = paths[pathIndex];

        // decide which direction the monkey should face for this movement
        // (this sets scaleX to flip the sprite left/right)
        setFacingForPath(pathIndex);


        // -------------------- CREATE THE MOVEMENT ANIMATION --------------------
        // PathTransition moves the monkey along the Path over time using translateX/translateY
        PathTransition transition = new PathTransition();

        // how long the movement takes
        transition.setDuration(Duration.seconds(0.5));

        // which path to follow
        transition.setPath(currentPath);

        // which node is moving (the monkey ImageView)
        transition.setNode(monkeyView);

        // don't rotate monkey along the path (keeps sprite upright)
        transition.setOrientation(PathTransition.OrientationType.NONE);


        // -------------------- WHAT HAPPENS WHEN THE MOVE ENDS --------------------
        transition.setOnFinished(e -> {

            // PathTransition uses translateX/translateY internally,
            // so after it finishes we "bake" the translate into layoutX/layoutY
            // this prevents the monkey from drifting / disappearing on future paths
            double finalX = monkeyView.getLayoutX() + monkeyView.getTranslateX();
            double finalY = monkeyView.getLayoutY() + monkeyView.getTranslateY();

            // lock the monkey's new position as its real layout position
            monkeyView.setLayoutX(finalX);
            monkeyView.setLayoutY(finalY);

            // reset translation so the next movement starts clean from (0,0) translate
            monkeyView.setTranslateX(0);
            monkeyView.setTranslateY(0);

            // after landing, briefly show the "ready" pose before returning to idle loop
            monkeyView.setImage(readyImage);

            // pause a tiny bit to make the animation feel more natural
            PauseTransition postPause = new PauseTransition(Duration.millis(150));

            // after that pause, restart idle animation (breathing effect)
            postPause.setOnFinished(ev -> idleAnimation.play());
            postPause.play();

            // mark this question as completed and move to the next one
            currentQuestionIndex++;

            // update progress bar sprite now that the player advanced
            updateProgressBar();

            // if there are still questions left, show the next question in the label
            if (currentQuestionIndex < questions.length) {
                questionLabel.setText(questions[currentQuestionIndex]);
                answerField.clear();
            } else {
                // otherwise, player finished everything -> win the level
                questionLabel.setText("All questions completed!");
                answerField.setDisable(true);

                // stop the timer because level is finished
                if (timerTimeline != null) {
                    timerTimeline.stop();
                }

                // trigger the level completion UI (banner + next level button + stats saving)
                levelCompleted();
            }
        });
// -------------------- PRE-JUMP SPRITE SWAP (READY -> JUMP) --------------------
// this is the small "wind-up" effect before the monkey actually moves

// show the "ready" pose first (so it looks like he prepares to jump)
        monkeyView.setImage(readyImage);

// short pause before jumping so the animation feels like: ready -> jump -> land
        PauseTransition prePause = new PauseTransition(Duration.millis(150));

// when the pause ends:
// 1) switch sprite to jump
// 2) start the actual movement along the path (PathTransition)
        prePause.setOnFinished(ev -> {
            monkeyView.setImage(jumpImage);
            transition.play();
        });

// start the pause timer
        prePause.play();
    }


    // ========================================================================
// LEVEL COMPLETED (WIN STATE)
// ========================================================================
    private void levelCompleted() {

        // -------------------- UNLOCK NEXT LEVEL --------------------
        // this boolean is used by Level_Map so Level 2 becomes clickable/unlocked
        Level_Map.level1Completed = true;

        // -------------------- SAVE BEST TIME (STATS) --------------------
        // only save stats if the player is logged in and we have a stats object
        levelStats stats = getLevel1Stats();

        // we only update bestTimeSeconds if:
        // - stats exists
        // - elapsedSeconds is a valid run (> 0)
        // - and either this is the first time (bestTimeSeconds == MAX_VALUE)
        //   OR we beat the previous best time (elapsedSeconds < bestTimeSeconds)
        if (stats != null && elapsedSeconds > 0 &&
                (stats.bestTimeSeconds == Integer.MAX_VALUE || elapsedSeconds < stats.bestTimeSeconds)) {
            stats.bestTimeSeconds = elapsedSeconds;
        }

        // -------------------- SHOW "LEVEL COMPLETE" UI --------------------
        // show the banner image
        if (levelCompleteView != null) {
            levelCompleteView.setVisible(true);
        }

        // show + position the Next Level button under the banner
        if (nextLevelButton != null) {

            // get the button width so we can center it properly
            double nbWidth = nextLevelButton.getPrefWidth() > 0 ? nextLevelButton.getPrefWidth() : 160;

            // center the button horizontally
            double nbX = (1280 - nbWidth) / 2.0;

            // put it below the banner
            // if banner exists, base it on banner position + banner height
            // otherwise fallback to center-ish
            double nbY = levelCompleteView != null
                    ? levelCompleteView.getLayoutY() + levelCompleteView.getFitHeight() + 180
                    : 720 / 2.0 - 15;

            // apply placement and make it clickable
            nextLevelButton.setLayoutX(nbX);
            nextLevelButton.setLayoutY(nbY);
            nextLevelButton.setVisible(true);
            nextLevelButton.setDisable(false);
        }
    }


    // ========================================================================
// LOSE BANANA (LOSE LIFE) LOGIC
// ========================================================================
    private void loseBanana() {

        // -------------------- SAFETY CHECKS --------------------
        // if already dead OR bananaViews array isn't ready, don't do anything
        if (bananasLeft <= 0 || bananaViews == null) {
            return;
        }

        // -------------------- DECREMENT LIVES --------------------
        // reduce remaining lives by 1
        bananasLeft--;

        // -------------------- UPDATE UI (TURN ONE BANANA EMPTY) --------------------
        // "bananasLeft" is now the index of the banana we should flip
        // example: if bananasLeft became 2, we flip bananaViews[2] (the last one)
        ImageView toChange = bananaViews[bananasLeft];
        toChange.setImage(bananaEmptyImage);

        // -------------------- TRIGGER GAME OVER IF NO LIVES LEFT --------------------
        if (bananasLeft == 0) {
            gameOver();
        }
    }


    // ========================================================================
// RESET GAME (RESTART LEVEL AFTER GAME OVER)
// ========================================================================
    private void resetGame() {

        // -------------------- RESET BANANAS UI --------------------
        // put lives back to 3
        bananasLeft = 3;

        // flip every banana back to full (life restored)
        if (bananaViews != null) {
            for (int i = 0; i < bananaViews.length; i++) {
                if (bananaViews[i] != null) {
                    bananaViews[i].setImage(bananaFullImage);
                }
            }
        }

        // -------------------- RESET MONKEY POSITION + SPRITES --------------------
        // put monkey back at the original start position (same as in start())
        monkeyView.setLayoutX(600);
        monkeyView.setLayoutY(560);

        // clear any leftover translation (PathTransition uses translateX/Y)
        monkeyView.setTranslateX(0);
        monkeyView.setTranslateY(0);

        // reset sprite back to idle frame 1
        monkeyView.setImage(idleImage1);

        // reset facing direction to default for the start
        monkeyView.setScaleX(-1);

        // -------------------- RESET QUESTIONS --------------------
        // go back to the first question
        currentQuestionIndex = 0;

        // reset the visible question text
        if (questions != null && questions.length > 0) {
            questionLabel.setText(questions[0]);
        }

        // reset progress bar back to empty
        updateProgressBar();

        // clear answer input and re-enable typing
        answerField.clear();
        answerField.setDisable(false);

        // -------------------- HIDE END-SCREEN UI --------------------
        // hide restart button (only used during game over)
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

        // hide next level button
        if (nextLevelButton != null) {
            nextLevelButton.setVisible(false);
            nextLevelButton.setDisable(true);
        }

        // hide pause menu buttons (so we don’t restart into a paused state)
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

        // reset menu paused flag so timer logic doesn't get confused
        menuTimerPaused = false;

        // -------------------- RESET TIMER --------------------
        // stop timeline if it exists (clean reset)
        if (timerTimeline != null) {
            timerTimeline.stop();
        }

        // reset raw seconds counter
        elapsedSeconds = 0;

        // reset displayed label
        if (timerLabel != null) {
            timerLabel.setText("Time 00:00");
        }

        // -------------------- RESTART IDLE + TIMER --------------------
        // resume idle animation
        idleAnimation.play();

        // restart the timer counting up again
        if (timerTimeline != null) {
            timerTimeline.play();
        }
    }


    // ========================================================================
// GAME OVER (LOSE STATE)
// ========================================================================
    private void gameOver() {

        // -------------------- STOP GAME LOOP ANIMATIONS --------------------
        // stop idle animation so monkey isn't still moving when game is over
        idleAnimation.stop();

        // stop timer so time doesn't keep running after losing
        if (timerTimeline != null) {
            timerTimeline.stop();
        }

        // -------------------- LOCK INPUT --------------------
        // show game over message and prevent more answers
        questionLabel.setText("Game Over!");
        answerField.setDisable(true);

        // -------------------- SHOW GAME OVER BANNER --------------------
        if (gameOverView != null) {
            gameOverView.setVisible(true);
        }

        // -------------------- SHOW + POSITION RESTART BUTTON --------------------
        // restart button appears under the banner
        if (restartButton != null) {

            // width for centering
            double rbWidth = restartButton.getPrefWidth() > 0 ? restartButton.getPrefWidth() : 120;

            // center horizontally
            double rbX = (1280 - rbWidth) / 2.0;

            // place it under the gameOver banner
            double rbY = gameOverView != null
                    ? gameOverView.getLayoutY() + gameOverView.getFitHeight() + 140
                    : 720 / 2.0 - 15;

            // apply layout and enable it
            restartButton.setLayoutX(rbX);
            restartButton.setLayoutY(rbY);
            restartButton.setVisible(true);
            restartButton.setDisable(false);
        }
    }


    // ========================================================================
// SPRITE FACING DIRECTION (LEFT/RIGHT) BASED ON PATH
// ========================================================================
    private void setFacingForPath(int pathIndex) {

        // -------------------- WHAT THIS METHOD DOES --------------------
        // I flip the monkey sprite using setScaleX:
        // - scaleX =  1  means normal (faces left in our sprites)
        // - scaleX = -1  means mirrored (faces right in our sprites)
        //
        // pathIndex is 0..4 (matching paths 1..5)

        switch (pathIndex) {

            // paths that should end with the monkey facing LEFT
            case 0:
            case 2:
            case 4:
                monkeyView.setScaleX(1);
                break;

            // paths that should end with the monkey facing RIGHT
            case 1:
            case 3:
                monkeyView.setScaleX(-1);
                break;

            default:
                // if something weird happens, do nothing
                break;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}