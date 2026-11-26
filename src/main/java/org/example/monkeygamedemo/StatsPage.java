package org.example.monkeygamedemo;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class StatsPage extends BorderPane {

    private final HelloApplication app;

    public StatsPage(HelloApplication app) {
        this.app = app;

        setBackground(app.imageBackground());
        setPadding(new Insets(0));

        buildUI();
        buildBottomBar();
    }

    // ---------------------------------------------------------------
    // MAIN CONTENT
    // ---------------------------------------------------------------
    private void buildUI() {
        VBox content = new VBox(25);
        content.setAlignment(Pos.CENTER);

        // TITLE
        Text title = new Text("Stats");
        title.setFill(Color.web("#F5F0C8"));
        title.setFont(app.titleFont(48));

        // Stats info
        Text statsInfo = new Text();
        statsInfo.setFill(Color.web("#F5F0C8"));
        statsInfo.setFont(app.uiFont(24));

        if (app.currentUser == null) {
            statsInfo.setText("Player: Guest\nStats are not saved for guests.");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Player: ").append(app.currentUser.name).append("\n");
            for (int levelId = 1; levelId <= 4; ++levelId) {
                if (app.currentUser.levelStats == null
                        || !app.currentUser.levelStats.containsKey(levelId)) {
                    sb.append("Level ").append(levelId).append(": not played yet.\n");
                } else {
                    levelStats ls = app.currentUser.levelStats.get(levelId);
                    sb.append("Level ").append(levelId).append(":\n");
                    if (ls.bestTimeSeconds <= 0 || ls.bestTimeSeconds == Integer.MAX_VALUE) {
                        sb.append("  Best Time: -\n");
                    } else {
                        sb.append("  Best Time: ").append(ls.bestTimeSeconds).append(" s\n");
                    }
                }
            }
            statsInfo.setText(sb.toString());
        }

        content.getChildren().addAll(title, statsInfo);
        setCenter(content);
    }


    private void buildBottomBar() {

        Button backBtn = app.createBackButton();

        // Greeting text
        String displayName =
                (app.currentUser != null && app.currentUser.name != null)
                        ? "Hi " + app.currentUser.name
                        : "Guest";

        Button greetingBtn = app.gameButton(displayName);

        // Greeting button should not navigate anywhere
        greetingBtn.setOnAction(e -> {});

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottom = new HBox(10, backBtn, spacer, greetingBtn);
        bottom.setPadding(new Insets(20));
        bottom.setAlignment(Pos.CENTER_LEFT);

        setBottom(bottom);
    }
}
