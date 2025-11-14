public class Timer extends Thread {
    private static int elapsedSeconds = 0;
    private final TypingHandler typingHandler;

    public Timer(TypingHandler typingHandler) {
        this.typingHandler = typingHandler;
    }

    public static int getElapsedSeconds() {
        return elapsedSeconds;
    }

    @Override
    public void run() {
        while (!typingHandler.getTrack().isRaceFinished() && elapsedSeconds < 300) {
            try {
                Thread.sleep(1000);
                elapsedSeconds++;

                // Move to the WPM line, clear it, and update WPM
                System.out.print("\033[F\033[2K"); // Move cursor up one line and clear
                System.out.println("WPM: " + typingHandler.getWPM());
                
            } catch (InterruptedException e) {
                System.out.println("Timer interrupted");
            }
        }
        System.out.println("\nRace finished!");
    }
}

