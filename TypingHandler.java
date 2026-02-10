import java.util.Scanner;
import java.util.ArrayList;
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

    // tracks whether each completed word was correct or not
    private ArrayList<Boolean> wordResults = new ArrayList<>();

    // how much the car moves per correct word
    private int moveForward;

    private Scanner scanner;

    // current typed buffer for live display
    private String currentTyped = "";

    public TypingHandler(Track track, String[] words, String mode, int difficulty, Scanner scanner) {
        this.track = track;
        this.words = words;
        this.mode = mode;
        this.difficulty = difficulty;
        this.scanner = scanner;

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
                currentTyped = "";
                drawGameScreen();

                String input = readWord(word);

                if (timer != null && timer.isTimeUp()) { gameOver = true; break; }

                totalAttempts++;
                boolean correct = input.equals(word);

                if (correct) {
                    correctWords++;
                    currentStreak++;
                    if (currentStreak > bestStreak) bestStreak = currentStreak;
                    updateWPM();
                    track.updatePosition(moveForward);
                } else {
                    currentStreak = 0;
                    track.updatePosition(-1);
                }

                wordResults.add(correct);
                currentWordIdx++;
            }
        } finally {
            setRawMode(false);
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
                if (timer != null && timer.isTimeUp()) {
                    return buf.toString();
                }

                if (System.in.available() > 0) {
                    int ch = System.in.read();

                    if (ch == ' ' || ch == '\n' || ch == '\r') {
                        if (buf.length() > 0) return buf.toString();
                        continue;
                    } else if (ch == 127 || ch == 8) {
                        // backspace
                        if (buf.length() > 0) {
                            buf.deleteCharAt(buf.length() - 1);
                            currentTyped = buf.toString();
                            drawGameScreen();
                        }
                    } else if (ch == 27) {
                        // eat escape sequences (arrow keys etc)
                        if (System.in.available() > 0) System.in.read();
                        if (System.in.available() > 0) System.in.read();
                    } else if (ch >= 32 && ch < 127) {
                        buf.append((char) ch);
                        currentTyped = buf.toString();
                        drawGameScreen();
                    }
                } else {
                    Thread.sleep(30);
                }
            }
        } catch (Exception e) {
            return buf.toString();
        }
    }

    // draws the word block - completed words colored, current highlighted, upcoming dim
    private void drawWordBlock() {
        int maxWidth = 65;

        // figure out a window of words to show
        // show a few completed words for context + upcoming words
        int windowStart = Math.max(0, currentWordIdx - 6);
        int totalWords = mode.equals("Time Trial") ? words.length : words.length;
        int windowEnd = Math.min(totalWords, currentWordIdx + 30);

        StringBuilder line = new StringBuilder();
        int lineLen = 0;

        System.out.println(); // gap before word block

        for (int i = windowStart; i < windowEnd; i++) {
            String w = words[i % words.length];
            // +1 for trailing space
            int wordVisLen = w.length() + 1;

            // wrap to next line if needed
            if (lineLen + wordVisLen > maxWidth && lineLen > 0) {
                System.out.println("    " + line.toString().stripTrailing());
                line = new StringBuilder();
                lineLen = 0;
            }

            if (i < currentWordIdx) {
                // completed word
                boolean wasCorrect = i < wordResults.size() && wordResults.get(i);
                if (wasCorrect) {
                    line.append(Display.GREEN + Display.DIM + w + Display.RESET + " ");
                } else {
                    line.append(Display.RED + Display.DIM + w + Display.RESET + " ");
                }
            } else if (i == currentWordIdx) {
                // current word - show typed chars with coloring, rest underlined
                line.append(buildCurrentWord(w, currentTyped) + " ");
            } else {
                // upcoming words
                line.append(Display.DIM + w + Display.RESET + " ");
            }

            lineLen += wordVisLen;
        }

        // print remaining line
        if (lineLen > 0) {
            System.out.println("    " + line.toString().stripTrailing());
        }
    }

    // build the current word display with per-character coloring
    private String buildCurrentWord(String target, String typed) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < target.length(); i++) {
            if (i < typed.length()) {
                // already typed this char
                if (typed.charAt(i) == target.charAt(i)) {
                    sb.append(Display.GREEN + Display.BOLD + target.charAt(i) + Display.RESET);
                } else {
                    sb.append(Display.RED + Display.BOLD + Display.UNDERLINE + typed.charAt(i) + Display.RESET);
                }
            } else {
                // not yet typed - show underlined
                sb.append(Display.BOLD + Display.UNDERLINE + Display.WHITE + target.charAt(i) + Display.RESET);
            }
        }

        // if they typed extra chars beyond target length
        if (typed.length() > target.length()) {
            for (int i = target.length(); i < typed.length(); i++) {
                sb.append(Display.RED + Display.BOLD + typed.charAt(i) + Display.RESET);
            }
        }

        return sb.toString();
    }

    private void setRawMode(boolean raw) {
        String[] cmd = {"/bin/sh", "-c",
            raw ? "stty -icanon -echo min 1 < /dev/tty"
                 : "stty sane < /dev/tty"};
        try {
            Runtime.getRuntime().exec(cmd).waitFor();
        } catch (Exception e) {}
    }

    private void drawGameScreen() {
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

        // word block instead of single word
        drawWordBlock();

        System.out.println();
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
