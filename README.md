# Hangman (Java)

A classic Hangman game written in Java, playable in the **terminal** or in a **Swing window**. Both versions share the same game logic, word list and high scores.

## Features

- Two interfaces: command line and graphical (Java Swing)
- Word categories: Animals, Countries and Tunisia
- Hangman drawn step by step (ASCII art in the terminal, Java 2D in the window)
- 6 mistakes allowed per round
- High scores saved between games, with a Top 5 ranking
- Custom words through a simple text file

## Requirements

Java JDK 8 or later.

## How to run

Run these commands from the project folder.

**Window version**


javac -d classes *.java
java -cp classes HangmanWindow
```

**Terminal version**


javac -d classes *.java
java -cp classes Main


On Windows, you can also double-click `run_window.bat` (window) or `run.bat` (terminal).

## Scoring

Only won rounds earn points:

```
score = (6 - mistakes) × 10 + word length × 5
```

## Adding your own words

Add lines to `words.txt` in the format `Category:WORD`:

```
Animals:TIGER
Sports:FOOTBALL
```

New categories appear automatically. Lines starting with `#` are ignored. If the file is missing or has no valid words, a small built-in list is used.

## Project structure

| File | Role |
|---|---|
| `HangmanGame.java` | Game logic for one round |
| `HangmanWindow.java` | Swing interface |
| `Main.java` | Terminal interface |
| `WordBank.java` | Loads words and picks a random one |
| `ScoreBoard.java` | Loads, sorts and saves high scores |
| `words.txt` | Word list |
| `scores.txt` | Saved high scores |

