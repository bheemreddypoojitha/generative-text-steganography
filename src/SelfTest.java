import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Round-trip tests: hide then extract must return the original message. */
public class SelfTest {
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 .,?!-:";

    public static int run(Path codebookPath) throws Exception {
        Codebook cb = Codebook.fromFile(codebookPath);
        Set<String> reserved = cb.reservedWords();
        int failures = 0;

        failures += roundTrip("default corpus", cb, new TextGenerator(TextGenerator.DEFAULT_CORPUS, reserved));

        // Hostile corpus: almost every sentence contains codebook words.
        StringBuilder hostile = new StringBuilder("The road was long and the night was calm. ");
        for (String w : reserved) hostile.append(w).append(" and the ").append(w).append(". ");
        failures += roundTrip("hostile corpus", cb, new TextGenerator(hostile.toString(), reserved));

        try {
            cb.encode("\u00e9");
            System.out.println("FAIL unsupported character was accepted");
            failures++;
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS unsupported character rejected");
        }

        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " TEST(S) FAILED");
        return failures == 0 ? 0 : 1;
    }

    private static int roundTrip(String name, Codebook cb, TextGenerator gen) {
        StegoManager mgr = new StegoManager(cb, gen);
        Random r = new Random(42);
        int bad = 0;
        for (int i = 0; i < 300; i++) {
            StringBuilder sb = new StringBuilder();
            int len = 1 + r.nextInt(40);
            for (int j = 0; j < len; j++) sb.append(CHARS.charAt(r.nextInt(CHARS.length())));
            String msg = sb.toString();
            String got = mgr.extract(mgr.hide(msg, 20));
            if (!got.equals(msg.toUpperCase())) {
                bad++;
                System.out.println("  mismatch: [" + msg.toUpperCase() + "] vs [" + got + "]");
            }
        }
        System.out.println((bad == 0 ? "PASS " : "FAIL ") + name + " (300 round trips)");
        return bad == 0 ? 0 : 1;
    }
}
