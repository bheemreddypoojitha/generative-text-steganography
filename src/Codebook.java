import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Shared secret: maps each symbol to one or more cover words.
 * Several words per symbol (homophones) make the same secret produce different cover texts.
 * Key "_" represents a space. No external JSON library needed.
 */
public class Codebook {
    private static final Pattern ENTRY = Pattern.compile("\"(.)\"\\s*:\\s*(\\[[^\\]]*\\]|\"[^\"]*\")");
    private static final Pattern WORD = Pattern.compile("\"([^\"]*)\"");

    private final Map<Character, List<String>> charToWords = new HashMap<>();
    private final Map<String, Character> wordToChar = new HashMap<>();
    private final Random rand = new Random();

    private Codebook(String json) {
        Matcher m = ENTRY.matcher(json);
        while (m.find()) {
            char key = Character.toUpperCase(m.group(1).charAt(0));
            if (charToWords.containsKey(key)) {
                throw new IllegalArgumentException("Symbol defined twice in codebook: " + key);
            }
            List<String> words = new ArrayList<>();
            Matcher w = WORD.matcher(m.group(2));
            while (w.find()) {
                String word = w.group(1).toLowerCase();
                if (!word.matches("[a-z]+")) {
                    throw new IllegalArgumentException("Codebook words must be letters only: \"" + word + "\"");
                }
                if (wordToChar.containsKey(word)) {
                    throw new IllegalArgumentException("Word used twice in codebook: \"" + word + "\"");
                }
                wordToChar.put(word, key);
                words.add(word);
            }
            if (!words.isEmpty()) {
                charToWords.put(key, words);
            }
        }
        if (charToWords.isEmpty()) {
            throw new IllegalArgumentException("Codebook is empty or not valid.");
        }
    }

    public static Codebook fromFile(Path file) throws IOException {
        String json = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        Codebook cb = new Codebook(json);
        System.err.println("Codebook loaded: " + cb.charToWords.size() + " symbols, "
                + cb.wordToChar.size() + " words.");
        return cb;
    }

    /** Lowercase letters only. Used identically by the encoder, generator filter and decoder. */
    public static String normalize(String token) {
        return token.replaceAll("[^A-Za-z]", "").toLowerCase();
    }

    public Set<String> reservedWords() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(wordToChar.keySet()));
    }

    public List<String> encode(String secret) {
        List<String> out = new ArrayList<>();
        Set<Character> unsupported = new LinkedHashSet<>();
        for (char c : secret.toCharArray()) {
            char key = Character.isWhitespace(c) ? '_' : Character.toUpperCase(c);
            List<String> words = charToWords.get(key);
            if (words == null) {
                unsupported.add(c);
            } else {
                out.add(words.get(rand.nextInt(words.size())));
            }
        }
        if (!unsupported.isEmpty()) {
            throw new IllegalArgumentException("Characters not in codebook: " + unsupported);
        }
        return out;
    }

    public String decode(String[] tokens) {
        StringBuilder secret = new StringBuilder();
        for (String token : tokens) {
            Character c = wordToChar.get(normalize(token));
            if (c != null) {
                secret.append(c == '_' ? ' ' : c);
            }
        }
        return secret.toString();
    }
}
