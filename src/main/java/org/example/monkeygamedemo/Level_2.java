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

public class Level_2 extends Application {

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

    private Image progEmptyImage;
    private Image prog1Image;
    private Image prog2Image;
    private Image prog3Image;
    private Image prog4Image;
    private Image prog5Image;
    private ImageView progView;

    private Image gameOverImage;
    private ImageView gameOverView;

    // helper to grab (or create) the stats object for Level 2 for the logged-in user
    private levelStats getLevel2Stats() {

        // if nobody is logged in (or no current user loaded), we can't save/read stats
        // so just return null and the level will run without tracking best time, etc.
        if (!HelloApplication.globalLoggedIn || HelloApplication.globalCurrentUser == null) {
            return null;
        }

        // grab the currently logged-in user from the global session state
        User u = HelloApplication.globalCurrentUser;

        // make sure the user's stats map exists (this is where we store stats per level)
        // if it's null, initialize it once
        if (u.levelStats == null) {
            u.levelStats = new java.util.HashMap<>();
        }

        // pull the stats entry for Level 2 using key = 2
        // (each level uses its level number as the key)
        levelStats stats = u.levelStats.get(2);

        // if this user has never played Level 2 before, there won't be a stats object yet
        // so we create one and store it back into the map
        if (stats == null) {
            stats = new levelStats();
            u.levelStats.put(2, stats);
        }

        // return the stats object so Level 2 can update best time, completion, etc.
        return stats;
    }

    @Override
    public void start(Stage stage) {

        Image bgImage = new Image(getClass().getResource("background.jpg").toExternalForm());
        ImageView bgView = new ImageView(bgImage);
        bgView.setPreserveRatio(true);
        bgView.setSmooth(false);

        idleImage1 = new Image(getClass().getResource("Monkey_IDLE_1_FINALL.png").toExternalForm());
        idleImage2 = new Image(getClass().getResource("Monkey_IDLE_2_FINALL.png").toExternalForm());
        readyImage = new Image(getClass().getResource("monkey_ready_to.png").toExternalForm());
        jumpImage = new Image(getClass().getResource("monkey_jump.png").toExternalForm());
        bananaFullImage = new Image(getClass().getResource("banana_heart_FINAL.png").toExternalForm());
        bananaEmptyImage = new Image(getClass().getResource("banana_unheart_FINAL.png").toExternalForm());
        progEmptyImage = new Image(getClass().getResource("progempt.png").toExternalForm());
        prog1Image    = new Image(getClass().getResource("prog1.png").toExternalForm());
        prog2Image    = new Image(getClass().getResource("prog2.png").toExternalForm());
        prog3Image    = new Image(getClass().getResource("prog3.png").toExternalForm());
        prog4Image    = new Image(getClass().getResource("prog4.png").toExternalForm());
        prog5Image    = new Image(getClass().getResource("prog5.png").toExternalForm());
        gameOverImage = new Image(getClass().getResource("gameover.png").toExternalForm());
        levelCompleteImage = new Image(getClass().getResource("lvlcomplete.png").toExternalForm());
        bananaViews = new ImageView[3];

        double bananaSize = 90;
        double bananaSpacing = 5;
        double bananaMargin = 10;
        double bananasStartX = bananaMargin;
        double bananasY = bananaMargin;
        double bananaCropWidth = Math.min(140, bananaFullImage.getWidth());
        double bananaCropHeight = Math.min(140, bananaFullImage.getHeight());
        double bananaCropX = (bananaFullImage.getWidth() - bananaCropWidth) / 2.0;
        double bananaCropY = (bananaFullImage.getHeight() - bananaCropHeight) / 2.0;

        monkeyView = new ImageView(idleImage1);
        monkeyView.setViewport(new Rectangle2D(220, 110, 200, 200));
        monkeyView.setFitWidth(150);
        monkeyView.setFitHeight(150);
        monkeyView.setPreserveRatio(true);
        monkeyView.setScaleX(-1);
        monkeyView.setLayoutX(600);
        monkeyView.setLayoutY(560);

        Group root = new Group(bgView);

        restartButton = new Button("Restart");
        restartButton.setFont(Font.font("BoldPixels", 22));
        restartButton.setTextFill(Color.web("#3A2B12"));
        restartButton.setMinWidth(260);
        restartButton.setPrefWidth(260);
        restartButton.setPadding(new Insets(10, 20, 10, 20));

        String restartBaseStyle =
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;";
        String restartHoverStyle =
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;";

        restartButton.setStyle(restartBaseStyle);
        restartButton.setOnMouseEntered(e -> restartButton.setStyle(restartHoverStyle));
        restartButton.setOnMouseExited(e -> restartButton.setStyle(restartBaseStyle));

        restartButton.setVisible(false);
        restartButton.setDisable(true);
        restartButton.setOnAction(e ->
                resetGame());

        menuButton = new Button("Menu");
        menuButton.setFont(Font.font("BoldPixels", 22));
        menuButton.setTextFill(Color.web("#3A2B12"));
        menuButton.setMinWidth(260);
        menuButton.setPrefWidth(260);
        menuButton.setPadding(new Insets(10, 20, 10, 20));

        nextLevelButton = new Button("Next Level");
        nextLevelButton.setFont(Font.font("BoldPixels", 22));
        nextLevelButton.setTextFill(Color.web("#3A2B12"));
        nextLevelButton.setMinWidth(260);
        nextLevelButton.setPrefWidth(260);
        nextLevelButton.setPadding(new Insets(10, 20, 10, 20));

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


        menuButton.setStyle(menuBaseStyle);
        menuButton.setOnMouseEntered(e ->
                menuButton.setStyle(menuHoverStyle));
        menuButton.setOnMouseExited(e ->
                menuButton.setStyle(menuBaseStyle));
        menuButton.setOnAction(e -> openMenu());

        nextLevelButton.setStyle(menuBaseStyle);
        nextLevelButton.setOnMouseEntered(e ->
                nextLevelButton.setStyle(menuHoverStyle));
        nextLevelButton.setOnMouseExited(e ->
                nextLevelButton.setStyle(menuBaseStyle));

        nextLevelButton.setVisible(false);
        nextLevelButton.setDisable(true);

        resumeButton.setStyle(menuBaseStyle);
        resumeButton.setOnMouseEntered(e ->
                resumeButton.setStyle(menuHoverStyle));
        resumeButton.setOnMouseExited(e ->
                resumeButton.setStyle(menuBaseStyle));

        settingsButton.setStyle(menuBaseStyle);
        settingsButton.setOnMouseEntered(e ->
                settingsButton.setStyle(menuHoverStyle));
        settingsButton.setOnMouseExited(e ->
                settingsButton.setStyle(menuBaseStyle));

        quitButton.setStyle(menuBaseStyle);
        quitButton.setOnMouseEntered(e ->
                quitButton.setStyle(menuHoverStyle));
        quitButton.setOnMouseExited(e ->
                quitButton.setStyle(menuBaseStyle));


        resumeButton.setOnAction(e ->
                closeMenu());

        settingsButton.setOnAction(e -> {
            Stage settingsStage = new Stage();
            SettingsPage page = new SettingsPage(
                    null,
                    () -> {
                        settingsStage.close();
                        closeMenu();  // resume the level
                    }
            );

            Image welcomeImage = new Image(
                    getClass().getResource("WelcomePage.png").toExternalForm()
            );
            ImageView welcomeView = new ImageView(welcomeImage);
            welcomeView.setPreserveRatio(true);

            double targetW = 1280;
            double targetH = 720;
            double sx = targetW / welcomeImage.getWidth();
            double sy = targetH / welcomeImage.getHeight();
            double scale = Math.max(sx, sy);
            welcomeView.setFitWidth(welcomeImage.getWidth() * scale);
            welcomeView.setFitHeight(welcomeImage.getHeight() * scale);

            StackPane settingsRoot = new StackPane();
            settingsRoot.getChildren().addAll(welcomeView, page);

            StackPane.setAlignment(page, Pos.CENTER);

            Scene settingsScene = new Scene(settingsRoot, 1280, 720);
            settingsStage.setScene(settingsScene);
            settingsStage.setTitle("Settings");
            settingsStage.setResizable(false);
            settingsStage.show();
        });

        quitButton.setOnAction(e -> {
            try {
                Level_Map map = new Level_Map();
                Stage mapStage = new Stage();
                map.start(mapStage);
                stage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        double menuMargin = 15;
        double menuWidth = menuButton.getPrefWidth();
        menuButton.setLayoutX(1280 - menuWidth - menuMargin);
        menuButton.setLayoutY(menuMargin);

        root.getChildren().add(menuButton);
        root.getChildren().add(nextLevelButton);

        double centerX = 1280 / 2.0;
        double centerY = 720 / 2.0;
        double buttonSpacing = 70;

        double stackWidth = resumeButton.getPrefWidth() > 0 ? resumeButton.getPrefWidth() : 200;
        double baseX = centerX - stackWidth / 2.0;

        resumeButton.setLayoutX(baseX);
        resumeButton.setLayoutY(centerY - buttonSpacing);
        settingsButton.setLayoutX(baseX);
        settingsButton.setLayoutY(centerY);
        quitButton.setLayoutX(baseX);
        quitButton.setLayoutY(centerY + buttonSpacing);

        resumeButton.setVisible(false);
        resumeButton.setDisable(true);
        settingsButton.setVisible(false);
        settingsButton.setDisable(true);
        quitButton.setVisible(false);
        quitButton.setDisable(true);

        root.getChildren().addAll(resumeButton, settingsButton, quitButton);

        Scene scene = new Scene(root, 1280, 720);
        root.getChildren().add(restartButton);

        progView = new ImageView(progEmptyImage);

        progView.setPreserveRatio(true);


        double progHeight = 60;
        double aspect = progEmptyImage.getWidth() / progEmptyImage.getHeight();
        double progWidth = progHeight * aspect;

        progView.setFitHeight(progHeight);
        progView.setFitWidth(progWidth);

        double margin = 10;
        double progX = 1280 - progWidth - margin;
        double progY = 720 - progHeight - margin;

        progView.setLayoutX(progX);
        progView.setLayoutY(progY);
        root.getChildren().add(progView);

        gameOverView = new ImageView(gameOverImage);
        gameOverView.setPreserveRatio(true);
        gameOverView.setFitWidth(500);
        double goX = (1280 - 500) / 2.0;
        double goY = 180;
        gameOverView.setLayoutX(goX);
        gameOverView.setLayoutY(goY);
        gameOverView.setVisible(false);
        root.getChildren().add(gameOverView);

        levelCompleteView = new ImageView(levelCompleteImage);
        levelCompleteView.setPreserveRatio(true);
        levelCompleteView.setFitWidth(500);
        double lcX = (1280 - 500) / 2.0;
        double lcY = 180;
        levelCompleteView.setLayoutX(lcX);
        levelCompleteView.setLayoutY(lcY);
        levelCompleteView.setVisible(false);
        root.getChildren().add(levelCompleteView);

        for (int i = 0; i < 3; i++) {
            ImageView bananaView = new ImageView(bananaFullImage);

            bananaView.setViewport(new Rectangle2D(bananaCropX, bananaCropY, bananaCropWidth, bananaCropHeight));
            bananaView.setFitWidth(bananaSize);
            bananaView.setFitHeight(bananaSize);
            bananaView.setPreserveRatio(true);

            double x = bananasStartX + i * (bananaSize + bananaSpacing);
            bananaView.setLayoutX(x);
            bananaView.setLayoutY(bananasY);

            bananaViews[i] = bananaView;
            root.getChildren().add(bananaView);
        }


        timerLabel = new Label("Time 00:00");
        double timerX = bananasStartX;
        double timerY = bananasY + bananaSize + 10;
        timerLabel.setLayoutX(timerX);
        timerLabel.setLayoutY(timerY);
        timerLabel.setTextFill(Color.WHITE);

        timerLabel.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 18; -fx-font-weight: bold;");
        root.getChildren().add(timerLabel);

        elapsedSeconds = 0;
        timerTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    elapsedSeconds++;
                    int minutes = elapsedSeconds / 60;
                    int seconds = elapsedSeconds % 60;
                    timerLabel.setText(String.format("Time %02d:%02d", minutes, seconds));
                })
        );
        timerTimeline.setCycleCount(Animation.INDEFINITE);
        timerTimeline.play();


        double targetW = 1280;
        double targetH = 720;

        double sx = targetW / bgImage.getWidth();
        double sy = targetH / bgImage.getHeight();
        double scale = Math.max(sx, sy);

        bgView.setFitWidth(bgImage.getWidth() * scale);
        bgView.setFitHeight(bgImage.getHeight() * scale);


        double boxX = 60;
        double boxY = 380;
        double boxWidth = 420;
        double boxHeight = 300;

        Rectangle questionBox = new Rectangle(boxX, boxY, boxWidth, boxHeight);

        questionBox.setFill(Color.rgb(20, 15, 5, 0.85));
        questionBox.setStroke(Color.web("#E7B935"));
        questionBox.setStrokeWidth(3);
        questionBox.setArcWidth(20);
        questionBox.setArcHeight(20);

        // Array of questions (one per path)
        questions = new String[]{
                "Q1. In UML, structural models focus on:\n" +
                        "\n" +
                        "A. How the system reacts to events\n" +
                        "B. The static organization of data and classes\n" +
                        "C. Testing strategies\n" ,
                "Q2. In a UML class diagram, the symbol **+** means:\n" +
                        "\n" +
                        "A. Protected\n" +
                        "B. Private\n" +
                        "C. Public",
                "Q3. Aggregation is used when:\n" +
                        "\n" +
                        "A. The part cannot exist without the whole\n" +
                        "B. The part can exist independently from the whole\n" +
                        "C. Two classes share the same parent",
                "Q4. Generalization represents what kind of relationship?\n" +
                        "\n" +
                        "A. Uses-a\n" +
                        "B. Has-a\n" +
                        "C. Is-a",
                "Q5. What is the main purpose of a use-case diagram?\n" +
                        "\n" +
                        "A. To describe database tables\n" +
                        "B. To show interactions between actors and the system\n" +
                        "C. To test the system’s load"
        };

        correctAnswers = new String[]{
                "b",
                "c",
                "b",
                "c",
                "b"
        };

        questionLabel = new Label(questions[0]);
        questionLabel.setLayoutX(boxX + 20);
        questionLabel.setLayoutY(boxY + 20);
        questionLabel.setPrefWidth(boxWidth - 40);
        questionLabel.setWrapText(true);
        questionLabel.setTextFill(Color.web("#F8E6B0"));
        questionLabel.setStyle(
                "-fx-font-family: 'BoldPixels';" +
                        "-fx-font-size: 22;" +
                        "-fx-font-weight: bold;"
        );

        answerField = new TextField();
        answerField.setLayoutX(boxX + 20);
        answerField.setLayoutY(boxY + boxHeight - 65);
        answerField.setPrefWidth(boxWidth - 140);
        answerField.setOnAction(e -> handleAnswer());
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

        Button submitButton = new Button("Submit");
        submitButton.setLayoutX(boxX + boxWidth - 100);
        submitButton.setLayoutY(boxY + boxHeight - 65);
        submitButton.setPrefWidth(80);
        submitButton.setOnAction(e -> handleAnswer());
        submitButton.setFont(Font.font("BoldPixels", 18));
        submitButton.setTextFill(Color.web("#3A2B12"));
        submitButton.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        );
        submitButton.setOnMouseEntered(ev -> submitButton.setStyle(
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;"
        ));
        submitButton.setOnMouseExited(ev -> submitButton.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        ));

        root.getChildren().addAll(questionBox, questionLabel, answerField, submitButton);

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

        path1.setStroke(Color.RED);
        path2.setStroke(Color.BLUE);
        path3.setStroke(Color.GREEN);
        path4.setStroke(Color.YELLOW);
        path5.setStroke(Color.PURPLE);

        path1.setStrokeWidth(3);
        path2.setStrokeWidth(3);
        path3.setStrokeWidth(3);
        path4.setStrokeWidth(3);
        path5.setStrokeWidth(3);

        paths = new Path[]{path1, path2, path3, path4, path5};

        root.getChildren().add(monkeyView);

        idleAnimation = new Timeline(
                new KeyFrame(Duration.seconds(0.5), e -> {
                    if (monkeyView.getImage() == idleImage1) {
                        monkeyView.setImage(idleImage2);
                    } else {
                        monkeyView.setImage(idleImage1);
                    }
                })
        );
        idleAnimation.setCycleCount(Animation.INDEFINITE);
        idleAnimation.play();

        currentQuestionIndex = 0;
        updateProgressBar();

        stage.setScene(scene);
        stage.setTitle("Level 2");
        stage.setResizable(false);
        stage.show();
    }

    private void openMenu() {

        if (timerTimeline != null && timerTimeline.getStatus() == Animation.Status.RUNNING) {
            menuTimerPaused = true;
            timerTimeline.stop();
        } else {
            menuTimerPaused = false;
        }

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

        if (timerTimeline != null && menuTimerPaused) {
            timerTimeline.play();
            menuTimerPaused = false;
        }
    }

    private void updateProgressBar() {
        if (progView == null) {
            return;
        }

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

    private void handleAnswer() {
        if (currentQuestionIndex >= questions.length || paths == null) {
            return;
        }
        if (bananasLeft <= 0) {
            return;
        }

        idleAnimation.stop();

        String userAnswer = answerField.getText().trim();
        answerField.clear();
        String correct = correctAnswers[currentQuestionIndex];

        if (!userAnswer.equalsIgnoreCase(correct)) {

            loseBanana();

            if (bananasLeft <= 0) {

                return;
            }

            questionLabel.setText("Try again!\n" + questions[currentQuestionIndex]);
            answerField.clear();
            idleAnimation.play();
            return;
        }

        int pathIndex = currentQuestionIndex;
        Path currentPath = paths[pathIndex];

        setFacingForPath(pathIndex);

        PathTransition transition = new PathTransition();
        transition.setDuration(Duration.seconds(0.5));
        transition.setPath(currentPath);
        transition.setNode(monkeyView);
        transition.setOrientation(PathTransition.OrientationType.NONE);

        transition.setOnFinished(e -> {

            double finalX = monkeyView.getLayoutX() + monkeyView.getTranslateX();
            double finalY = monkeyView.getLayoutY() + monkeyView.getTranslateY();
            monkeyView.setLayoutX(finalX);
            monkeyView.setLayoutY(finalY);
            monkeyView.setTranslateX(0);
            monkeyView.setTranslateY(0);


            monkeyView.setImage(readyImage);
            PauseTransition postPause = new PauseTransition(Duration.millis(150));
            postPause.setOnFinished(ev -> idleAnimation.play());
            postPause.play();

            currentQuestionIndex++;
            updateProgressBar();

            if (currentQuestionIndex < questions.length) {
                questionLabel.setText(questions[currentQuestionIndex]);
                answerField.clear();
            } else {
                questionLabel.setText("All questions completed!");
                answerField.setDisable(true);
                if (timerTimeline != null) {
                    timerTimeline.stop();
                }
                levelCompleted();
            }
        });

        monkeyView.setImage(readyImage);
        PauseTransition prePause = new PauseTransition(Duration.millis(150));
        prePause.setOnFinished(ev -> {
            monkeyView.setImage(jumpImage);
            transition.play();
        });
        prePause.play();
    }

    private void levelCompleted() {

        Level_Map.level2Completed = true;
        levelStats stats = getLevel2Stats();
        if (stats != null && elapsedSeconds > 0 &&
                (stats.bestTimeSeconds == Integer.MAX_VALUE || elapsedSeconds < stats.bestTimeSeconds)) {
            stats.bestTimeSeconds = elapsedSeconds;
        }



        if (levelCompleteView != null) {
            levelCompleteView.setVisible(true);
        }
        if (nextLevelButton != null) {
            double nbWidth = nextLevelButton.getPrefWidth() > 0 ? nextLevelButton.getPrefWidth() : 160;
            double nbX = (1280 - nbWidth) / 2.0;


            double nbY = levelCompleteView != null
                    ? levelCompleteView.getLayoutY() + levelCompleteView.getFitHeight() + 180
                    : 720 / 2.0 - 15;

            nextLevelButton.setLayoutX(nbX);
            nextLevelButton.setLayoutY(nbY);
            nextLevelButton.setVisible(true);
            nextLevelButton.setDisable(false);


            nextLevelButton.setOnAction(e -> {
                try {
                    Level_3 level3 = new Level_3();
                    Stage s = new Stage();
                    level3.start(s);
                    Stage currentStage = (Stage) nextLevelButton.getScene().getWindow();
                    currentStage.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        }
    }

    private void loseBanana() {
        if (bananasLeft <= 0 || bananaViews == null) {
            return;
        }

        bananasLeft--;


        ImageView toChange = bananaViews[bananasLeft];
        toChange.setImage(bananaEmptyImage);

        if (bananasLeft == 0) {
            gameOver();
        }
    }

    private void resetGame() {
        bananasLeft = 3;
        if (bananaViews != null) {
            for (int i = 0; i < bananaViews.length; i++) {
                if (bananaViews[i] != null) {
                    bananaViews[i].setImage(bananaFullImage);
                }
            }
        }

        monkeyView.setLayoutX(600);
        monkeyView.setLayoutY(560);
        monkeyView.setTranslateX(0);
        monkeyView.setTranslateY(0);
        monkeyView.setImage(idleImage1);
        monkeyView.setScaleX(-1);

        currentQuestionIndex = 0;
        if (questions != null && questions.length > 0) {
            questionLabel.setText(questions[0]);
        }
        updateProgressBar();
        answerField.clear();
        answerField.setDisable(false);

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
        menuTimerPaused = false;

        if (timerTimeline != null) {
            timerTimeline.stop();
        }
        elapsedSeconds = 0;
        if (timerLabel != null) {
            timerLabel.setText("Time 00:00");
        }

        idleAnimation.play();
        if (timerTimeline != null) {
            timerTimeline.play();
        }
    }

    private void gameOver() {
        idleAnimation.stop();
        if (timerTimeline != null) {
            timerTimeline.stop();
        }
        questionLabel.setText("Game Over!");
        answerField.setDisable(true);

        if (gameOverView != null) {
            gameOverView.setVisible(true);
        }

        if (restartButton != null) {
            double rbWidth = restartButton.getPrefWidth() > 0 ? restartButton.getPrefWidth() : 120;
            double rbX = (1280 - rbWidth) / 2.0;
            double rbY = gameOverView != null
                    ? gameOverView.getLayoutY() + gameOverView.getFitHeight() + 140
                    : 720 / 2.0 - 15;
            restartButton.setLayoutX(rbX);
            restartButton.setLayoutY(rbY);
            restartButton.setVisible(true);
            restartButton.setDisable(false);
        }
    }

    private void setFacingForPath(int pathIndex) {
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