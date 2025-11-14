import java.util.Scanner;
public class TypingHandler {
    private final Track track;
    private int wordsTypedCorrectly = 0;
    private final String[] scriptWords = "The entire Bee Movie script here...".split(" ");
    private int currentWordIndex = 0;
    private int wpm = 0;

    public TypingHandler(Track track) {
        this.track = track;
    }

    public void startTyping() {
        Scanner scanner = new Scanner(System.in);

        // Display the car and prompt at the top and keep them there
        displayCarAndPrompt();

        while (!track.isRaceFinished() && currentWordIndex < scriptWords.length) {
            String currentWord = scriptWords[currentWordIndex];

            // Display the prompt on the top line
            System.out.print("\033[F\033[J"); // Clear the line below the car
            System.out.print("Type this: " + currentWord + "\n"); // Display word prompt
            
            System.out.print("You: ");
            String userInput = scanner.nextLine();

            if (userInput.equals(currentWord)) {
                wordsTypedCorrectly++;
                currentWordIndex++;
                updateSpeed();
                track.updatePosition(calculateSpeed());
            } else {
                System.out.println("Incorrect, try again!");
                track.updatePosition(-1);
            }

            track.drawTrack(); // Display the updated track with car position
        }

        if (currentWordIndex >= scriptWords.length) {
            System.out.println("You've completed the script!");
        }
    }

    private void displayCarAndPrompt() {
        System.out.println("\033[H\033[J"); // Clear entire screen
        System.out.println("Car Race Game!");
        track.drawTrack(); // Display track at the top of the screen
    }

    public int calculateSpeed() {
        return wpm / 10; // Scale speed by WPM
    }

    public void updateSpeed() {
        wpm = (wordsTypedCorrectly * 60) / Timer.getElapsedSeconds();
    }

    public int getWPM() {
        return wpm;
    }

    public Track getTrack() {
        return track;
    }
}

