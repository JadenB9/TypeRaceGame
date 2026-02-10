import java.util.Scanner;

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

        while (!gameOver) {
            // check all end conditions before showing next word
            if (track.isRaceFinished()) {
                gameOver = true;
                break;
            }
            if (timer != null && timer.isTimeUp()) {
                gameOver = true;
                break;
            }
            // for non-time-trial modes, check if we ran out of words
            if (!mode.equals("Time Trial") && currentWordIdx >= words.length) {
                gameOver = true;
                break;
            }

            // wrap around for time trial so we never run out
            String word = words[currentWordIdx % words.length];

            drawGameScreen(word);

            String input = scanner.nextLine().trim();

            // check time again after they finish typing
            if (timer != null && timer.isTimeUp()) {
                gameOver = true;
                break;
            }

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

                // show what the correct word was
                Display.println("  \u2717 Correct answer: " + word, Display.RED);
                Display.sleep(400);
            }

            currentWordIdx++;
        }

        updateWPM();
        showEndScreen();
    }

    private void drawGameScreen(String word) {
        Display.clear();

        // track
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

        // word counter
        if (!mode.equals("Time Trial")) {
            int wordsLeft = words.length - currentWordIdx;
            System.out.println(Display.DIM + "  Words remaining: " + wordsLeft + Display.RESET);
        } else {
            System.out.println(Display.DIM + "  Words typed: " + correctWords + Display.RESET);
        }

        System.out.println();
        System.out.println("  Type: " + Display.BOLD + Display.WHITE + word + Display.RESET);
        System.out.print("  > ");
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

        // draw the final track state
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
