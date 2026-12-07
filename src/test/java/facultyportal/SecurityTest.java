package facultyportal;

import static facultyportal.SampleData.*;
import static org.junit.jupiter.api.Assertions.*;

import facultyportal.security.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SecurityTest extends PortalTest {

    @ParameterizedTest
    @ValueSource(strings = {"/", "/leave", "/leave/apply", "/cover", "/subjects", "/hod/leave", "/hod/staff",
            "/coordinator/window", "/account/password",
            // The first version let these through because the URL "contained doLogin" or "login".
            "/hod/staff;doLogin", "/hod/staff;login", "/hod/staff/?login", "/leave;jsessionid=x"})
    void signedOutPeopleGoToTheSignInPage(String path) {
        Browser.Page page = browser().get(path);
        assertEquals("/login", page.path(), path);
        assertTrue(page.html().contains("Sign in"));
    }

    @Test
    void signedOutPostsChangeNothing() {
        Browser b = browser();
        String token = b.csrf();
        var response = b.raw("POST", "/hod/staff/reset", Browser.form("user", KAVYA, "csrf", token));
        assertEquals(401, response.statusCode());
    }

    @Test
    void pagesInsideWebInfCantBeOpened() {
        Browser b = as(HOD);
        assertEquals(404, b.get("/WEB-INF/views/home.jsp").status());
        assertEquals(404, b.get("/WEB-INF/web.xml").status());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/hod/leave", "/hod/history", "/hod/staff", "/hod/staff/new", "/hod/year-end",
            "/HOD/staff/../staff", "/coordinator/window", "/coordinator/report"})
    void facultyCantOpenHeadOrCoordinatorPages(String path) {
        Browser.Page page = as(KAVYA).get(path);
        assertTrue(page.status() == 403 || page.status() == 404, path + " gave " + page.status());
    }

    @Test
    void nonTeachingStaffHaveNoSubjectPreferences() {
        assertEquals(403, as(NISHA).get("/subjects").status());
        assertEquals(200, as(KAVYA).get("/subjects").status());
    }

    @Test
    void headOfDepartmentIsNotTheCoordinator() {
        assertEquals(403, as(HOD).get("/coordinator/window").status());
        assertEquals(200, as(COORDINATOR).get("/coordinator/window").status());
    }

    @Test
    void postsWithoutTheFormTokenAreRefused() {
        Browser b = as(KAVYA);
        Browser.Page page = b.postRaw("/account/password", "current", PASSWORD, "next", "another-password-1",
                "repeat", "another-password-1");
        assertTrue(page.note().contains("open too long"));
        assertNotNull(as(KAVYA).get("/").html());
        assertTrue(browser().signIn(KAVYA).path().equals("/"), "password must be unchanged");

        Browser hod = as(HOD);
        hod.postRaw("/hod/staff/reset", "user", KAVYA, "csrf", "wrong");
        assertEquals("/", browser().signIn(KAVYA).path());
    }

    @Test
    void signInChangesTheSessionId() {
        Browser b = browser();
        b.get("/login");
        String before = b.sessionId();
        b.signIn(KAVYA);
        assertNotNull(before);
        assertNotEquals(before, b.sessionId());
    }

    @Test
    void signOutEndsTheSession() {
        Browser b = as(KAVYA);
        assertEquals("/", b.get("/").path());
        b.post("/logout");
        assertEquals("/login", b.get("/leave").path());
    }

    @Test
    void responsesCarryBrowserProtections() {
        Browser.Page page = as(KAVYA).get("/");
        var h = page.headers();
        assertTrue(h.firstValue("Content-Security-Policy").orElse("").contains("default-src 'self'"));
        assertTrue(h.firstValue("Content-Security-Policy").orElse("").contains("frame-ancestors 'none'"));
        assertEquals("nosniff", h.firstValue("X-Content-Type-Options").orElse(""));
        assertEquals("no-store", h.firstValue("Cache-Control").orElse(""));
        var cookie = browser().raw("GET", "/login", null).headers().firstValue("Set-Cookie").orElse("");
        assertTrue(cookie.contains("HttpOnly"), cookie);
        assertTrue(cookie.contains("SameSite=Lax"), cookie);
    }

    @Test
    void pagesHaveNoInlineScriptsOrStyles() {
        Browser b = as(HOD);
        for (String path : new String[] {"/", "/leave", "/leave/apply", "/cover", "/hod/leave", "/hod/staff", "/hod/staff/new"}) {
            var doc = b.get(path).doc();
            assertTrue(doc.select("script:not([src])").isEmpty(), path);
            assertTrue(doc.select("[style]").isEmpty(), path);
            assertTrue(doc.select("[onclick], [onsubmit], [onchange]").isEmpty(), path);
        }
    }

    @Test
    void wrongPasswordsAreSlowedDown() {
        Browser b = browser();
        for (int i = 0; i < 5; i++) {
            assertTrue(b.signIn(KAVYA, "wrong-" + i).doc().text().contains("don't match"));
        }
        Browser.Page locked = b.signIn(KAVYA);
        assertEquals("/login", locked.path());
        assertTrue(locked.html().contains("Too many wrong passwords"));
        // Another account is not affected.
        assertEquals("/", b.signIn(ROHAN).path());
    }

    @Test
    void unknownUserAndWrongPasswordLookTheSame() {
        String unknown = browser().signIn("nobody", "whatever-123").doc().select(".note").text();
        String wrong = browser().signIn(KAVYA, "whatever-123").doc().select(".note").text();
        assertEquals(unknown, wrong);
    }

    @Test
    void passwordsFromTheFirstVersionStillWorkAndAreUpgraded() {
        String legacy = new org.jasypt.util.password.StrongPasswordEncryptor().encryptPassword("old-password-2017");
        TestDb.update("update users set Password = ? where UserName = ?", legacy, ROHAN);
        assertEquals("/", browser().signIn(ROHAN, "old-password-2017").path());
        String stored = (String) TestDb.scalar("select Password from users where UserName = ?", ROHAN);
        assertTrue(stored.startsWith("pbkdf2_sha256$600000$"), stored);
        assertTrue(PasswordHasher.verify("old-password-2017", stored));
        assertEquals("/", browser().signIn(ROHAN, "old-password-2017").path());
    }

    @Test
    void textPeopleTypeIsShownAsTextNotRunAsCode() {
        String evil = "<script>alert(1)</script><img src=x onerror=alert(2)>";
        Browser kavya = as(KAVYA);
        kavya.post("/leave/apply", "kind", "DUTY", "start", today().plusDays(3).toString(),
                "end", today().plusDays(3).toString(), "reason", evil, "address", evil, "remark", evil);
        for (Browser.Page page : new Browser.Page[] {kavya.get("/leave"), as(HOD).get("/hod/leave")}) {
            assertFalse(page.html().contains("<script>alert"), page.path());
            assertFalse(page.html().contains("<img src=x"), page.path());
            assertTrue(page.html().contains("&lt;script&gt;"), page.path());
        }
        // Errors repeat what was typed back into the form, escaped.
        Browser.Page form = kavya.post("/leave/apply", "kind", "CASUAL", "start", "\"><script>x</script>",
                "reason", "\"><b>hi</b>", "address", "a");
        assertFalse(form.html().contains("\"><b>hi</b>"));
        assertEquals("\"><b>hi</b>", form.doc().select("input[name=reason]").attr("value"));
    }

    @Test
    void errorsDontShowInternals() {
        Browser.Page page = as(KAVYA).post("/leave/cancel", "id", "not-a-number");
        assertFalse(page.html().contains("Exception"));
        assertFalse(page.html().contains("at facultyportal"));
        assertTrue(page.note().contains("Pick a request"));
    }
}
