# TypeRace

A terminal-based typing racing game built in Java. Type words accurately and quickly to race your car across the finish line.

## Features

- **4 Game Modes**
  - Sprint - Type 25 words, race to the finish
  - Marathon - 50 words for a longer challenge
  - Time Trial - 60 seconds, type as many words as you can
  - Practice - No timer, just improve your typing

- **3 Difficulty Levels**
  - Easy - Short common words (150+ word pool)
  - Medium - Longer vocabulary (300+ word pool)
  - Hard - Complex words (100+ word pool)

- **Live Stats** - WPM, accuracy %, streak counter, and timer all update in real-time
- **Visual Track** - Watch your car race across a colored track with progress percentage
- **Car Selection** - Pick from 6 different cars (including a text-mode fallback)
- **Leaderboard** - Top 10 high scores saved locally with name, WPM, accuracy, mode, and difficulty
- **Color UI** - ANSI-colored terminal interface with countdown animation
- **Replay** - Jump right back into another race when you finish

## Requirements

- Java 8 or higher
- Terminal with ANSI escape code support (most modern terminals)
- Unicode support for emoji rendering

## Quick Start

Compile and run:
```bash
chmod +x run.sh
./run.sh
```

Or manually:
```bash
javac *.java
java CarGame
```

## Gameplay

```
  🏁 ══════════════════🚗────────────────────────────── 🏁  36%

  WPM: 52  |  Accuracy: 88%  |  Streak: 4  |  Time: 15s

  Type: elephant
  >
```

1. Pick a game mode, difficulty, and car from the menu
2. After the 3-2-1 countdown, words appear one at a time
3. Type each word exactly and press Enter
4. Correct answers move your car forward
5. Wrong answers push you back and show the correct word
6. Race ends when you reach the finish line or time runs out

## Project Structure

| File | Purpose |
|------|---------|
| `CarGame.java` | Main menu and game orchestration |
| `TypingHandler.java` | Core game loop, input processing, stats |
| `Track.java` | Visual race track rendering |
| `GameTimer.java` | Background timer thread |
| `WordBank.java` | Word lists for all difficulty levels |
| `Leaderboard.java` | High score persistence |
| `Display.java` | ANSI colors and terminal utilities |

## Controls

- Type words and press **Enter** to submit
- Number keys to navigate menus
- **y/n** after a race to play again
