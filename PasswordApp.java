/*
 * PasswordApp.java
 * One-file, fully working password generator with Swing GUI.
 * Compile: javac PasswordApp.java
 * Run:     java PasswordApp
 */

import java.awt.*;
import java.awt.event.*;
import java.security.SecureRandom;
import javax.swing.*;
import javax.swing.border.*;

public class PasswordApp extends JFrame {

    /* ---------- Password Generator (inner class) ---------- */
    private static class PasswordGenerator {
        private static final String LOWER   = "abcdefghijklmnopqrstuvwxyz";
        private static final String UPPER   = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        private static final String DIGITS  = "0123456789";
        private static final String SYMBOLS = "!@#$%^&*()_+-=[]{}|;:,.<>?";

        private final SecureRandom random = new SecureRandom();

        String generate(int length,
                        boolean incUpper,
                        boolean incLower,
                        boolean incNums,
                        boolean incSyms) {

            StringBuilder pool = new StringBuilder();
            if (incUpper) pool.append(UPPER);
            if (incLower) pool.append(LOWER);
            if (incNums)  pool.append(DIGITS);
            if (incSyms)  pool.append(SYMBOLS);

            if (pool.length() == 0) {
                throw new IllegalArgumentException("Select at least one character set");
            }

            StringBuilder pwd = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                pwd.append(pool.charAt(random.nextInt(pool.length())));
            }
            return pwd.toString();
        }
    }

    /* ---------- UI components ---------- */
    private final PasswordGenerator gen = new PasswordGenerator();
    private final JTextArea txtResult = new JTextArea();
    private final JTextField txtLength = new JTextField("12", 5);
    private final JToggleButton btnUpper = new JToggleButton("Uppercase");
    private final JToggleButton btnLower = new JToggleButton("Lowercase");
    private final JToggleButton btnNums  = new JToggleButton("Numbers");
    private final JToggleButton btnSyms  = new JToggleButton("Symbols");

    /* ---------- Constructor ---------- */
    public PasswordApp() {
        super("Password Generator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(540, 578);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);                     // keep your original absolute layout

        initComponents();
        placeComponents();
    }

    private void initComponents() {
        // result area
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Monospaced", Font.PLAIN, 16));
        txtResult.setLineWrap(true);
        txtResult.setWrapStyleWord(true);
        txtResult.setBorder(new LineBorder(Color.BLACK));

        // length field
        txtLength.setFont(new Font("Dialog", Font.BOLD, 18));
        txtLength.setHorizontalAlignment(SwingConstants.RIGHT);

        // toggle buttons
        JToggleButton[] toggles = {btnUpper, btnLower, btnNums, btnSyms};
        for (JToggleButton b : toggles) {
            b.setFocusable(false);
            b.setFont(new Font("Dialog", Font.PLAIN, 14));
        }

        // generate button
        JButton btnGen = new JButton("Generate");
        btnGen.setFont(new Font("Dialog", Font.PLAIN, 32));
        btnGen.setFocusable(false);
        btnGen.addActionListener(this::generate);
        add(btnGen);
    }

    private void placeComponents() {
        // Title
        JLabel title = new JLabel("Password Generator", SwingConstants.CENTER);
        title.setFont(new Font("Dialog", Font.PLAIN, 24));
        title.setForeground(Color.BLUE);
        title.setBounds(50, 30, 440, 40);
        add(title);

        // Result scroll pane
        JScrollPane scroll = new JScrollPane(txtResult);
        scroll.setBounds(50, 90, 440, 60);
        add(scroll);

        // Length label + field
        JLabel lenLbl = new JLabel("Password Length:");
        lenLbl.setFont(new Font("Dialog", Font.ITALIC, 21));
        lenLbl.setForeground(Color.BLUE);
        lenLbl.setBounds(50, 180, 200, 30);
        add(lenLbl);
        txtLength.setBounds(260, 180, 80, 30);
        add(txtLength);

        // Toggle buttons
        btnUpper.setBounds(50, 240, 200, 56);
        btnLower.setBounds(290, 240, 200, 56);
        btnNums .setBounds(50, 310, 200, 56);
        btnSyms .setBounds(290, 310, 200, 56);
        add(btnUpper); add(btnLower); add(btnNums); add(btnSyms);

        // Generate button (centered, larger)
        JButton btnGen = new JButton("Generate");
        btnGen.setFont(new Font("Dialog", Font.PLAIN, 32));
        btnGen.setFocusable(false);
        btnGen.setBounds(50, 410, 440, 70);
        btnGen.addActionListener(this::generate);
        add(btnGen);
    }

    /* ---------- Action ---------- */
    private void generate(ActionEvent e) {
        String lenStr = txtLength.getText().trim();
        if (lenStr.isEmpty()) {
            error("Enter a password length.");
            return;
        }

        int length;
        try {
            length = Integer.parseInt(lenStr);
            if (length < 1) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            error("Length must be a positive integer.");
            return;
        }

        boolean any = btnUpper.isSelected() ||
                      btnLower.isSelected() ||
                      btnNums.isSelected()  ||
                      btnSyms.isSelected();

        if (!any) {
            error("Select at least one character set.");
            return;
        }

        try {
            String pwd = gen.generate(length,
                    btnUpper.isSelected(),
                    btnLower.isSelected(),
                    btnNums.isSelected(),
                    btnSyms.isSelected());
            txtResult.setText(pwd);
        } catch (Exception ex) {
            error(ex.getMessage());
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /* ---------- Main ---------- */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            } catch (Exception ignored) {}
            new PasswordApp().setVisible(true);
        });
    }
}