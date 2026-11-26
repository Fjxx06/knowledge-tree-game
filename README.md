# Knowledge Tree: Jungle Monkey Quest

A JavaFX pixel-art quiz game. You play a monkey climbing through the jungle. Each level asks five
software-engineering questions (for example requirements engineering), and every right answer moves
the monkey along its path. Wrong answers cost a banana life, and a timer tracks your best time.

![Home screen](docs/screenshot.png)

## Features

- Sign up, sign in, and edit your profile (name, email, phone, password, profile picture)
- Level map with 4 levels that unlock as you progress
- 5 multiple-choice questions per level, banana lives, timer, pause menu
- Stats page with your best time per level

## Run it

You need **Java 21** (JDK). Maven comes with the project (the `mvnw` wrapper).

```bash
# macOS / Linux
./mvnw clean javafx:run

# Windows
mvnw.cmd clean javafx:run
```

In IntelliJ: open the folder, then run `HelloApplication` (in `src/main/java/org/example/monkeygamedemo`).

Accounts are saved to `users.txt` in the folder you run from. That file is ignored by git, so your
local accounts never get pushed.

## Docs

- [Requirements](docs/REQUIREMENTS.md)
- [Architecture](docs/ARCHITECTURE.md)

## Tech

Java 21, JavaFX 21, Maven.
