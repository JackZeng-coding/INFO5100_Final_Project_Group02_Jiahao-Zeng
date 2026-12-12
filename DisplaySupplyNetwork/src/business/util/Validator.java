/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.util;

/**
 * @author jiahao zeng 
 * Input validation rules used by the whole system. All
 * methods are static: call them as Validator.isValidEmail(...), no object
 * needed. No regular expressions: every rule is checked with a loop over the
 * characters.
 */
public class Validator {

    public static final int USERNAME_MIN_LENGTH = 6;
    public static final int USERNAME_MAX_LENGTH = 20;
    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final int PASSWORD_MAX_LENGTH = 30;
    public static final int AGE_MIN = 18;
    public static final int AGE_MAX = 70;

    // Work request fields
    public static final int QUANTITY_MAX = 100000;
    public static final double PRICE_MAX = 100000;
    public static final int NOTE_MAX_LENGTH = 200;

    // Shown to the user when a rule is broken
    public static final String USERNAME_RULE
            = "Username must be 6-20 characters, start with a letter, "
            + "and use only English letters, digits, '.' or '_'.";
    public static final String PASSWORD_RULE
            = "Password must be 8-30 characters with at least one uppercase letter, "
            + "one lowercase letter, one digit and one special character (e.g. @ # $ !). "
            + "No spaces, and it must not contain the username.";

    /**
     * Strong username: 6-20 characters, starts with an English letter, only
     * English letters, digits, '.' or '_'.
     */
    public static boolean isValidUsername(String username) {
        if (username == null) {
            return false;
        }
        if (username.length() < USERNAME_MIN_LENGTH || username.length() > USERNAME_MAX_LENGTH) {
            return false;
        }
        if (!isEnglishLetter(username.charAt(0))) {
            return false;
        }
        for (int i = 0; i < username.length(); i++) {
            char c = username.charAt(i);
            if (!isEnglishLetter(c) && !isDigit(c) && c != '.' && c != '_') {
                return false;
            }
        }
        return true;
    }

    /**
     * Strong password: 8-30 characters, at least one uppercase, one lowercase,
     * one digit and one special character, no spaces, and it must not contain
     * the username (case-insensitive). username may be null (then that last
     * check is skipped).
     */
    public static boolean isStrongPassword(String password, String username) {
        if (password == null) {
            return false;
        }
        if (password.length() < PASSWORD_MIN_LENGTH || password.length() > PASSWORD_MAX_LENGTH) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isWhitespace(c)) {
                return false;
            } else if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }
        if (username != null && !username.isEmpty()
                && password.toLowerCase().contains(username.toLowerCase())) {
            return false;
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    /**
     * Simple email check: exactly one '@' (not first), no spaces, and the part
     * after '@' has a '.' with text before it and at least 2 letters after it.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.length() > 100) {
            return false;
        }
        for (int i = 0; i < email.length(); i++) {
            if (Character.isWhitespace(email.charAt(i))) {
                return false;
            }
        }
        int at = email.indexOf('@');
        if (at <= 0 || at != email.lastIndexOf('@')) {
            return false;   // no '@', '@' is first, or more than one '@'
        }
        String domain = email.substring(at + 1);
        int dot = domain.lastIndexOf('.');
        if (dot <= 0) {
            return false;   // no '.' in the domain, or the domain starts with '.'
        }
        if (domain.length() - dot - 1 < 2) {
            return false;   // ending after the last '.' is shorter than 2, e.g. "a@b.c"
        }
        return true;
    }

    /**
     * Person name: 1-50 characters after trimming, starts with a letter, only
     * letters, spaces, '-' or apostrophe (e.g. "Mary-Ann", "O'Brien").
     */
    public static boolean isValidName(String name) {
        if (name == null) {
            return false;
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty() || trimmed.length() > 50) {
            return false;
        }
        if (!Character.isLetter(trimmed.charAt(0))) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (!Character.isLetter(c) && c != ' ' && c != '-' && c != '\'') {
                return false;
            }
        }
        return true;
    }

    /**
     * Working age for an employee account: 18-70.
     */
    public static boolean isValidAge(int age) {
        return age >= AGE_MIN && age <= AGE_MAX;
    }

    /**
     * Converts text from a text field to an int. Returns -1 if the text is
     * empty or not a whole number, so the caller can show an error.
     */
    public static int parseInteger(String text) {
        if (text == null) {
            return -1;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Free text such as a company name: not blank, at most maxLength
     * characters.
     */
    public static boolean isValidText(String text, int maxLength) {
        return text != null && !text.trim().isEmpty() && text.trim().length() <= maxLength;
    }

    /**
     * Checks all person fields of a form at once. Returns the first error
     * message, or null if everything is valid.
     */
    public static String checkPerson(String firstName, String lastName, String email, String ageText) {
        if (!isValidName(firstName)) {
            return "First name: letters, spaces, '-' or apostrophe only (1-50 characters).";
        }
        if (!isValidName(lastName)) {
            return "Last name: letters, spaces, '-' or apostrophe only (1-50 characters).";
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email, e.g. name@example.com.";
        }
        if (!isValidAge(parseInteger(ageText))) {
            return "Age must be a whole number between " + AGE_MIN + " and " + AGE_MAX + ".";
        }
        return null;
    }

    /**
     * Checks a new username and password (format only, not uniqueness). Returns
     * the rule that is broken, or null if both are valid.
     */
    public static String checkCredentials(String username, String password) {
        if (!isValidUsername(username)) {
            return USERNAME_RULE;
        }
        if (!isStrongPassword(password, username)) {
            return PASSWORD_RULE;
        }
        return null;
    }

    /**
     * Converts text from a text field to a double (e.g. a price). Returns -1 if
     * the text is empty or not a number, so the caller can show an error.
     */
    public static double parseDouble(String text) {
        if (text == null) {
            return -1;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Order quantity: a whole number from 1 to 100,000.
     */
    public static boolean isValidQuantity(int quantity) {
        return quantity >= 1 && quantity <= QUANTITY_MAX;
    }

    /**
     * Unit price in USD: more than 0 and at most 100,000.
     */
    public static boolean isValidPrice(double price) {
        return price > 0 && price <= PRICE_MAX;
    }

    /**
     * Optional text such as a note: may be empty, but at most maxLength
     * characters.
     */
    public static boolean isValidOptionalText(String text, int maxLength) {
        return text == null || text.trim().length() <= maxLength;
    }

    // ----- helpers -----
    private static boolean isEnglishLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }
}
