import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Leaderboard {
    private static final String SCORES_FILE = "scores.txt";
    private static final int MAX_ENTRIES = 10;

    // check if score qualifies and save it
    public static void checkAndSave(TypingHandler handler, Scanner scanner) {
        List<String[]> scores = loadScores();
        int wpm = handler.getWPM();

        boolean qualifies = scores.size() < MAX_ENTRIES;
        if (!qualifies && scores.size() > 0) {
            try {
                int lowestWpm = Integer.parseInt(scores.get(scores.size() - 1)[1]);
                if (wpm > lowestWpm) qualifies = true;
            } catch (NumberFormatException e) {
                qualifies = true; // corrupted file, just let them save
            }
        }

        if (qualifies && wpm > 0) {
            System.out.println();
            Display.println("  \uD83C\uDF89 NEW HIGH SCORE! \uD83C\uDF89", Display.BOLD + Display.YELLOW);
            System.out.print("  Enter your name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Anonymous";
            if (name.length() > 15) name = name.substring(0, 15);
            name = name.replace("|", " "); // | separates fields in scores.txt

            String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("MM/dd/yy"));

            String[] entry = {
                name,
                String.valueOf(wpm),
                String.valueOf(handler.getAccuracy()),
                handler.getMode(),
                WordBank.getDifficultyName(handler.getDifficulty()),
                timestamp
            };

            scores.add(entry);
            scores.sort((a, b) -> {
                try {
                    return Integer.parseInt(b[1]) - Integer.parseInt(a[1]);
                } catch (NumberFormatException e) { return 0; }
            });

            while (scores.size() > MAX_ENTRIES) {
                scores.remove(scores.size() - 1);
            }

            saveScores(scores);
            Display.println("  Score saved!", Display.GREEN);
        }
    }

    public static void display() {
        Display.clear();
        System.out.println();
        Display.println("  \uD83C\uDFC6  LEADERBOARD  \uD83C\uDFC6", Display.BOLD + Display.YELLOW);
        System.out.println();

        List<String[]> scores = loadScores();

        if (scores.isEmpty()) {
            System.out.println("  No scores yet. Go play a race!");
            return;
        }

        // header
        System.out.println("  " + Display.BOLD +
            Display.padRight("Rank", 6) +
            Display.padRight("Name", 16) +
            Display.padRight("WPM", 8) +
            Display.padRight("Acc", 8) +
            Display.padRight("Mode", 13) +
            Display.padRight("Diff", 10) +
            "Date" + Display.RESET);
        System.out.println("  " + Display.repeat("-", 69));

        for (int i = 0; i < scores.size(); i++) {
            String[] s = scores.get(i);
            String rank = (i + 1) + ".";

            // gold for 1st, cyan for 2-3, default for rest
            String color = Display.RESET;
            if (i == 0) color = Display.YELLOW;
            else if (i < 3) color = Display.CYAN;

            System.out.println("  " + color +
                Display.padRight(rank, 6) +
                Display.padRight(s[0], 16) +
                Display.padRight(s[1], 8) +
                Display.padRight(s[2] + "%", 8) +
                Display.padRight(s.length > 3 ? s[3] : "", 13) +
                Display.padRight(s.length > 4 ? s[4] : "", 10) +
                (s.length > 5 ? s[5] : "") +
                Display.RESET);
        }
    }

    private static List<String[]> loadScores() {
        List<String[]> scores = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(SCORES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 2) scores.add(parts);
            }
        } catch (IOException e) {
            // file doesn't exist yet, no big deal
        }
        return scores;
    }

    private static void saveScores(List<String[]> scores) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SCORES_FILE))) {
            for (String[] s : scores) {
                writer.println(String.join("|", s));
            }
        } catch (IOException e) {
            System.out.println("  Couldn't save scores: " + e.getMessage());
        }
    }
}
