import java.util.List;

/** Coordinates Codebook (encode/decode) and TextGenerator (cover text). */
public class StegoManager {
    private final Codebook codebook;
    private final TextGenerator generator;

    public StegoManager(Codebook codebook, TextGenerator generator) {
        this.codebook = codebook;
        this.generator = generator;
    }

    public String hide(String secret, int numSentences) {
        System.err.println("Hiding secret: " + secret);
        List<String> signalWords = codebook.encode(secret);
        System.err.println("Signal words: " + signalWords);
        return generator.generateCoverText(signalWords, numSentences);
    }

    public String extract(String coverText) {
        System.err.println("Extracting from cover text...");
        String secret = codebook.decode(coverText.trim().split("\\s+"));
        System.err.println("Extracted secret: " + secret);
        return secret;
    }
}
