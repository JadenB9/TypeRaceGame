import java.util.Scanner;

public class CarGame {
    private static Scanner scanner = new Scanner(System.in);

    // car options
    private static final String[] cars = {"\uD83D\uDE97", "\uD83C\uDFCE\uFE0F", "\uD83D\uDE95", "\uD83D\uDE99", "\uD83C\uDFCD\uFE0F", ">>"};
    private static final String[] carNames = {"Sedan", "Race Car", "Taxi", "SUV", "Motorcycle", "Text Mode"};

    public static void main(String[] args) {
        showTitleScreen();

        boolean running = true;
        while (running) {
            int choice = showMainMenu();
            switch (choice) {
                case 1:
                    playGame();
                    break;
                case 2:
                    Leaderboard.display();
                    System.out.println();
                    System.out.print("  Press Enter to go back...");
                    scanner.nextLine();
                    break;
                case 3:
                    showHowToPlay();
                    break;
                case 4:
                    running = false;
                    Display.clear();
                    Display.println("\n  Thanks for playing! \uD83C\uDFC1\n", Display.BOLD + Display.CYAN);
                    break;
            }
        }
    }

    private static void showTitleScreen() {
        Display.clear();
        System.out.println(Display.titleArt());
        System.out.println();
        Display.println("      Type fast. Drive faster.", Display.DIM);
        System.out.println();
        System.out.print("  Press Enter to start...");
        scanner.nextLine();
    }

    private static int showMainMenu() {
        Display.clear();
        System.out.println(Display.titleArt());
        System.out.println();
        Display.println("  [1] \uD83C\uDFCE\uFE0F  Play", Display.BOLD + Display.GREEN);
        Display.println("  [2] \uD83C\uDFC6  Leaderboard", Display.BOLD + Display.YELLOW);
        Display.println("  [3] \u2753  How to Play", Display.BOLD + Display.CYAN);
        Display.println("  [4] \uD83D\uDEAA  Quit", Display.BOLD + Display.RED);
        System.out.println();
        System.out.print("  Choose: ");
        return getIntInput(1, 4);
    }

    private static void playGame() {
        // === Mode Selection ===
        Display.clear();
        System.out.println();
        Display.println("  Select Game Mode:", Display.BOLD + Display.CYAN);
        System.out.println();
        System.out.println("  " + Display.BOLD + "[1]" + Display.RESET + " Sprint      " + Display.DIM + "- 25 words, race to the finish" + Display.RESET);
        System.out.println("  " + Display.BOLD + "[2]" + Display.RESET + " Marathon    " + Display.DIM + "- 50 words, the long haul" + Display.RESET);
        System.out.println("  " + Display.BOLD + "[3]" + Display.RESET + " Time Trial  " + Display.DIM + "- 60 seconds, type as fast as you can" + Display.RESET);
        System.out.println("  " + Display.BOLD + "[4]" + Display.RESET + " Practice    " + Display.DIM + "- No pressure, just type" + Display.RESET);
        System.out.println();
        System.out.print("  Choose: ");
        int modeChoice = getIntInput(1, 4);

        String mode;
        int wordCount;
        int timeLimit = 0;

        switch (modeChoice) {
            case 1: mode = "Sprint";     wordCount = 25;  break;
            case 2: mode = "Marathon";   wordCount = 50;  break;
            case 3: mode = "Time Trial"; wordCount = 200; timeLimit = 60; break;
            case 4: mode = "Practice";   wordCount = 100; break;
            default: mode = "Sprint";    wordCount = 25;
        }

        // === Difficulty Selection ===
        Display.clear();
        System.out.println();
        Display.println("  Select Difficulty:", Display.BOLD + Display.CYAN);
        System.out.println();
        Display.println("  [1] Easy   " + Display.DIM + "- Short common words" + Display.RESET, Display.GREEN);
        Display.println("  [2] Medium " + Display.DIM + "- Longer vocabulary" + Display.RESET, Display.YELLOW);
        Display.println("  [3] Hard   " + Display.DIM + "- Complex words" + Display.RESET, Display.RED);
        System.out.println();
        System.out.print("  Choose: ");
        int difficulty = getIntInput(1, 3);

        // === Car Selection ===
        Display.clear();
        System.out.println();
        Display.println("  Pick Your Ride:", Display.BOLD + Display.CYAN);
        System.out.println();
        for (int i = 0; i < cars.length; i++) {
            System.out.println("  [" + (i + 1) + "] " + cars[i] + "  " + carNames[i]);
        }
        System.out.println();
        System.out.print("  Choose: ");
        int carIdx = getIntInput(1, cars.length) - 1;
        String selectedCar = cars[carIdx];

        // === Setup and GO ===
        Track track = new Track(selectedCar);
        String[] words = WordBank.getWords(difficulty, wordCount);
        TypingHandler handler = new TypingHandler(track, words, mode, difficulty, scanner);
        GameTimer timer = new GameTimer(track, timeLimit);
        handler.setTimer(timer);

        Display.countdown();

        timer.start();
        handler.startTyping();
        timer.stopTimer();

        // leaderboard (not for practice mode)
        if (!mode.equals("Practice") && handler.getWPM() > 0) {
            Leaderboard.checkAndSave(handler, scanner);
        }

        // play again?
        System.out.println();
        System.out.print("  Play again? (y/n): ");
        String again = scanner.nextLine().trim().toLowerCase();
        if (again.equals("y") || again.equals("yes")) {
            playGame();
        }
    }

    private static void showHowToPlay() {
        Display.clear();
        System.out.println();
        Display.println("  HOW TO PLAY", Display.BOLD + Display.CYAN);
        System.out.println();
        System.out.println("  1. Choose a game mode, difficulty, and car");
        System.out.println("  2. Words appear on screen one at a time");
        System.out.println("  3. Type each word exactly as shown and press Enter");
        System.out.println("  4. Correct words move your car forward");
        System.out.println("  5. Mistakes push your car backward");
        System.out.println("  6. Race to reach the finish line!");
        System.out.println();
        Display.println("  Game Modes:", Display.BOLD);
        System.out.println("    Sprint      - Type 25 words to finish the race");
        System.out.println("    Marathon    - Type 50 words in a longer race");
        System.out.println("    Time Trial  - Type as many as you can in 60 seconds");
        System.out.println("    Practice    - No time limit, just work on speed");
        System.out.println();
        Display.println("  Difficulty Levels:", Display.BOLD);
        System.out.println("    Easy   - Short 3-letter words (the, cat, run)");
        System.out.println("    Medium - Longer words (about, dream, force)");
        System.out.println("    Hard   - Complex vocabulary (extraordinary, infrastructure)");
        System.out.println();
        Display.println("  Tips:", Display.BOLD + Display.YELLOW);
        System.out.println("    - Accuracy matters! Wrong answers push you back");
        System.out.println("    - Build streaks for bragging rights");
        System.out.println("    - Your WPM updates after each correct word");
        System.out.println("    - Top 10 scores are saved to the leaderboard");
        System.out.println();
        System.out.print("  Press Enter to go back...");
        scanner.nextLine();
    }

    private static int getIntInput(int min, int max) {
        while (true) {
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
            } catch (NumberFormatException e) {
                // bad input, try again
            }
            System.out.print("  Pick " + min + "-" + max + ": ");
        }
    }
}
