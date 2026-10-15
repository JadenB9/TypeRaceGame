# TypeRace

A terminal typing game I wrote in Java. Words scroll past monkeytype-style,
you type them, and every correct word pushes your car further down the
track. Wrong words push it back.

## Running it

Needs Java 11+ and a terminal that understands ANSI colors and emoji.
It uses `stty` to switch the terminal into raw mode so it can color each
character as you type it, so it runs on macOS and Linux, not Windows
(unless you're in WSL).

```bash
./run.sh          # javac *.java && java CarGame
```

## How it plays

```
  🏁 ══════════════════🚗────────────────────────────── 🏁  36%

  WPM: 52  |  Accuracy: 88%  |  Streak: 4  |  Time: 15s

    quick brown fox jumps over the lazy dog ...
```

1. Pick a game mode, difficulty, and car from the menu
2. After the 3-2-1 countdown, a block of words appears with the current one
   underlined
3. Type the word; characters go green or red as you type, and space or
   Enter submits it (backspace works)
4. Correct words move your car forward, wrong ones push it back and the
   word is marked red in the block
5. Race ends at the finish line or when time runs out, then you get a
   results card and a leaderboard check

Modes: **Sprint** (25 words), **Marathon** (50 words), **Time Trial**
(60 seconds, as many as you can), **Practice** (no timer, no leaderboard).

Difficulties: **Easy** (150 three-letter words), **Medium** (339 five-letter
words), **Hard** (105 long words like `infrastructure`).

Six cars to pick from, including a plain `>>` for terminals that don't
render emoji. The top 10 scores go in `scores.txt` next to the class
files, with name, WPM, accuracy, mode, difficulty and date.

## Files

| File                 | What it does                                   |
| -------------------- | ---------------------------------------------- |
| `CarGame.java`       | Main menu, mode/difficulty/car selection       |
| `TypingHandler.java` | Game loop, raw-mode input, live word block     |
| `Track.java`         | Draws the race track and car position          |
| `GameTimer.java`     | Background thread counting seconds             |
| `WordBank.java`      | The three word lists                           |
| `Leaderboard.java`   | Reads/writes `scores.txt`                      |
| `Display.java`       | ANSI colors, title art, boxes, countdown       |

The GitHub Actions workflow just compiles everything with `-Xlint:all
-Werror` so a broken build shows up early.
