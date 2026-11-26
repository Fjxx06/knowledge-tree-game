# Architecture

A single JavaFX desktop app. `HelloApplication` owns the window and swaps between pages. Each level is
its own screen class. Accounts are kept in a local text file.

## Components

```mermaid
flowchart TD
    App[HelloApplication<br/>main window + navigation]
    App --> Home[Home menu]
    App --> SignIn[SignInPage]
    App --> SignUp[SignUpPage]
    App --> Profile[ProfilePage]
    App --> Settings[SettingsPage]
    App --> Stats[StatsPage]
    Home --> Map[Level_Map]
    Map --> L1[Level_1]
    Map --> L2[Level_2]
    Map --> L3[Level_3]
    Map --> L4[Level_4]
    SignIn --> DB[(AccountDatabase / UserDatabase)]
    SignUp --> DB
    Profile --> DB
    DB --> File[(users.txt / session.txt)]
    L1 & L2 & L3 & L4 --> LS[levelStats<br/>best time]
    Res[resources/<br/>images + BoldPixels font] -.-> App
```

## Playing a level

```mermaid
sequenceDiagram
    actor P as Player
    participant M as Level_Map
    participant L as Level_N
    P->>M: pick an unlocked level
    M->>L: open level, start timer
    loop 5 questions
        L->>P: show question (A/B/C)
        P->>L: answer
        alt correct
            L->>L: move monkey, fill progress bar
        else wrong
            L->>L: lose a banana life
        end
    end
    alt all answered
        L->>P: Level Complete, save best time
    else no lives left
        L->>P: Game Over
    end
```

## Key files

| File | Role |
|------|------|
| `HelloApplication.java` | Entry point, window, page navigation, login state |
| `Level_Map.java` | Level selection screen |
| `Level_1..4.java` | Quiz levels (questions, answers, animation, lives, timer) |
| `AccountDatabase.java`, `UserDatabase.java`, `User.java` | Account storage in `users.txt` |
| `SignInPage`, `SignUpPage`, `ProfilePage`, `SettingsPage`, `StatsPage` | Menu screens |
| `src/main/resources/...` | Pixel art, sprites and the BoldPixels font |
