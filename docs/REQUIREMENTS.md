# Requirements

## Functional

| ID | Requirement |
|----|-------------|
| F1 | A player can create an account (name, username, email, phone, password, profile picture). |
| F2 | A player can sign in and sign out; the session is remembered between screens. |
| F3 | A player can view and edit their profile, including changing the password and picture. |
| F4 | The game shows a level map with 4 levels; locked levels show a lock icon. |
| F5 | Each level shows 5 multiple-choice questions one at a time. |
| F6 | A correct answer moves the monkey forward and fills the progress bar. |
| F7 | A wrong answer removes one banana life; losing all lives shows Game Over. |
| F8 | Each level has a timer, and the best completion time is saved per level. |
| F9 | A player can pause, resume, restart, or quit to the map from inside a level. |
| F10 | A Stats page shows the player's results. |

## Non-functional

| ID | Requirement |
|----|-------------|
| N1 | Runs on Windows, macOS and Linux with Java 21. |
| N2 | Fixed 1280x720 window so the pixel art lines up. |
| N3 | Starts with one command (`./mvnw clean javafx:run`), no database or server needed. |
| N4 | Account data stays local in a plain text file (`users.txt`), excluded from git. |
| N5 | Screens switch instantly by swapping the scene root, with no reloading of the window. |

## Known limitations

- Passwords are stored in plain text in `users.txt`. Fine for a class demo, not for real users.
- Questions are hard-coded in each `Level_N.java` file.
