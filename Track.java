public class Track {
    private int position = 0; // Initial position of the car
    private final int trackLength = 50; // Length of the track (number of characters)

    // Method to update the car's position based on speed
    public void updatePosition(int speed) {
        position += speed;
        if (position < 0) position = 0; // Ensure position doesn't go negative
        if (position > trackLength) position = trackLength; // Ensure position doesn't exceed track length
    }

    // Method to draw the track with the car's current position
    public void drawTrack() {
        StringBuilder trackLine = new StringBuilder();
        // Create the track with '.' representing the track and '🚗' for the car's position
        for (int i = 0; i < trackLength; i++) {
            if (i == position) {
                trackLine.append("🚗"); // Place the car at its current position
            } else {
                trackLine.append("•"); // Track dots
            }
        }
        System.out.println(trackLine.toString()); // Print the track line
    }

    // Method to get the car's current position
    public int getPosition() {
        return position;
    }

    // Method to check if the race is finished
    public boolean isRaceFinished() {
        return position >= trackLength; // Race ends when car reaches the end of the track
    }
}

