package facultyportal.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hashes passwords with PBKDF2-HMAC-SHA256 from the JDK.
 *
 * <p>The first version stored jasypt {@code StrongPasswordEncryptor} hashes. Those still verify
 * here, so nobody has to reset a password, and {@link #needsRehash} tells the login page to
 * replace them with the new format after the next successful sign-in.
 */
public final class PasswordHasher {
    static final String PREFIX = "pbkdf2_sha256";
    /** OWASP's 2023 guidance for PBKDF2-HMAC-SHA256. */
    public static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private static final int LEGACY_SALT_BYTES = 16;
    private static final int LEGACY_ITERATIONS = 100_000;

    private static final SecureRandom RANDOM = new SecureRandom();
    /** Verified against when the user name is unknown, so timing does not reveal valid names. */
    private static final String DUMMY = hash("not-a-real-password");

    private PasswordHasher() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return encode(ITERATIONS, salt, pbkdf2(password, salt, ITERATIONS));
    }

    static String encode(int iterations, byte[] salt, byte[] key) {
        Base64.Encoder b64 = Base64.getEncoder().withoutPadding();
        return PREFIX + "$" + iterations + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(key);
    }

    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        try {
            if (stored.startsWith(PREFIX + "$")) {
                String[] parts = stored.split("\\$");
                if (parts.length != 4) {
                    return false;
                }
                int iterations = Integer.parseInt(parts[1]);
                byte[] salt = Base64.getDecoder().decode(parts[2]);
                byte[] expected = Base64.getDecoder().decode(parts[3]);
                return MessageDigest.isEqual(expected, pbkdf2(password, salt, iterations));
            }
            return verifyLegacy(password, stored);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Spends the same time as a real check. Call it when the account does not exist. */
    public static void verifyDummy(String password) {
        verify(password == null ? "" : password, DUMMY);
    }

    public static boolean needsRehash(String stored) {
        if (stored == null || !stored.startsWith(PREFIX + "$")) {
            return true;
        }
        String[] parts = stored.split("\\$");
        try {
            return parts.length != 4 || Integer.parseInt(parts[1]) < ITERATIONS;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    /** jasypt StrongPasswordEncryptor: base64(salt + SHA-256^100000(salt + NFC(password))). */
    static boolean verifyLegacy(String password, String stored) {
        byte[] decoded = Base64.getDecoder().decode(stored.trim());
        if (decoded.length <= LEGACY_SALT_BYTES) {
            return false;
        }
        byte[] salt = java.util.Arrays.copyOfRange(decoded, 0, LEGACY_SALT_BYTES);
        byte[] expected = java.util.Arrays.copyOfRange(decoded, LEGACY_SALT_BYTES, decoded.length);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            md.update(Normalizer.normalize(password, Normalizer.Form.NFC).getBytes(StandardCharsets.UTF_8));
            byte[] digest = md.digest();
            for (int i = 0; i < LEGACY_ITERATIONS - 1; i++) {
                md.reset();
                digest = md.digest(digest);
            }
            return MessageDigest.isEqual(expected, digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        if (iterations < 1 || iterations > 10_000_000) {
            throw new IllegalArgumentException("Bad iteration count");
        }
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }
}
