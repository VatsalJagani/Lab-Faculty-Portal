package facultyportal;

import static org.junit.jupiter.api.Assertions.*;

import facultyportal.model.LeaveKind;
import facultyportal.security.LoginThrottle;
import facultyportal.security.PasswordHasher;
import facultyportal.security.Passwords;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.jasypt.util.password.StrongPasswordEncryptor;
import org.junit.jupiter.api.Test;

/** Tests that need no database. */
class UnitTest {

    @Test
    void newHashesAreSaltedAndVerify() {
        String a = PasswordHasher.hash("correct horse battery");
        String b = PasswordHasher.hash("correct horse battery");
        assertNotEquals(a, b, "a fresh salt each time");
        assertTrue(a.startsWith("pbkdf2_sha256$600000$"));
        assertTrue(PasswordHasher.verify("correct horse battery", a));
        assertFalse(PasswordHasher.verify("correct horse batterY", a));
        assertFalse(PasswordHasher.needsRehash(a));
    }

    @Test
    void firstVersionHashesStillVerify() {
        StrongPasswordEncryptor jasypt = new StrongPasswordEncryptor();
        for (String pw : new String[] {"pass123", "Ünïcödé-пароль", "with space and $ign"}) {
            String legacy = jasypt.encryptPassword(pw);
            assertTrue(PasswordHasher.verify(pw, legacy), pw);
            assertFalse(PasswordHasher.verify(pw + "x", legacy), pw);
            assertTrue(PasswordHasher.needsRehash(legacy));
        }
    }

    @Test
    void brokenStoredValuesNeverVerify() {
        for (String stored : new String[] {null, "", "plain-text", "pbkdf2_sha256$x$y$z", "pbkdf2_sha256$1$$",
                "pbkdf2_sha256$99999999$AAAA$AAAA", "!!!!"}) {
            assertFalse(PasswordHasher.verify("plain-text", stored), String.valueOf(stored));
        }
        assertFalse(PasswordHasher.verify(null, PasswordHasher.hash("x-x-x-x-x-x")));
    }

    @Test
    void passwordRules() {
        assertNotNull(Passwords.problem("short", "cekns"));
        assertNotNull(Passwords.problem("CEKNS-2027-abc", "cekns"));
        assertNotNull(Passwords.problem("x".repeat(129), "cekns"));
        assertNull(Passwords.problem("a-good-password", "cekns"));
        String t = Passwords.temporary();
        assertTrue(t.matches("[a-km-zA-HJ-NP-Z2-9]{5}-[a-km-zA-HJ-NP-Z2-9]{5}-[a-km-zA-HJ-NP-Z2-9]{4}"), t);
        assertNull(Passwords.problem(t, "cekns"));
    }

    private static final class MovableClock extends Clock {
        Instant now = Instant.parse("2026-12-01T10:00:00Z");

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    @Test
    void throttleLocksAfterFiveAndForgetsAfterFifteenMinutes() {
        MovableClock clock = new MovableClock();
        LoginThrottle t = new LoginThrottle(clock);
        for (int i = 0; i < 4; i++) {
            t.failed("Kavya", "10.0.0.1");
        }
        assertFalse(t.isLocked("kavya", "10.0.0.1"));
        t.failed("KAVYA ", "10.0.0.1");
        assertTrue(t.isLocked("kavya", "10.0.0.1"), "user names are matched without case or spaces");
        assertFalse(t.isLocked("kavya", "10.0.0.2"), "another address isn't locked");
        clock.now = clock.now.plus(Duration.ofMinutes(14));
        assertTrue(t.isLocked("kavya", "10.0.0.1"));
        clock.now = clock.now.plus(Duration.ofMinutes(2));
        assertFalse(t.isLocked("kavya", "10.0.0.1"));
        t.failed("rohan", "10.0.0.1");
        t.succeeded("rohan", "10.0.0.1");
        for (int i = 0; i < 4; i++) {
            t.failed("rohan", "10.0.0.1");
        }
        assertFalse(t.isLocked("rohan", "10.0.0.1"), "a good sign-in starts the count again");
    }

    @Test
    void leaveDaysCountBothEnds() {
        LocalDate d = LocalDate.of(2027, 1, 10);
        assertEquals(1, LeaveKind.CASUAL.days(d, d).doubleValue(), 0.001);
        assertEquals(3, LeaveKind.SICK.days(d, d.plusDays(2)).doubleValue(), 0.001);
        assertEquals(0.5, LeaveKind.HALF_CASUAL.days(d, d.plusDays(5)).doubleValue(), 0.001);
        assertEquals(LeaveKind.CASUAL.typeId(), LeaveKind.HALF_CASUAL.typeId(), "half days come out of casual leave");
    }
}
