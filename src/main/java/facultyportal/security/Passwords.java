package facultyportal.security;

import java.security.SecureRandom;

/** Rules for new passwords, and one-time passwords for new or reset accounts. */
public final class Passwords {
    public static final int MIN_LENGTH = 10;
    public static final int MAX_LENGTH = 128;
    /** No 0/O or 1/l/I, so a password read aloud or copied by hand comes out right. */
    private static final String ALPHABET = "abcdefghijkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Passwords() {
    }

    /** Returns a message for the person, or null when the password is fine. */
    public static String problem(String password, String userName) {
        if (password == null || password.length() < MIN_LENGTH) {
            return "Use at least " + MIN_LENGTH + " characters for the new password.";
        }
        if (password.length() > MAX_LENGTH) {
            return "Use at most " + MAX_LENGTH + " characters for the new password.";
        }
        if (userName != null && password.toLowerCase(java.util.Locale.ROOT)
                .contains(userName.toLowerCase(java.util.Locale.ROOT))) {
            return "The new password can't contain your user name.";
        }
        return null;
    }

    public static String temporary() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 14; i++) {
            if (i > 0 && i % 5 == 0) {
                sb.append('-');
            }
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
