# Game Progress Tracker

An Android app for keeping track of the video games you want to play, are playing, or completed. Log progress, hours played, ratings, as well as notes for every game all saved on your device.

---

## Features

- **Progress tracking:** see every game with its status, a progress bar (0–100%), hours played and star rating
- **Stats overview:** total games, how many you're playing, completion rate and total hours
- **Search and filter:** find games by title or platform, and filter by Backlog, Playing or Finished
- **Add and edit games:** title, platform, status, progress, hours, rating and notes
- **Game notes:** add dated notes to any game (like *"Beat the first boss!"*), then edit or delete them
- **Status kept in sync:** making progress on a Backlog game moves it to Playing, and reaching 100% marks it Finished
- **Settings and preferences:** dark mode, sort order (Recently added, Title A–Z, Most progress), show or hide stats, clear finished games, reset to sample games
- **Built-in help:** tap the **?** icon to see what the app does and how to use each screen
- **Saves automatically:** games, notes and settings are stored with SharedPreferences, so nothing is lost when the app closes

---

## Screens (Activities)

| Activity | Purpose |
|---|---|
| `MainActivity` | Home screen with stats, search, filters and the game list |
| `AddGameActivity` | Add a new game or edit an existing one |
| `GameDetailActivity` | Update progress, hours, status + rating, and manage notes |
| `SettingsActivity` | Dark mode, sorting, includes preferences and data management |
| `HelpActivity` | What the app is for and how to use it |

---

## Language(s) and Tools Used

- **Kotlin**
- **Jetpack Compose** with **Material 3**
- **JSON** (`org.json`) for saving data
- **JUnit** for unit tests

---

## How to Run

### Requirements
- A recent version of [Android Studio](https://developer.android.com/studio)
- An Android emulator or a phone running **Android 7.0 (API 24) or newer**

### Steps
1. **Clone the repository:**
   ```bash
   git clone https://github.com/KillianW-IvyTech/GameTracker.git
   ```
   (Or Download by zip and unzip it)
2. **Open it in Android Studio:** go to **File → Open** and select the `GameTracker` folder.
3. **Let Gradle sync:** Android Studio downloads everything it needs automatically. This can take a few minutes the first time.
4. **Pick a device:** choose an emulator from **Device Manager**, or plug in a phone with USB debugging turned on.
5. **Run the app:** click the green **▶ Run** button, or press **Shift + F10** (Windows/Linux) or **Ctrl + R** (Mac).

The app starts with 6 sample games so you can try it out right away, without having to add any.

> **Extra:** If you change the sample games in `GameRepository.kt`, open the app and go to **Settings -> Reset to sample games** to see your changes. The app keeps its saved list until you do. As well you can remove the sample games if wanted.

---

## Running the Tests

Unit tests for the game rules (status and progress syncing, and sorting) are in `app/src/test/.../GameRulesTest.kt`.

To run them in Android Studio, right-click the `test` folder and choose **Run 'Tests in…'**, or run this from the project folder:
```bash
./gradlew test
```

---

## Creator

**Killian Wallace**
Software Development student at Ivy Tech Community College
