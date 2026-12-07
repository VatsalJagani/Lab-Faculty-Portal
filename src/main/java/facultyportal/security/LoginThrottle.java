package facultyportal.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Slows down password guessing: after {@value #MAX_FAILURES} wrong passwords for one user name
 * from one address, that pair has to wait {@link #LOCK} before trying again.
 */
public final class LoginThrottle {
    public static final int MAX_FAILURES = 5;
    public static final Duration LOCK = Duration.ofMinutes(15);
    private static final int MAX_ENTRIES = 50_000;

    private record Attempts(int failures, Instant last) {
    }

    private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginThrottle(Clock clock) {
        this.clock = clock;
    }

    private static String key(String userName, String address) {
        return (userName == null ? "" : userName.trim().toLowerCase(Locale.ROOT)) + "|" + address;
    }

    public boolean isLocked(String userName, String address) {
        Attempts a = attempts.get(key(userName, address));
        if (a == null || a.failures() < MAX_FAILURES) {
            return false;
        }
        if (a.last().plus(LOCK).isBefore(clock.instant())) {
            attempts.remove(key(userName, address));
            return false;
        }
        return true;
    }

    public void failed(String userName, String address) {
        if (attempts.size() > MAX_ENTRIES) {
            Instant cutoff = clock.instant().minus(LOCK);
            attempts.values().removeIf(a -> a.last().isBefore(cutoff));
        }
        Instant now = clock.instant();
        attempts.merge(key(userName, address), new Attempts(1, now),
                (old, x) -> new Attempts(old.failures() + 1, now));
    }

    public void succeeded(String userName, String address) {
        attempts.remove(key(userName, address));
    }

    /** Forgets every failed attempt, for example after a password reset for everyone or in tests. */
    public void clear() {
        attempts.clear();
    }
}
