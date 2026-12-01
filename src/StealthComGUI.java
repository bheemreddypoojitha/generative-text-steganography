import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

/** Swing front end. All logic is delegated to StegoManager. */
public class StealthComGUI extends JFrame {
    private final StegoManager manager;
    private final JTextArea secretArea = new JTextArea(5, 50);
    private final JTextArea coverArea = new JTextArea(14, 50);
    private final JSpinner sentencesSpinner = new JSpinner(new SpinnerNumberModel(20, 5, 500, 1));
    private final JLabel status = new JLabel(" ");

    public StealthComGUI(StegoManager manager) {
        this.manager = manager;
        setTitle("StealthCom: Generative Steganography");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        for (JTextArea a : new JTextArea[] {secretArea, coverArea}) {
            a.setLineWrap(true);
            a.setWrapStyleWord(true);
            a.setFont(font);
        }

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        main.add(new JLabel("Secret Message (Input/Output):"));
        main.add(new JScrollPane(secretArea));
        main.add(Box.createRigidArea(new Dimension(0, 10)));
        main.add(new JLabel("Cover Text (Input/Output):"));
        main.add(new JScrollPane(coverArea));

        JButton hide = new JButton("Hide Secret ->");
        JButton extract = new JButton("<- Extract Secret");
        JButton copy = new JButton("Copy Cover");
        JButton clear = new JButton("Clear");
        hide.addActionListener(e -> onHide());
        extract.addActionListener(e -> onExtract());
        copy.addActionListener(e -> onCopy());
        clear.addActionListener(e -> {
            secretArea.setText("");
            coverArea.setText("");
            status.setText(" ");
        });

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(new JLabel("Min. sentences:"));
        buttons.add(sentencesSpinner);
        buttons.add(hide);
        buttons.add(extract);
        buttons.add(copy);
        buttons.add(clear);

        JPanel south = new JPanel(new BorderLayout());
        south.add(buttons, BorderLayout.NORTH);
        status.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        south.add(status, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setSize(700, 560);
        setLocationRelativeTo(null);
    }

    private void onHide() {
        String secret = secretArea.getText().trim();
        if (secret.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Secret message is empty!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String cover = manager.hide(secret, (Integer) sentencesSpinner.getValue());
            coverArea.setText(cover);
            coverArea.setCaretPosition(0);
            status.setText("Hidden " + secret.length() + " characters in " + cover.split("\\s+").length + " words.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error hiding secret", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onExtract() {
        String cover = coverArea.getText().trim();
        if (cover.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cover text is empty!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String secret = manager.extract(cover);
            secretArea.setText(secret);
            status.setText(secret.isEmpty() ? "No secret message found." : "Extracted " + secret.length() + " characters.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error extracting secret", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onCopy() {
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(coverArea.getText()), null);
        status.setText("Cover text copied to clipboard.");
    }
}
