public class CarGame {
    public static void main(String[] args) {
        Track track = new Track();
        TypingHandler typingHandler = new TypingHandler(track);
        Timer timer = new Timer(typingHandler);

        track.drawTrack();
        timer.start();
        typingHandler.startTyping();  // Start accepting user input
    }
}

