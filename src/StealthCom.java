import javax.swing.*;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point.
 *   java -cp out StealthCom                    -> GUI
 *   java -cp out StealthCom hide "MEET AT 10"  -> prints cover text
 *   java -cp out StealthCom extract "<text>"   -> prints secret
 *   java -cp out StealthCom selftest           -> runs round-trip tests
 */
public class StealthCom {
    private static final Path CODEBOOK_FILE = Paths.get("codebook.json");
    private static final Path CORPUS_FILE = Paths.get("corpus.txt");

    public static void main(String[] args) {
        try {
            if (args.length >= 1 && args[0].equals("selftest")) {
                System.exit(SelfTest.run(CODEBOOK_FILE));
            }
            Codebook codebook = Codebook.fromFile(CODEBOOK_FILE);
            TextGenerator generator = TextGenerator.fromFile(CORPUS_FILE, codebook.reservedWords());
            StegoManager manager = new StegoManager(codebook, generator);

            if (args.length >= 2 && args[0].equals("hide")) {
                System.out.println(manager.hide(args[1], 20));
            } else if (args.length >= 2 && args[0].equals("extract")) {
                System.out.println(manager.extract(args[1]));
            } else if (args.length == 0) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) { }
                SwingUtilities.invokeLater(() -> new StealthComGUI(manager).setVisible(true));
            } else {
                System.err.println("Usage: StealthCom [hide \"text\" | extract \"text\" | selftest]");
                System.exit(2);
            }
        } catch (Exception e) {
            System.err.println("Startup error: " + e.getMessage());
            if (args.length == 0) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "StealthCom startup error", JOptionPane.ERROR_MESSAGE);
            }
            System.exit(1);
        }
    }
}
