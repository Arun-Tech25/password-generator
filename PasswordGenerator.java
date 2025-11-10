/*
 * A simple, cross-platform password generator built with Java Swing.
 * This single file can be compiled and run on any system with a JRE.
 *
 * How to run from NetBeans:
 * 1. Create a new "Java with Ant" -> "Java Application" project.
 * 2. Right-click the "Source Packages" -> (default package) and select "New" -> "Java Class...".
 * 3. Name the class "PasswordGenerator".
 * 4. Delete all the code in the new file and paste this entire file's contents.
 * 5. Right-click the file in the project tree and select "Run File".
 */
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * A secure, cross-platform password generator application.
 */
public class PasswordGenerator extends JFrame {

    // --- Character Sets ---
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String NUMBERS = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*()_+-=[]{}|;':,./<>?";

    /**
     * Use SecureRandom for cryptographically strong random number generation.
     */
    private static final SecureRandom random = new SecureRandom();

    // --- UI Components ---
    private JTextField passwordField;
    private JButton generateButton;
    private JButton copyButton;
    private JSpinner lengthSpinner;
    private JCheckBox lowerCheck;
    private JCheckBox upperCheck;
    private JCheckBox numberCheck;
    private JCheckBox specialCheck;

    public PasswordGenerator() {
        // --- Frame Setup ---
        setTitle("Secure Password Generator");
        // Set a reasonable default size
        setSize(480, 320);
        // Center the window on the screen
        setLocationRelativeTo(null);
        // Exit the application when the window is closed
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Use a main panel with a border for padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(mainPanel);

        // --- 1. Top Panel (Password Display and Copy) ---
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        passwordField = new JTextField();
        passwordField.setEditable(false);
        // Use a monospaced font for clarity
        passwordField.setFont(new Font("Monospaced", Font.BOLD, 18));
        topPanel.add(passwordField, BorderLayout.CENTER);

        copyButton = new JButton("Copy");
        copyButton.addActionListener(e -> copyToClipboard());
        topPanel.add(copyButton, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // --- 2. Center Panel (Options) ---
        JPanel optionsPanel = new JPanel(new GridLayout(5, 1, 0, 10));
        optionsPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        // Length Spinner
        JPanel lengthPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lengthSpinner = new JSpinner(new SpinnerNumberModel(16, 8, 128, 1));
        lengthPanel.add(new JLabel("Password Length (8-128):"));
        lengthPanel.add(lengthSpinner);
        optionsPanel.add(lengthPanel);

        // Checkboxes
        lowerCheck = new JCheckBox("Include Lowercase (a-z)", true);
        optionsPanel.add(lowerCheck);

        upperCheck = new JCheckBox("Include Uppercase (A-Z)", true);
        optionsPanel.add(upperCheck);

        numberCheck = new JCheckBox("Include Numbers (0-9)", true);
        optionsPanel.add(numberCheck);

        specialCheck = new JCheckBox("Include Special Characters (!@#$...)", true);
        optionsPanel.add(specialCheck);

        mainPanel.add(optionsPanel, BorderLayout.CENTER);

        // --- 3. Bottom Panel (Generate Button) ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        generateButton = new JButton("Generate New Password");
        generateButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        generateButton.addActionListener(e -> generatePassword());
        bottomPanel.add(generateButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Generate a password on startup
        generatePassword();
    }

    /**
     * Generates a new secure password based on the selected criteria.
     */
    private void generatePassword() {
        int length = (int) lengthSpinner.getValue();
        boolean useLower = lowerCheck.isSelected();
        boolean useUpper = upperCheck.isSelected();
        boolean useNumbers = numberCheck.isSelected();
        boolean useSpecial = specialCheck.isSelected();

        // This list will hold the characters for the final password
        List<Character> passwordChars = new ArrayList<>();
        // This string will hold all allowed characters for filling
        StringBuilder charPool = new StringBuilder();

        // --- Build the Character Pool and Guarantee Inclusion ---
        // Add one character from each required set to guarantee it's included
        if (useLower) {
            charPool.append(LOWERCASE);
            passwordChars.add(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        }
        if (useUpper) {
            charPool.append(UPPERCASE);
            passwordChars.add(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        }
        if (useNumbers) {
            charPool.append(NUMBERS);
            passwordChars.add(NUMBERS.charAt(random.nextInt(NUMBERS.length())));
        }
        if (useSpecial) {
            charPool.append(SPECIAL_CHARS);
            passwordChars.add(SPECIAL_CHARS.charAt(random.nextInt(SPECIAL_CHARS.length())));
        }

        // --- Handle Edge Cases ---
        if (charPool.length() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select at least one character set.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }

        if (length < passwordChars.size()) {
            JOptionPane.showMessageDialog(this,
                    "Length is too short to include all selected character types.\n" +
                    "Increasing length to " + passwordChars.size() + ".",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            lengthSpinner.setValue(passwordChars.size());
            length = passwordChars.size();
        }

        // --- Fill the Rest of the Password ---
        int remainingLength = length - passwordChars.size();
        for (int i = 0; i < remainingLength; i++) {
            passwordChars.add(charPool.charAt(random.nextInt(charPool.length())));
        }

        // --- Shuffle and Display ---
        // Shuffle the list to ensure the "guaranteed" chars aren't at the start
        Collections.shuffle(passwordChars, random);

        // Build the final string
        StringBuilder finalPassword = new StringBuilder(length);
        for (char c : passwordChars) {
            finalPassword.append(c);
        }

        passwordField.setText(finalPassword.toString());
    }

    /**
     * Copies the current password in the text field to the system clipboard.
     */
    private void copyToClipboard() {
        String password = passwordField.getText();
        if (password == null || password.isEmpty()) {
            return; // Don't copy an empty string
        }

        // StringSelection is the class that holds the string to be transferred
        StringSelection stringSelection = new StringSelection(password);
        // Get the system clipboard
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        // Set the contents of the clipboard to our string
        clipboard.setContents(stringSelection, null);

        // Optional: Give user feedback
        // (A simple "Copied!" message that fades or a status bar is good)
        // For simplicity, we'll just briefly change the button text.
        String originalText = copyButton.getText();
        copyButton.setText("Copied!");
        // Use a Swing Timer to revert the text after a short delay
        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {
            copyButton.setText(originalText);
            ((javax.swing.Timer)e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * Main method to run the application.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        // Run the GUI creation on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Set the Look and Feel to the system's native look
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // If it fails, just use the default Java look
                System.err.println("Could not set system look and feel.");
            }

            // Create and display the main window
            new PasswordGenerator().setVisible(true);
        });
    }
}