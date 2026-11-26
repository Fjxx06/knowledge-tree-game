package org.example.monkeygamedemo;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

// main app class for the monkey game
// owns the main window + handles switching between the big screens (home, stats, settings, etc.)
public class HelloApplication extends Application {

    // global login info so if we reopen the main menu we still know who's logged in
    public static boolean globalLoggedIn = false;
    public static User globalCurrentUser = null;

    // login info for THIS HelloApplication instance
    public boolean isLoggedIn = false;
    public User currentUser = null;

    // the main window and the one Scene we keep reusing
    private Stage primaryStage;
    private Scene mainScene;

    @Override
    public void start(Stage stage) {

        // load my pixel font so every button / label can use it
        loadFonts();

        // if someone was already logged in before, pull that info back in
        if (globalLoggedIn && globalCurrentUser != null) {
            isLoggedIn = true;
            currentUser = globalCurrentUser;
        }

        // start on the home page, fixed 1280x720 to match my art
        mainScene = new Scene(buildHomePage(), 1280, 720);

        // basic stage setup: stick the scene on it, lock the size, show it
        primaryStage = stage;
        primaryStage.setScene(mainScene);
        primaryStage.setTitle("Jungle Monkey Quest");
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    // quick helper to change what screen we're showing without making a new Scene
    private void switchRoot(Parent root) {
        mainScene.setRoot(root);
    }

    // small helper methods to bounce between the main pages
    public void goToHome() { switchRoot(buildHomePage()); }              // main menu
    public void goToSignIn() { switchRoot(new SignInPage(this)); }       // login screen
    public void goToSignUp() { switchRoot(new SignUpPage(this)); }       // sign up screen
    public void goToSettings() { switchRoot(new SettingsPage(this)); }   // settings page
    public void goToStats() { switchRoot(new StatsPage(this)); }         // stats screen

    // open the profile page for whoever is logged in
    public void goToProfile() {
        if (currentUser == null) return; // no user = nothing to show
        ProfilePage p = new ProfilePage(this);
        p.loadUser(currentUser);         // push current user info into the profile screen
        switchRoot(p);
    }

    // BACKGROUND ------------------------------------------------------
    // helper to build the welcome screen background so I can reuse it
    public Background imageBackground() {
        // load the welcome PNG and squash it to 1280x720 (no repeat)
        Image img = new Image(
                getClass().getResource("WelcomePage.png").toExternalForm(),
                1280, 720, false, true
        );

        // wrap the image in a Background object I can slap on a Pane
        return new Background(new BackgroundImage(
                img, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, BackgroundSize.DEFAULT
        ));
    }

    // HOME PAGE -------------------------------------------------------
    // builds the main menu layout: title in the middle + buttons + profile in bottom right
    private Parent buildHomePage() {

        // use a BorderPane so I can put menu center and profile button at the bottom
        BorderPane root = new BorderPane();

        // put the jungle welcome screen as the background
        root.setBackground(imageBackground());

        // big game title at the top of the menu stack
        Text title = new Text("Jungle Monkey Quest");
        title.setFill(Color.WHITE);
        title.setFont(titleFont(48));

        // main menu buttons
        Button startBtn = gameButton("Start Game");
        startBtn.setOnAction(e ->
        {
            System.out.println("Start Pressed");
            try {
                // open the level map in a new Stage and close this main menu
                Level_Map map = new Level_Map();
                Stage mapStage = new Stage();
                map.start(mapStage);
                primaryStage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        });

        Button statsBtn = gameButton("Stats");      // jump to stats screen
        statsBtn.setOnAction(e -> goToStats());

        Button settingsBtn = gameButton("Settings"); // open settings
        settingsBtn.setOnAction(e -> goToSettings());

        Button quitBtn = gameButton("Quit");        // close the whole app
        quitBtn.setOnAction(e -> System.exit(0));

        // vertical stack: title on top, then all the main menu buttons
        VBox menu = new VBox(25, title, startBtn, statsBtn, settingsBtn, quitBtn);
        menu.setAlignment(Pos.CENTER);

        // drop the menu right in the center of the screen
        root.setCenter(menu);

        // bottom-right profile button (either greeting or "Sign In / Sign Up")
        Button profileBtn = createProfileButton();
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottom = new HBox(spacer, profileBtn);
        bottom.setPadding(new Insets(20));
        root.setBottom(bottom);

        return root;
    }

    // builds the profile button text depending on if the user is logged in or not
    public Button createProfileButton() {
        // if logged in -> "Hi <name>", otherwise -> "Sign In / Sign Up"
        Button b = gameButton(
                isLoggedIn && currentUser != null
                        ? "Hi " + currentUser.name
                        : "Sign In / Sign Up"
        );

        b.setOnAction(e -> {
            if (isLoggedIn) goToProfile();
            else goToSignIn();
        });

        return b;
    }

    // BACK BUTTON -----------------------------------------------------
    // generic back button that always sends you to the home page
    public Button createBackButton() {
        Button b = gameButton("Back");
        b.setOnAction(e -> goToHome());
        return b;
    }

    // LOG OUT ---------------------------------------------------------
    // clear all login info (instance + global) and bounce back to home
    public void logOut() {
        isLoggedIn = false;
        currentUser = null;
        globalLoggedIn = false;
        globalCurrentUser = null;
        goToHome();
    }

    // SHOW LOGOUT POPUP ----------------------------------------------
    // tiny custom window to ask the player if they really want to log out
    public void showSignOutPopup() {

        // make a borderless child Stage so it feels like a custom dialog
        Stage popup = new Stage();
        popup.initOwner(primaryStage);
        popup.initStyle(javafx.stage.StageStyle.UNDECORATED);

        // simple vertical layout for the message + buttons
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.setBackground(new Background(new BackgroundFill(Color.web("#E7B935"), new CornerRadii(10), null)));

        // message text inside the popup
        Text msg = new Text("Log Out?\nAre you sure?");
        msg.setFont(uiFont(22));
        msg.setFill(Color.web("#3A2B12"));

        // yes = log out and close popup, no = just close popup
        Button yes = gameButton("Yes");
        yes.setOnAction(e -> {
            logOut();
            popup.close();
        });

        Button no = gameButton("No");
        no.setOnAction(e -> popup.close());

        HBox btns = new HBox(20, yes, no);
        btns.setAlignment(Pos.CENTER);

        box.getChildren().addAll(msg, btns);

        popup.setScene(new Scene(box));
        popup.show();
    }

    // LOGIN -----------------------------------------------------------
    // basic username + password check using my UserDatabase helper
    public User tryLogin(String username, String password) {

        // try to pull this user from the "database" (file-based helper)
        User u = UserDatabase.loadUser(username);

        if (u == null) return null;
        if (!u.password.equals(password)) return null;

        // if everything matches, mark them as logged in
        completeLogin(u);
        return u;
    }

    // store the logged in user both locally and in the static globals
    // then send them back to the home screen
    public void completeLogin(User u) {
        isLoggedIn = true;
        currentUser = u;
        globalLoggedIn = true;
        globalCurrentUser = u;
        goToHome();
    }

    // SIGN UP ---------------------------------------------------------
    // create a brand new User and auto-log them in
    public User tryCreateAccount(String name, String username, String email,
                                 String phone, String pw1, String pw2) {

        // quick check: both password fields must match
        if (!pw1.equals(pw2)) return null;

        // don't allow duplicate usernames
        if (UserDatabase.userExists(username)) return null;

        // for now every new user gets the same default pfp
        String defaultPic = "blue.png";


        User newUser = new User(name, username, email, phone, pw1, defaultPic);

        completeLogin(newUser);
        return newUser;
    }

    // BUTTON STYLE ----------------------------------------------------
    // one place where I define how all my "game" buttons look
    public Button gameButton(String text) {
        Button b = new Button(text);
        b.setFont(uiFont(22));
        b.setTextFill(Color.web("#3A2B12"));
        b.setMinWidth(260);
        b.setPadding(new Insets(10, 20, 10, 20));

        // base look: yellow button with brown border (matches banana/jungle theme)
        b.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        );

        // on hover: darken background and invert text colors
        b.setOnMouseEntered(e -> b.setStyle(
                "-fx-background-color: #6A5A38;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #E7B935;"
        ));

        // when mouse leaves: go back to the default style
        b.setOnMouseExited(e -> b.setStyle(
                "-fx-background-color: #E7B935;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #3A2B12;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: #3A2B12;"
        ));

        return b;
    }

    // FONTS -----------------------------------------------------------
    // load and reuse my custom pixel font everywhere
    private void loadFonts() {
        // register BoldPixels so I can call it by name later
        Font.loadFont(getClass().getResourceAsStream("BoldPixels.ttf"), 16);
    }

    // helper for regular UI text
    public Font uiFont(double size) { return Font.font("BoldPixels", size); }
    // helper for big title text
    public Font titleFont(double size) { return Font.font("BoldPixels", size); }

    // standard JavaFX entry point, just hands control to Application.launch()
    public static void main(String[] args) { launch(); }
}
