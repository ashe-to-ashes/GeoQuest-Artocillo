package crossword;

import java.awt.*;
import java.io.IOException;
import javax.swing.*;

public class LoginDialog extends JDialog {

    private static final String W = "<html><body style='width:260px'>";

    private final JTextField userField = new JTextField(20);
    private final JPasswordField passField = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);
    private final JCheckBox showPass = new JCheckBox("Show password");
    private final JLabel heading = new JLabel();
    private final JLabel subtitle = new JLabel();
    private final JLabel rules = new JLabel(W + "Password: at least " + AccMan.PASSWORD_LENGTH
            + " characters, with letters, numbers and at least one special character (for example ! @ # $ % &amp;).</html>");
    private final JLabel confirmLabel = label("Confirm password");
    private final JLabel message = new JLabel(" ");
    private final JButton submit = Theme.primaryButton("Log in");
    private final JButton switchBtn = Theme.secondaryButton("Create an account");
    private final char defaultEcho = passField.getEchoChar();
    private boolean signUpMode;
    private String user;

    public LoginDialog(Frame owner) {
        super(owner, "Crossword Generator - Account", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        heading.setFont(Theme.TITLE.deriveFont(22f));
        heading.setForeground(Theme.TEXT);
        subtitle.setFont(Theme.BASE);
        subtitle.setForeground(Theme.MUTED);
        rules.setFont(Theme.SMALL);
        rules.setForeground(Theme.MUTED);
        message.setFont(Theme.SMALL);
        message.setForeground(new Color(0xDC2626));
        Theme.styleField(userField);
        Theme.styleField(passField);
        Theme.styleField(confirmField);
        Theme.styleCheck(showPass);

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 8));
        buttons.setOpaque(false);
        buttons.add(submit);
        buttons.add(switchBtn);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        Component[] parts = {
            heading, Box.createVerticalStrut(2), subtitle, Box.createVerticalStrut(16),
            label("Username"), Box.createVerticalStrut(4), userField, Box.createVerticalStrut(10),
            label("Password"), Box.createVerticalStrut(4), passField, Box.createVerticalStrut(10),
            confirmLabel, Box.createVerticalStrut(4), confirmField, Box.createVerticalStrut(6),
            showPass, Box.createVerticalStrut(6), rules, Box.createVerticalStrut(8),
            message, Box.createVerticalStrut(8), buttons
        };
        for (Component c : parts) {
            if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            box.add(c);
        }
        Theme.Card card = new Theme.Card(new BorderLayout());
        card.add(box, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        showPass.addActionListener(e -> {
            char echo = showPass.isSelected() ? (char) 0 : defaultEcho;
            passField.setEchoChar(echo);
            confirmField.setEchoChar(echo);
        });
        submit.addActionListener(e -> submit());
        switchBtn.addActionListener(e -> setMode(!signUpMode));
        getRootPane().setDefaultButton(submit);

        setResizable(false);
        setMode(!AccMan.hasAccounts()); 
    }

    public String getUser() { return user; }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.BASE);
        l.setForeground(Theme.TEXT);
        return l;
    }

    private void setMode(boolean signUp) {
        signUpMode = signUp;
        heading.setText(signUp ? "Create your account" : "Welcome back");
        subtitle.setText(signUp ? "Sign up once - next time you only log in." : "Log in to open the Crossword Generator.");
        confirmLabel.setVisible(signUp);
        confirmField.setVisible(signUp);
        rules.setVisible(signUp);
        submit.setText(signUp ? "Sign up" : "Log in");
        switchBtn.setText(signUp ? "I already have an account" : "Create an account");
        switchBtn.setVisible(AccMan.hasAccounts() || !signUp);
        passField.setText("");
        confirmField.setText("");
        error(" ");
        pack();
        setLocationRelativeTo(null);
    }

    private void error(String text) {
        message.setText(text.trim().isEmpty() ? " " : W + text + "</html>");
        pack();
    }

    private void submit() {
        String name = userField.getText().trim();
        String pw = new String(passField.getPassword());
        try {
            if (signUpMode) {
                if (!pw.equals(new String(confirmField.getPassword())))
                    throw new IllegalArgumentException("The two passwords do not match.");
                AccMan.signUp(name, pw);
            } else if (!AccMan.logIn(name, pw)) {
                throw new IllegalArgumentException("Incorrect username or password.");
            }
            user = name;
            dispose();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        } catch (IOException ex) {
            error("Could not save your account: " + ex.getMessage());
        }
    }
}
