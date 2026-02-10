import java.util.Scanner;
import java.io.IOException;

public class TypingHandler {
    private Track track;
    private GameTimer timer;
    private String[] words;
    private int currentWordIdx = 0;
    private int correctWords = 0;
    private int totalAttempts = 0;
    private int currentStreak = 0;
    private int bestStreak = 0;
    private int wpm = 0;
    private String mode;
    private int difficulty;
    private boolean gameOver = false;

    // how much the car moves per correct word
    private int moveForward;

    private Scanner scanner;

    public TypingHandler(Track track, String[] words, String mode, int difficulty, Scanner scanner) {
        this.track = track;
        this.words = words;
        this.mode = mode;
        this.difficulty = difficulty;
        this.scanner = scanner;

        // calibrate movement so track fills when all words are typed
        if (mode.equals("Sprint") || mode.equals("Practice")) {
            moveForward = 2;
        } else {
            moveForward = 1;
        }
    }

    public void setTimer(GameTimer timer) {
        this.timer = timer;
    }

    public void startTyping() {
        setRawMode(true);

        try {
            while (!gameOver) {
                if (track.isRaceFinished()) { gameOver = true; break; }
                if (timer != null && timer.isTimeUp()) { gameOver = true; break; }
                if (!mode.equals("Time Trial") && currentWordIdx >= words.length) {
                    gameOver = true; break;
                }

                String word = words[currentWordIdx % words.length];
                drawGameScreen(word);

                String input = readWord(word);

                // check time after input
                if (timer != null && timer.isTimeUp()) { gameOver = true; break; }

                totalAttempts++;

                if (input.equals(word)) {
                    correctWords++;
                    currentStreak++;
                    if (currentStreak > bestStreak) bestStreak = currentStreak;
                    updateWPM();
                    track.updatePosition(moveForward);
                } else {
                    currentStreak = 0;
                    track.updatePosition(-1);
                    System.out.println();
                    Display.println("  \u2717 Correct answer: " + word, Display.RED);
                    Display.sleep(400);
                }

                currentWordIdx++;
            }
        } finally {
            setRawMode(false);
            // flush leftover input so it doesn't leak into menus
            try {
                while (System.in.available() > 0) System.in.read();
            } catch (IOException e) {}
        }

        updateWPM();
        showEndScreen();
    }

    // read a word char by char - space or enter submits
    private String readWord(String target) {
        StringBuilder buf = new StringBuilder();

        try {
            while (true) {
                // time trial: end when time runs out
                if (timer != null && timer.isTimeUp()) {
                    return buf.toString();
                }

                if (System.in.available() > 0) {
                    int ch = System.in.read();

                    if (ch == ' ' || ch == '\n' || ch == '\r') {
                        // submit word on space or enter
                        if (buf.length() > 0) return buf.toString();
                        continue;
                    } else if (ch == 127 || ch == 8) {
                        // backspace
                        if (buf.length() > 0) {
                            buf.deleteCharAt(buf.length() - 1);
                            redrawInput(buf.toString(), target);
                        }
                    } else if (ch == 27) {
                        // escape sequence (arrow keys etc) - eat it
                        if (System.in.available() > 0) System.in.read();
                        if (System.in.available() > 0) System.in.read();
                    } else if (ch >= 32 && ch < 127) {
                        // normal printable character
                        buf.append((char) ch);
                        redrawInput(buf.toString(), target);
                    }
                } else {
                    Thread.sleep(30);
                }
            }
        } catch (Exception e) {
            return buf.toString();
        }
    }

    // redraw the input line with green/red character coloring
    private void redrawInput(String typed, String target) {
        System.out.print("\r  > ");
        for (int i = 0; i < typed.length(); i++) {
            char c = typed.charAt(i);
            if (i < target.length() && c == target.charAt(i)) {
                System.out.print(Display.GREEN + c + Display.RESET);
            } else {
                System.out.print(Display.RED + c + Display.RESET);
            }
        }
        System.out.print("\033[K"); // clear rest of line
        System.out.flush();
    }

    // switch terminal between raw mode and normal mode
    private void setRawMode(boolean raw) {
        String[] cmd = {"/bin/sh", "-c",
            raw ? "stty -icanon -echo min 1 < /dev/tty"
                 : "stty sane < /dev/tty"};
        try {
            Runtime.getRuntime().exec(cmd).waitFor();
        } catch (Exception e) {}
    }

    private void drawGameScreen(String word) {
        Display.clear();

        track.drawTrack();
        System.out.println();

        // stats line
        String timeStr;
        if (timer != null && timer.getTimeRemaining() >= 0) {
            int rem = timer.getTimeRemaining();
            String timeColor = rem <= 10 ? Display.RED : Display.RESET;
            timeStr = timeColor + "Time: " + rem + "s left" + Display.RESET;
        } else {
            int elapsed = timer != null ? timer.getElapsedSeconds() : 0;
            timeStr = "Time: " + elapsed + "s";
        }

        int accuracy = totalAttempts > 0 ? (correctWords * 100 / totalAttempts) : 100;
        String accColor = accuracy >= 90 ? Display.GREEN : (accuracy >= 70 ? Display.YELLOW : Display.RED);

        System.out.println(
            Display.DIM + "  WPM: " + Display.RESET + Display.BOLD + Display.CYAN + wpm + Display.RESET +
            Display.DIM + "  |  Accuracy: " + Display.RESET + Display.BOLD + accColor + accuracy + "%" + Display.RESET +
            Display.DIM + "  |  Streak: " + Display.RESET + Display.BOLD + Display.YELLOW + currentStreak + Display.RESET +
            Display.DIM + "  |  " + Display.RESET + timeStr
        );

        if (!mode.equals("Time Trial")) {
            int wordsLeft = words.length - currentWordIdx;
            System.out.println(Display.DIM + "  Words remaining: " + wordsLeft + Display.RESET);
        } else {
            System.out.println(Display.DIM + "  Words typed: " + correctWords + Display.RESET);
        }

        System.out.println();
        System.out.println("  Type: " + Display.BOLD + Display.WHITE + word + Display.RESET);
        System.out.print("  > ");
        System.out.flush();
    }

    private void updateWPM() {
        int elapsed = timer != null ? timer.getElapsedSeconds() : 1;
        if (elapsed <= 0) elapsed = 1;
        wpm = (correctWords * 60) / elapsed;
    }

    private void showEndScreen() {
        Display.clear();
        int accuracy = totalAttempts > 0 ? (correctWords * 100 / totalAttempts) : 0;
        int elapsed = timer != null ? timer.getElapsedSeconds() : 0;

        System.out.println();

        if (track.isRaceFinished()) {
            Display.println("  \uD83C\uDFC6  RACE COMPLETE!  \uD83C\uDFC6", Display.BOLD + Display.GREEN);
        } else if (timer != null && timer.isTimeUp()) {
            Display.println("  \u23F1  TIME'S UP!  \u23F1", Display.BOLD + Display.YELLOW);
        } else {
            Display.println("  \uD83C\uDFC1  RACE OVER  \uD83C\uDFC1", Display.BOLD + Display.CYAN);
        }

        System.out.println();
        track.drawTrack();
        System.out.println();

        String accColor = accuracy >= 90 ? Display.GREEN : (accuracy >= 70 ? Display.YELLOW : Display.RED);

        String[] stats = {
            Display.BOLD + "        Race Results        " + Display.RESET,
            "",
            "  WPM:          " + Display.CYAN + Display.BOLD + wpm + Display.RESET,
            "  Accuracy:     " + accColor + Display.BOLD + accuracy + "%" + Display.RESET,
            "  Words:        " + correctWords + "/" + totalAttempts,
            "  Time:         " + elapsed + "s",
            "  Best Streak:  " + Display.YELLOW + bestStreak + Display.RESET,
            "  Mode:         " + mode,
            "  Difficulty:   " + WordBank.getDifficultyName(difficulty),
        };
        Display.printBox(stats);
    }

    // getters for leaderboard
    public int getWPM() { return wpm; }
    public int getAccuracy() {
        return totalAttempts > 0 ? (correctWords * 100 / totalAttempts) : 0;
    }
    public int getCorrectWords() { return correctWords; }
    public int getBestStreak() { return bestStreak; }
    public Track getTrack() { return track; }
    public String getMode() { return mode; }
    public int getDifficulty() { return difficulty; }
}
