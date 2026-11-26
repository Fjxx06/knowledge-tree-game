
package org.example.monkeygamedemo;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.text.Font;

public class Level_Map extends Application {

    public static boolean level1Completed = false;
    public static boolean level2Completed = false;
    public static boolean level3Completed = false;
    public static boolean level4Completed = false;

    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Creates the level map UI as a reusable Parent, for use inside HelloApplication.
     * When app is non-null, navigation (e.g., Return to Main Menu) will use HelloApplication's navigation.
     */
    public Parent createContent(HelloApplication app) {
        return buildUI(app, null);
    }

    @Override
    public void start(Stage primaryStage) {
        double targetW = 1280;
        double targetH = 720;

        Parent root = buildUI(null, primaryStage);

        Scene scene = new Scene(root, targetW, targetH);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Level Map");
        primaryStage.setResizable(false); // lock window size like Level_1
        primaryStage.show();
    }

    /**
     * Builds the level map UI.
     * @param app              HelloApplication instance when embedded (null when run standalone)
     * @param stageForClosing  Stage to close when launching a level or returning to menu (only non-null in standalone mode)
     */
    private Group buildUI(HelloApplication app, Stage stageForClosing) {
        // --- Load level map background ---
        // Make sure this filename matches the actual file in your resources folder
        Image bgImage = new Image(
                getClass().getResource("Level_map_final.jpg").toExternalForm()
        );

        ImageView bgView = new ImageView(bgImage);
        bgView.setPreserveRatio(true);
        bgView.setSmooth(false);

        // Same window size as Level_1
        double targetW = 1280;
        double targetH = 720;

        // COVER mode: fill the whole window, no black bars
        double sx = targetW / bgImage.getWidth();
        double sy = targetH / bgImage.getHeight();
        double scale = Math.max(sx, sy);

        bgView.setFitWidth(bgImage.getWidth() * scale);
        bgView.setFitHeight(bgImage.getHeight() * scale);

        Group root = new Group(bgView);

        // --- "Return to Main Menu" button (bottom-right) ---
        Button returnButton = new Button("Return to Main Menu");
        // Use BoldPixels font at 22pt (must already be loaded as a font family)
        returnButton.setFont(Font.font("BoldPixels", 22));
        returnButton.setTextFill(Color.web("#3A2B12"));
        returnButton.setMinWidth(260);
        returnButton.setPrefWidth(260);
        returnButton.setPadding(new Insets(10, 20, 10, 20));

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

        returnButton.setStyle(baseStyle);
        returnButton.setOnMouseEntered(e -> returnButton.setStyle(hoverStyle));
        returnButton.setOnMouseExited(e -> returnButton.setStyle(baseStyle));

        // Position bottom-right with a small margin
        double margin = 20;
        double targetWLocal = 1280;
        double targetHLocal = 720;
        double buttonWidth = returnButton.getPrefWidth();
        double buttonHeight = 50; // approximate visual height
        double btnX = targetWLocal - buttonWidth - margin;
        double btnY = targetHLocal - buttonHeight - margin;
        returnButton.setLayoutX(btnX);
        returnButton.setLayoutY(btnY);

        if (app != null) {
            // Use the same behavior as the global back button from HelloApplication
            Button backPrototype = app.createBackButton();
            returnButton.setOnAction(backPrototype.getOnAction());
        } else {
            // Standalone behavior: open a new HelloApplication window and close this stage
            returnButton.setOnAction(e -> {
                try {
                    HelloApplication map = new HelloApplication();
                    Stage mapStage = new Stage();
                    map.start(mapStage);
                    if (stageForClosing != null) {
                        stageForClosing.close();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        }

        root.getChildren().add(returnButton);

        // --- Level icons and locks ---
        Image level1Image = new Image(getClass().getResource("lvl1.png").toExternalForm());
        Image level2Image = new Image(getClass().getResource("lvl2.png").toExternalForm());
        Image level3Image = new Image(getClass().getResource("lvl3.png").toExternalForm());
        Image level4Image = new Image(getClass().getResource("lvl4.png").toExternalForm());
        Image lockImage   = new Image(getClass().getResource("lock.png").toExternalForm());

        double iconSize = 80;
        double centerX = 1280 / 2.0;
        double baseX = centerX - iconSize / 2.0;

        double y1 = 443; // bottom branch
        double y2 = 350;
        double y3 = 260;
        double y4 = 175; // top branch

        ImageView level1View = new ImageView(level1Image);
        level1View.setFitWidth(iconSize);
        level1View.setFitHeight(iconSize);
        level1View.setPreserveRatio(true);
        level1View.setLayoutX(baseX+108);
        level1View.setLayoutY(y1);

        ImageView level2View = new ImageView(level2Image);
        level2View.setFitWidth(iconSize);
        level2View.setFitHeight(iconSize);
        level2View.setPreserveRatio(true);
        level2View.setLayoutX(baseX-65);
        level2View.setLayoutY(y2);

        ImageView level3View = new ImageView(level3Image);
        level3View.setFitWidth(iconSize);
        level3View.setFitHeight(iconSize);
        level3View.setPreserveRatio(true);
        level3View.setLayoutX(baseX+110);
        level3View.setLayoutY(y3);

        ImageView level4View = new ImageView(level4Image);
        level4View.setFitWidth(iconSize);
        level4View.setFitHeight(iconSize);
        level4View.setPreserveRatio(true);
        level4View.setLayoutX(baseX-50);
        level4View.setLayoutY(y4);

        // determine which levels are unlocked
        boolean level1Unlocked = true; // always available
        boolean level2Unlocked = level1Completed;
        boolean level3Unlocked = level2Completed;
        boolean level4Unlocked = level3Completed;

        double lockSize = 40;

        if (!level1Unlocked) {
            level1View.setOpacity(0.5);
            ImageView lock1 = new ImageView(lockImage);
            lock1.setFitWidth(lockSize);
            lock1.setFitHeight(lockSize);
            lock1.setPreserveRatio(true);
            lock1.setLayoutX(baseX + iconSize - lockSize * 0.7);
            lock1.setLayoutY(y1 - lockSize * 0.3);
            root.getChildren().add(lock1);
        }

        if (!level2Unlocked) {
            level2View.setOpacity(0.5);
            ImageView lock2 = new ImageView(lockImage);
            lock2.setFitWidth(lockSize);
            lock2.setFitHeight(lockSize);
            lock2.setPreserveRatio(true);
            lock2.setLayoutX(baseX-65 + iconSize - lockSize * 0.7);
            lock2.setLayoutY(y2 - lockSize * 0.3);
            root.getChildren().add(lock2);
        }

        if (!level3Unlocked) {
            level3View.setOpacity(0.5);
            ImageView lock3 = new ImageView(lockImage);
            lock3.setFitWidth(lockSize);
            lock3.setFitHeight(lockSize);
            lock3.setPreserveRatio(true);
            lock3.setLayoutX(baseX+110 + iconSize - lockSize * 0.7);
            lock3.setLayoutY(y3 - lockSize * 0.3);
            root.getChildren().add(lock3);
        }

        if (!level4Unlocked) {
            level4View.setOpacity(0.5);
            ImageView lock4 = new ImageView(lockImage);
            lock4.setFitWidth(lockSize);
            lock4.setFitHeight(lockSize);
            lock4.setPreserveRatio(true);
            lock4.setLayoutX(baseX-65 + iconSize - lockSize * 0.7);
            lock4.setLayoutY(y4 - lockSize * 0.3);
            root.getChildren().add(lock4);
        }

        // click handlers
        if (app == null) {
            level1View.setOnMouseClicked(e -> {
                try {
                    Level_1 level1 = new Level_1();
                    Stage s = new Stage();
                    level1.start(s);
                    if (stageForClosing != null) {
                        stageForClosing.close();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        } else {
            level1View.setOnMouseClicked(e -> {
                try {
                    // For now, open Level_1 in a new window; HelloApplication can later be refactored
                    Level_1 level1 = new Level_1();
                    Stage s = new Stage();
                    level1.start(s);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (level2Unlocked) {
            if (app == null) {
                level2View.setOnMouseClicked(e -> {
                    try {
                        Level_2 level2 = new Level_2();
                        Stage s = new Stage();
                        level2.start(s);
                        if (stageForClosing != null) {
                            stageForClosing.close();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            } else {
                level2View.setOnMouseClicked(e -> {
                    try {
                        Level_2 level2 = new Level_2();
                        Stage s = new Stage();
                        level2.start(s);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        }

        if (level3Unlocked) {
            if (app == null) {
                level3View.setOnMouseClicked(e -> {
                    try {
                        Level_3 level3 = new Level_3();
                        Stage s = new Stage();
                        level3.start(s);
                        if (stageForClosing != null) {
                            stageForClosing.close();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            } else {
                level3View.setOnMouseClicked(e -> {
                    try {
                        Level_3 level3 = new Level_3();
                        Stage s = new Stage();
                        level3.start(s);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        }

        if (level4Unlocked) {
            if (app == null) {
                level4View.setOnMouseClicked(e -> {
                    try {
                        Level_4 level4 = new Level_4();
                        Stage s = new Stage();
                        level4.start(s);
                        if (stageForClosing != null) {
                            stageForClosing.close();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            } else {
                level4View.setOnMouseClicked(e -> {
                    try {
                        Level_4 level4 = new Level_4();
                        Stage s = new Stage();
                        level4.start(s);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        }

        // add level icons on top of background (after returnButton)
        root.getChildren().addAll(level1View, level2View, level3View, level4View);

        return root;
    }
}
