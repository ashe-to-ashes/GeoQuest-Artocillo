package crossword;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/** Account storage, sign up and log in - all in one file. Passwords are stored in plain text. */
public class AccMan {

    static final int PASSWORD_LENGTH = 16;   // minimum length (longer passwords are allowed)
    private static final String FILE_NAME = "register.txt";
    private static Map<String, String> userDatabase = new HashMap<>();

    // This static block runs automatically once when the program starts
    static {
        loadUsersFromFile();
    }

    private AccMan() { }

    /** True once at least one account has been created. */
    static synchronized boolean hasAccounts() {
        return !userDatabase.isEmpty();
    }

    /** Returns a message describing what is wrong with the password, or null if it is acceptable. */
    static String validatePassword(String pw) {
        if (pw.length() < PASSWORD_LENGTH)
            return "The password must be at least " + PASSWORD_LENGTH + " characters (you typed " + pw.length() + ").";
        boolean letter = false, digit = false, special = false;
        for (char ch : pw.toCharArray()) {
            if (Character.isWhitespace(ch)) return "The password must not contain spaces.";
            if (Character.isLetter(ch)) letter = true;
            else if (Character.isDigit(ch)) digit = true;
            else special = true;
        }
        if (!letter) return "The password must contain at least one letter.";
        if (!digit) return "The password must contain at least one number.";
        if (!special) return "The password must contain at least one special character (for example ! @ # $ % &).";
        return null;
    }

static synchronized void signUp(String username, String password) throws IOException {
    if (!username.matches("[A-Za-z0-9_]{3,20}"))
        throw new IllegalArgumentException(
            "The username must be 3 to 20 characters: letters, digits or underscore only.");
    String problem = validatePassword(password);
    if (problem != null) throw new IllegalArgumentException(problem);

    String key = username.toLowerCase();
    if (userDatabase.containsKey(key))
        throw new IllegalArgumentException("That username is already taken. Please log in or choose another.");

    userDatabase.put(key, password);
    saveUserToFile(key, password);
}

    static synchronized boolean logIn(String username, String password) {
        String key = username.trim().toLowerCase();
        return userDatabase.containsKey(key) && userDatabase.get(key).equals(password);
    }

    private static void saveUserToFile(String username, String password) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(username + "," + password);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void loadUsersFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return; 

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    userDatabase.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}