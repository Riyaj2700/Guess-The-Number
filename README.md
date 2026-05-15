# 🎯 Guess the Number Game

A fun, colorful number guessing game built with **Java Swing**.

## How It Works
1. Pick a difficulty (Easy / Medium / Hard)
2. The computer picks a secret number
3. You guess — it tells you "Too High" or "Too Low"
4. Keep guessing until you get it right (or run out of attempts!)

## Scoring
| Attempts | Points |
|----------|--------|
| 1–3      | 🌟 100 |
| 4–6      | ⭐ 70  |
| 7–10     | ✨ 50  |

## Features
- 3 difficulty levels (Easy, Medium, Hard)
- Score tracking across rounds
- Timer, progress bar, hint system
- Sound effects, shake animations
- High scores saved to file
- Colorful Funbrain-inspired UI

## Technologies
- Java (JDK 8+)
- Java Swing (GUI)
- File I/O (high scores)

## How to Run
```
javac *.java
java GuessTheNumber
```

## File Structure
- `GuessTheNumber.java` — Main class (entry point)
- `GamePanel.java` — All UI screens and game logic
- `ScoreManager.java` — High score save/load
