import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;

public class WordBank {

    public static final int EASY = 1;
    public static final int MEDIUM = 2;
    public static final int HARD = 3;

    private static final String[] easyWords = {
        "the", "and", "for", "are", "but", "not", "you", "all", "can", "had",
        "her", "was", "one", "our", "out", "day", "get", "has", "him", "his",
        "how", "its", "may", "new", "now", "old", "see", "two", "way", "who",
        "boy", "did", "dog", "cat", "run", "big", "hot", "red", "let", "say",
        "she", "too", "use", "dad", "mom", "sun", "top", "bed", "box", "cut",
        "eat", "far", "fun", "got", "hit", "job", "key", "lot", "man", "oil",
        "pay", "put", "ran", "sat", "set", "ten", "try", "ask", "age", "air",
        "arm", "art", "bag", "bat", "bit", "bus", "buy", "car", "cup", "dry",
        "ear", "end", "eye", "fan", "few", "fit", "fix", "fly", "gas", "hat",
        "ice", "jar", "joy", "kid", "lap", "leg", "lip", "log", "low", "map",
        "mix", "mud", "net", "nut", "odd", "own", "pan", "pen", "pet", "pie",
        "pin", "pop", "pot", "raw", "rib", "rod", "row", "rub", "rug", "sad",
        "sea", "sir", "sit", "six", "ski", "sky", "sob", "sum", "tab", "tag",
        "tan", "tap", "tie", "tin", "tip", "toe", "ton", "toy", "tub", "van",
        "war", "wax", "web", "wet", "wig", "win", "won", "yam", "zap", "zip"
    };

    private static final String[] mediumWords = {
        "about", "above", "after", "again", "begin", "being", "below", "bring",
        "build", "carry", "catch", "chain", "chair", "cheap", "check", "child",
        "claim", "class", "clean", "clear", "climb", "clock", "close", "cloud",
        "coach", "color", "could", "count", "court", "cover", "cross", "crowd",
        "dance", "death", "doubt", "dozen", "draft", "drama", "drawn", "dream",
        "dress", "drink", "drive", "earth", "eight", "enjoy", "enter", "equal",
        "error", "event", "every", "extra", "faith", "false", "favor", "field",
        "fight", "final", "first", "fixed", "flame", "flash", "floor", "focus",
        "force", "found", "frame", "fresh", "front", "fruit", "given", "glass",
        "going", "grain", "grand", "grant", "grass", "great", "green", "group",
        "grown", "guard", "guess", "guide", "happy", "heart", "heavy", "horse",
        "hotel", "house", "human", "humor", "image", "index", "inner", "issue",
        "judge", "knife", "knock", "label", "large", "later", "laugh", "layer",
        "learn", "level", "light", "limit", "local", "logic", "loose", "lower",
        "lucky", "lunch", "magic", "major", "manor", "march", "match", "mayor",
        "metal", "might", "minor", "model", "month", "moral", "mouth", "movie",
        "music", "nerve", "never", "night", "noise", "north", "noted", "novel",
        "nurse", "occur", "ocean", "offer", "often", "order", "other", "outer",
        "owner", "paint", "panel", "paper", "party", "peace", "phase", "phone",
        "photo", "piano", "piece", "pilot", "pitch", "place", "plain", "plane",
        "plant", "plate", "point", "pound", "power", "press", "price", "pride",
        "prime", "print", "proof", "proud", "prove", "queen", "quick", "quiet",
        "quite", "radio", "raise", "range", "rapid", "ratio", "reach", "ready",
        "reign", "reply", "right", "river", "round", "royal", "rural", "scene",
        "scope", "score", "sense", "serve", "seven", "shall", "shape", "share",
        "sharp", "sheet", "shelf", "shift", "shirt", "shock", "shoot", "shore",
        "sight", "since", "sixth", "skill", "sleep", "slide", "smile", "smoke",
        "solid", "solve", "sorry", "sound", "south", "space", "speak", "speed",
        "spend", "split", "sport", "squad", "staff", "stage", "stake", "stand",
        "start", "state", "steam", "steel", "steep", "stick", "still", "stock",
        "stone", "stood", "store", "storm", "story", "strip", "stuck", "study",
        "style", "sugar", "super", "swear", "sweep", "sweet", "swing", "table",
        "taste", "teach", "thank", "theme", "there", "thick", "thing", "think",
        "third", "those", "threw", "throw", "tight", "tired", "title", "today",
        "token", "total", "touch", "tough", "tower", "trace", "track", "trade",
        "trail", "train", "trait", "trash", "treat", "trend", "trial", "tribe",
        "trick", "tried", "troop", "truck", "truly", "trust", "truth", "twice",
        "uncle", "under", "union", "unity", "upper", "upset", "urban", "usage",
        "usual", "valid", "value", "video", "vigor", "virus", "visit", "vital",
        "vocal", "voice", "waste", "watch", "water", "weigh", "wheel", "where",
        "which", "while", "white", "whole", "whose", "woman", "world", "worry",
        "worse", "worst", "worth", "would", "wound", "write", "wrong", "wrote",
        "yield", "young", "youth"
    };

    private static final String[] hardWords = {
        "abandoned", "abilities", "abundance", "accelerate", "accomplish",
        "acknowledge", "adaptation", "additional", "adjustment", "admiration",
        "adolescent", "advertising", "aggressive", "allegation", "alternative",
        "ambassador", "ammunition", "anniversary", "anticipated", "application",
        "appointment", "appropriate", "approximate", "architecture", "arrangement",
        "articulate", "association", "atmospheric", "authenticity", "availability",
        "background", "beautifully", "beneficiary", "bibliography", "breakthrough",
        "bureaucracy", "calculating", "catastrophic", "championship", "chronological",
        "circumstance", "civilization", "collaborate", "commemorate", "communication",
        "compassionate", "compensation", "comprehensive", "concentration", "configuration",
        "confirmation", "congregation", "consciousness", "consequently", "conservation",
        "considerable", "constellation", "constitution", "contemporary", "continuously",
        "contradiction", "contribution", "controversial", "conversation", "coordination",
        "deliberately", "demonstrate", "deterioration", "determination", "developmental",
        "disappointment", "discrimination", "distinguished", "documentation", "dramatically",
        "effectiveness", "embarrassment", "encouragement", "entertainment", "environmental",
        "establishment", "extraordinary", "fundamentally", "illustration", "implementation",
        "inappropriate", "independently", "infrastructure", "investigation", "justification",
        "knowledgeable", "manufacturing", "miscellaneous", "opportunities", "organizational",
        "pharmaceutical", "philosophical", "predominantly", "qualification", "recommendation",
        "rehabilitation", "sophisticated", "technological", "unprecedented", "vulnerability"
    };

    // get a shuffled list of words for the given difficulty
    public static String[] getWords(int difficulty, int count) {
        String[] source;
        switch (difficulty) {
            case EASY:   source = easyWords; break;
            case MEDIUM: source = mediumWords; break;
            case HARD:   source = hardWords; break;
            default:     source = easyWords;
        }

        List<String> pool = new ArrayList<>(Arrays.asList(source));
        Collections.shuffle(pool);

        // if we need more words than we have, cycle through
        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = pool.get(i % pool.size());
        }
        return result;
    }

    public static String getDifficultyName(int diff) {
        switch (diff) {
            case EASY:   return "Easy";
            case MEDIUM: return "Medium";
            case HARD:   return "Hard";
            default:     return "Unknown";
        }
    }
}
