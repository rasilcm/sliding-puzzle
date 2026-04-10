# 🧩 Slide Puzzle — Android (Java)

A polished sliding tile puzzle game built with native Android Java.

---

## 📱 Features

| Feature | Details |
|---|---|
| 🎮 Difficulties | Easy (3×3), Medium (4×4), Hard (5×5) |
| 🏆 Leaderboard | Top 10 scores per difficulty, stored locally |
| 🎵 Sound Effects | Programmatic tones — no audio files needed |
| ✨ Animations | Smooth tile slides + win celebration |
| ⏱ Stats | Live move counter + timer |
| 🔇 Sound Toggle | On/off button on the main menu |

---

## 🚀 How to Open in Android Studio

1. **Unzip** this project folder
2. Open **Android Studio** → `File > Open` → select the `SlidingPuzzle` folder
3. Wait for Gradle sync to finish (may take a minute first time)
4. Connect an Android device or start an emulator (API 24+)
5. Press ▶️ **Run**

> **Minimum SDK:** Android 7.0 (API 24)  
> **Target SDK:** Android 14 (API 34)

---

## 🗂 Project Structure

```
SlidingPuzzle/
├── app/src/main/
│   ├── java/com/puzzle/sliding/
│   │   ├── MainActivity.java        ← Main menu
│   │   ├── GameActivity.java        ← Gameplay screen
│   │   ├── LeaderboardActivity.java ← High scores
│   │   ├── GameBoardView.java       ← Custom tile board + animations
│   │   ├── PuzzleBoard.java         ← Game logic (shuffle, move, solve check)
│   │   ├── SoundManager.java        ← Programmatic sound effects
│   │   └── ScoreManager.java        ← SharedPreferences leaderboard
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml
│       │   ├── activity_game.xml
│       │   ├── activity_leaderboard.xml
│       │   ├── dialog_win.xml
│       │   └── item_score.xml
│       └── values/
│           ├── colors.xml
│           ├── strings.xml
│           └── themes.xml
```

---

## 🎯 How to Play

1. Pick a difficulty from the main menu
2. Tap any tile **adjacent to the empty space** to slide it
3. Arrange all tiles in **numerical order** (left→right, top→bottom)
4. Finish in fewer moves and less time for a **higher score!**

---

## 🏆 Scoring Formula

```
Score = Base - (Moves × penalty) - (Seconds × 2)

Base:    Easy=1000  |  Medium=3000  |  Hard=6000
Penalty: Easy=5/mv  |  Medium=8/mv  |  Hard=12/mv
```

---

## 🛠 Built With

- Java (no Kotlin)
- AndroidX AppCompat
- Material Components
- `AudioTrack` for sound (no audio files!)
- `SharedPreferences` for score persistence
- `ValueAnimator` for smooth tile animations
