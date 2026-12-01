import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Markov-chain cover text generator.
 * Guarantee: every sentence it produces (except signal sentences) is free of codebook words,
 * so the decoder can never read a false symbol from the filler text.
 */
public class TextGenerator {
    public static final String DEFAULT_CORPUS =
            "The morning was quiet and the street was empty. A cold wind moved across the old bridge. "
          + "Nobody expected the rain to arrive so early. The river was wide and slow near the market. "
          + "Several people waited by the station for the late train. It was a long day for everyone in the town. "
          + "The shop opened after the bell rang twice. A small boat drifted past the dock without a sound. "
          + "The teacher said the lesson would continue tomorrow. Many of the letters were never delivered to the village. "
          + "The garden behind the school was full of tall grass. She walked along the road until the light began to fade. "
          + "The report was ready but nobody wanted to read it. A strange noise came from the hall during the night. "
          + "The farmer sold his land and moved to the coast. They talked about the weather for most of the evening. "
          + "The clock on the wall had stopped a long time ago. It was a good place to rest after the journey. "
          + "The mountain looked closer than it really was. Nothing in the room had changed since the winter. "
          + "The captain said the storm would pass by noon. A thin line of smoke rose from the valley. "
          + "The children played near the fountain until dark. He kept the key in a drawer under the table. "
          + "The old man told the same story every time. The market was busy and the air smelled of bread. "
          + "We waited for the signal but it never came. The path led through a forest and over a hill.";

    private static final String[] TEMPLATES = {
        "The %s was there.", "Then the %s appeared.", "Nobody mentioned the %s.", "Everyone noticed the %s.",
        "She thought about the %s.", "He remembered the %s.", "Somewhere the %s was waiting.", "Maybe the %s."
    };
    private static final String[] FALLBACKS = {
        "It was a quiet day.", "Nothing else happened.", "The road was long.", "Time passed slowly.",
        "Nobody said a word.", "The night was calm."
    };
    private static final int MAX_WORDS_PER_SENTENCE = 15;
    private static final int MAX_ATTEMPTS = 60;

    private final Map<String, List<String>> chain = new HashMap<>();
    private final List<String> startWords = new ArrayList<>();
    private final List<String> templates = new ArrayList<>();
    private final List<String> fallbacks = new ArrayList<>();
    private final Set<String> reserved;
    private final Random rand = new Random();

    public TextGenerator(String corpus, Set<String> reservedWords) {
        this.reserved = reservedWords;
        for (String t : TEMPLATES) {
            if (isClean(t.replace("%s", ""))) templates.add(t);
        }
        if (templates.isEmpty()) templates.add("%s.");
        for (String f : FALLBACKS) {
            if (isClean(f)) fallbacks.add(f);
        }
        if (fallbacks.isEmpty()) {
            throw new IllegalStateException("Codebook uses very common words; choose rarer words.");
        }
        train(corpus);
    }

    public static TextGenerator fromFile(Path corpusPath, Set<String> reservedWords) throws IOException {
        String corpus;
        if (Files.exists(corpusPath)) {
            corpus = new String(Files.readAllBytes(corpusPath), StandardCharsets.UTF_8);
            System.err.println("Text model trained on " + corpusPath);
        } else {
            corpus = DEFAULT_CORPUS;
            System.err.println("corpus.txt not found, using built-in sample corpus.");
        }
        return new TextGenerator(corpus, reservedWords);
    }

    private void train(String text) {
        String[] words = text.trim().split("\\s+");
        if (words.length < 2) {
            throw new IllegalArgumentException("Corpus is too small.");
        }
        startWords.add(words[0]);
        for (int i = 0; i < words.length - 1; i++) {
            if (words[i].matches(".*[.!?]")) {
                startWords.add(words[i + 1]);
            }
            chain.computeIfAbsent(words[i], k -> new ArrayList<>()).add(words[i + 1]);
        }
    }

    private boolean isClean(String sentence) {
        String trimmed = sentence.trim();
        if (trimmed.isEmpty()) return true;
        for (String token : trimmed.split("\\s+")) {
            if (reserved.contains(Codebook.normalize(token))) return false;
        }
        return true;
    }

    private String rawSentence() {
        String current = startWords.get(rand.nextInt(startWords.size()));
        StringBuilder sentence = new StringBuilder(current);
        for (int i = 0; i < MAX_WORDS_PER_SENTENCE; i++) {
            List<String> followers = chain.get(current);
            if (followers == null || followers.isEmpty()) break;
            current = followers.get(rand.nextInt(followers.size()));
            sentence.append(' ').append(current);
            if (current.matches(".*[.!?]")) break;
        }
        String s = sentence.toString();
        return s.matches(".*[.!?]") ? s : s + ".";
    }

    public String generateSentence() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            String s = rawSentence();
            if (isClean(s)) return s;
        }
        return fallbacks.get(rand.nextInt(fallbacks.size()));
    }

    private String signalSentence(String signal) {
        String s = templates.get(rand.nextInt(templates.size())).replace("%s", signal);
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public String generateCoverText(List<String> signalWords, int minSentences) {
        StringBuilder cover = new StringBuilder();
        int count = 0;
        for (String signal : signalWords) {
            int gap = 1 + rand.nextInt(2); // 1-2 filler sentences between signals
            for (int i = 0; i < gap; i++) {
                cover.append(generateSentence()).append(' ');
                count++;
            }
            cover.append(signalSentence(signal)).append(' ');
            count++;
        }
        while (count < minSentences) {
            cover.append(generateSentence()).append(' ');
            count++;
        }
        return cover.toString().trim();
    }
}
