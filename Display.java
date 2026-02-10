// handles terminal colors and screen control
public class Display {

    // color codes
    public static final String RESET = "\033[0m";
    public static final String RED = "\033[31m";
    public static final String GREEN = "\033[32m";
    public static final String YELLOW = "\033[33m";
    public static final String BLUE = "\033[34m";
    public static final String MAGENTA = "\033[35m";
    public static final String CYAN = "\033[36m";
    public static final String WHITE = "\033[37m";
    public static final String BOLD = "\033[1m";
    public static final String DIM = "\033[2m";
    public static final String UNDERLINE = "\033[4m";

    public static void clear() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void println(String text, String color) {
        System.out.println(color + text + RESET);
    }

    public static void print(String text, String color) {
        System.out.print(color + text + RESET);
    }

    // 3-2-1-GO countdown before race starts
    public static void countdown() {
        String[] nums = {"3", "2", "1"};
        String[] colors = {RED, YELLOW, GREEN};

        for (int i = 0; i < 3; i++) {
            clear();
            System.out.println("\n\n\n");
            println("              " + nums[i] + "...", BOLD + colors[i]);
            sleep(800);
        }
        clear();
        System.out.println("\n\n\n");
        println("              GO!", BOLD + GREEN);
        sleep(500);
        clear();
    }

    public static void sleep(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    public static String titleArt() {
        return BOLD + CYAN +
            "\n" +
            "  ___________                  __________                      \n" +
            "  \\__    ___/__.__. ______   ___\\______   \\_____    ____  ____  \n" +
            "    |    | <   |  |\\____ \\_/ __ \\|       _/\\__  \\ _/ ___\\/ __ \\ \n" +
            "    |    |  \\___  ||  |_> >  ___/|    |   \\ / __ \\\\  \\__\\  ___/ \n" +
            "    |____|  / ____||   __/ \\___  >____|_  /(____  /\\___  >___  >\n" +
            "            \\/     |__|        \\/       \\/      \\/     \\/    \\/ \n" +
            RESET;
    }

    // draw a box around lines of text
    public static void printBox(String[] lines) {
        int maxLen = 0;
        for (String line : lines) {
            int len = stripAnsi(line).length();
            if (len > maxLen) maxLen = len;
        }

        String top = "  +" + repeat("-", maxLen + 2) + "+";
        System.out.println(top);

        for (String line : lines) {
            int pad = maxLen - stripAnsi(line).length();
            System.out.println("  | " + line + repeat(" ", pad) + " |");
        }

        System.out.println(top);
    }

    // strip ANSI codes so we can calculate visible length
    public static String stripAnsi(String s) {
        return s.replaceAll("\033\\[[;\\d]*m", "");
    }

    // repeat a string n times (works on older java too)
    public static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    // right-pad a string to a given width
    public static String padRight(String s, int width) {
        int visible = stripAnsi(s).length();
        if (visible >= width) return s;
        return s + repeat(" ", width - visible);
    }
}
