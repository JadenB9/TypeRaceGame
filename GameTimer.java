// runs on a background thread to track elapsed time
public class GameTimer extends Thread {
    private volatile int elapsedSeconds = 0;
    private volatile boolean running = true;
    private int timeLimit; // 0 means no limit
    private Track track;

    public GameTimer(Track track) {
        this(track, 0);
    }

    public GameTimer(Track track, int timeLimit) {
        this.track = track;
        this.timeLimit = timeLimit;
        setDaemon(true); // dies when main thread ends
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public boolean isTimeUp() {
        return timeLimit > 0 && elapsedSeconds >= timeLimit;
    }

    public int getTimeRemaining() {
        if (timeLimit <= 0) return -1;
        return Math.max(0, timeLimit - elapsedSeconds);
    }

    public void stopTimer() {
        running = false;
        this.interrupt();
    }

    @Override
    public void run() {
        while (running && !track.isRaceFinished()) {
            if (timeLimit > 0 && elapsedSeconds >= timeLimit) break;
            try {
                Thread.sleep(1000);
                // check again after sleep to avoid counting an extra second
                if (running && !track.isRaceFinished()) {
                    elapsedSeconds++;
                }
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
