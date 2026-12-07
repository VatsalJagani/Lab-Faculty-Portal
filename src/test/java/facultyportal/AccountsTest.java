package facultyportal;

import static facultyportal.SampleData.*;
import static org.junit.jupiter.api.Assertions.*;

import facultyportal.security.PasswordHasher;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AccountsTest extends PortalTest {

    @Test
    void changingYourPassword() {
        Browser kavya = as(KAVYA);
        assertTrue(kavya.post("/account/password", "current", "wrong", "next", "a-new-password-1", "repeat", "a-new-password-1")
                .note().contains("Your current password is not right."));
        assertTrue(kavya.post("/account/password", "current", PASSWORD, "next", "short", "repeat", "short")
                .note().contains("at least 10 characters"));
        assertTrue(kavya.post("/account/password", "current", PASSWORD, "next", "cekns-is-me-2027", "repeat", "cekns-is-me-2027")
                .note().contains("can't contain your user name"));
        assertTrue(kavya.post("/account/password", "current", PASSWORD, "next", "a-new-password-1", "repeat", "a-new-password-2")
                .note().contains("don't match"));
        assertTrue(kavya.post("/account/password", "current", PASSWORD, "next", "a-new-password-1", "repeat", "a-new-password-1")
                .note().contains("Your password is changed."));
        assertEquals("/login", browser().signIn(KAVYA).path());
        assertEquals("/", browser().signIn(KAVYA, "a-new-password-1").path());
        String stored = (String) TestDb.scalar("select Password from users where UserName = ?", KAVYA);
        assertFalse(stored.contains("a-new-password-1"));
        assertTrue(PasswordHasher.verify("a-new-password-1", stored));
    }

    @Test
    void headResetsAPasswordInTheirDepartment() {
        Browser hod = as(HOD);
        Browser.Page page = hod.post("/hod/staff/reset", "user", ROHAN);
        String temporary = page.doc().select(".secret").text();
        assertTrue(temporary.matches("[A-Za-z2-9]{5}-[A-Za-z2-9]{5}-[A-Za-z2-9]{4}"), temporary);
        assertEquals("/", browser().signIn(ROHAN, temporary).path());
        assertTrue(hod.get("/hod/staff").doc().select(".secret").isEmpty(), "shown only once");
        assertTrue(hod.post("/hod/staff/reset", "user", IRA).note().contains("No one in your department"));
        assertEquals("/", browser().signIn(IRA).path(), "other departments are untouched");
    }

    @Test
    void headAddsAColleague() {
        Browser hod = as(HOD);
        Browser.Page page = hod.post("/hod/staff/new", "salutation", "Dr.", "first", "Kiran", "middle", "", "last", "Shah",
                "gender", "F", "role", "teaching", "designation", "Associate Professor", "category", "GIA",
                "type", "Permanent", "birthDate", "1985-06-01", "joinDate", "2026-07-01");
        assertEquals("/hod/staff", page.path(), page.html());
        assertTrue(page.note().contains("Account ceks is ready"), page.note());
        String temporary = page.doc().select(".secret").text();
        Browser kiran = browser();
        assertEquals("/", kiran.signIn("ceks", temporary).path());
        assertTrue(kiran.get("/leave/apply").html().contains("value=\"MATERNITY\""));
        assertEquals(1, count("select count(*) from emp_leave_info i join users u on u.UserID = i.UserID where u.UserName = 'ceks'"));

        // The same initials get a number.
        page = hod.post("/hod/staff/new", "salutation", "Mr.", "first", "Karan", "last", "Sinha", "gender", "M",
                "role", "nontech", "designation", "Non-Technical Staff", "category", "SFI", "type", "Visiting",
                "birthDate", "1995-01-01", "joinDate", "2026-01-01");
        assertTrue(page.note().contains("Account ceks2 is ready"), page.note());
        assertEquals("nontech", TestDb.scalar("select UserType from users where UserName = 'ceks2'"));
    }

    @Test
    void newColleagueFormIsChecked() {
        Browser hod = as(HOD);
        String[] base = {"salutation", "Dr.", "first", "Kiran", "last", "Shah", "gender", "F", "role", "teaching",
                "designation", "Associate Professor", "category", "GIA", "type", "Permanent",
                "birthDate", "1985-06-01", "joinDate", "2026-07-01"};
        assertTrue(post(hod, base, "role", "admin").doc().text().contains("Pick teaching or non-teaching staff."),
                "a head can't create another head");
        assertTrue(post(hod, base, "designation", "Dean").doc().text().contains("Pick a designation."));
        assertTrue(post(hod, base, "birthDate", LocalDate.now().minusYears(10).toString()).doc().text()
                .contains("Check the birth date."));
        assertTrue(post(hod, base, "joinDate", "1980-01-01").doc().text().contains("can't be before the birth date"));
        Browser.Page kept = post(hod, base, "first", "");
        assertTrue(kept.doc().text().contains("Fill in the first name."));
        assertEquals("Shah", kept.doc().select("input[name=last]").attr("value"), "the form keeps what was typed");
        assertEquals(7, count("select count(*) from users"));
    }

    private static Browser.Page post(Browser b, String[] base, String field, String value) {
        String[] f = base.clone();
        for (int i = 0; i < f.length; i += 2) {
            if (f[i].equals(field)) {
                f[i + 1] = value;
            }
        }
        return b.post("/hod/staff/new", f);
    }

    @Test
    void staffListShowsOnlyTheDepartment() {
        String text = as(HOD).get("/hod/staff").doc().text();
        assertTrue(text.contains("Rohan"));
        assertFalse(text.contains("Ira"));
    }
}
