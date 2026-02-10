public class Track {
    private int position = 0;
    private int trackLength = 50;
    private String carEmoji;

    public Track() {
        this.carEmoji = "\uD83D\uDE97"; // default car
    }

    public Track(String car) {
        this.carEmoji = car;
    }

    public void updatePosition(int amount) {
        position += amount;
        if (position < 0) position = 0;
        if (position > trackLength) position = trackLength;
    }

    // set position directly (for progress-based movement)
    public void setPosition(int pos) {
        position = Math.max(0, Math.min(pos, trackLength));
    }

    public void drawTrack() {
        StringBuilder sb = new StringBuilder();

        // start flag
        sb.append(Display.BOLD).append(Display.WHITE).append("\uD83C\uDFC1 ").append(Display.RESET);

        int carPos = Math.min(position, trackLength - 1);

        for (int i = 0; i < trackLength; i++) {
            if (i == carPos) {
                sb.append(carEmoji);
            } else if (i < position) {
                sb.append(Display.GREEN).append("\u2550").append(Display.RESET);
            } else {
                sb.append(Display.DIM).append("\u2500").append(Display.RESET);
            }
        }

        // finish flag
        sb.append(Display.BOLD).append(" \uD83C\uDFC1").append(Display.RESET);

        // percentage
        int pct = (int)((position / (double) trackLength) * 100);
        String pctColor = pct >= 75 ? Display.GREEN : (pct >= 40 ? Display.YELLOW : Display.CYAN);
        sb.append("  ").append(pctColor).append(pct).append("%").append(Display.RESET);

        System.out.println(sb.toString());
    }

    public int getPosition() { return position; }
    public int getTrackLength() { return trackLength; }

    public boolean isRaceFinished() {
        return position >= trackLength;
    }

    public void reset() {
        position = 0;
    }
}
