package facultyportal;

import static facultyportal.SampleData.*;
import static org.junit.jupiter.api.Assertions.*;

import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

class PreferencesTest extends PortalTest {

    private static long picks(int user) {
        return ((Number) TestDb.scalar("select count(*) from subject_preferences where UserID = ?", user)).longValue();
    }

    @Test
    void facultyPicksSubjectsForTheOpenTerm() {
        Browser rohan = as(ROHAN);
        Document page = rohan.get("/subjects").doc();
        assertTrue(page.text().contains("Open for the odd term"));
        assertTrue(page.select("input[name=subject][value=22]").isEmpty(), "even-term subjects aren't listed");
        assertTrue(page.select("input[name=subject][value=28]").isEmpty(), "subjects not offered aren't listed");
        assertTrue(page.select("input[name=subject][value=16]").hasAttr("checked"), "earlier picks are ticked");
        assertFalse(page.select("input[name=subject][value=47]").isEmpty(), "new GenAI subject is listed");

        Browser.Page saved = rohan.post("/subjects", "subject", "16", "subject", "46", "subject", "47", "subject", "49",
                "slot", "Noon");
        assertTrue(saved.note().contains("Your preferences are saved"), saved.note());
        assertEquals(4, picks(ROHAN_ID));
        assertEquals("Noon", TestDb.scalar("select Slot from slot_preference where UserID = ?", ROHAN_ID));
    }

    @Test
    void choicesAreChecked() {
        Browser rohan = as(ROHAN);
        Browser.Page few = rohan.post("/subjects", "subject", "16", "subject", "17", "slot", "Morning");
        assertTrue(few.doc().text().contains("Pick at least 3 subjects."));
        assertTrue(few.doc().select("input[name=subject][value=17]").hasAttr("checked"), "the form keeps the ticks");
        assertTrue(rohan.post("/subjects", "subject", "16", "subject", "17", "subject", "28", "slot", "Any")
                .doc().text().contains("Pick subjects from this term's list."), "not offered");
        assertTrue(rohan.post("/subjects", "subject", "16", "subject", "17", "subject", "22", "slot", "Any")
                .doc().text().contains("Pick subjects from this term's list."), "wrong term");
        assertTrue(rohan.post("/subjects", "subject", "16", "subject", "17", "subject", "46", "slot", "Evening")
                .doc().text().contains("Pick when you'd like to teach."));
        assertEquals(3, picks(ROHAN_ID), "nothing changed");
    }

    @Test
    void closedWindowStopsChanges() {
        as(COORDINATOR).post("/coordinator/window", "window", "closed");
        Browser rohan = as(ROHAN);
        assertTrue(rohan.get("/subjects").doc().select("button[type=submit]").stream()
                .noneMatch(b -> b.text().contains("Save")), "no save button while closed");
        assertTrue(rohan.post("/subjects", "subject", "16", "subject", "17", "subject", "46", "slot", "Any")
                .doc().text().contains("Preferences are closed right now."));
    }

    @Test
    void coordinatorRunsTheTerm() {
        Browser coord = as(COORDINATOR);
        assertTrue(coord.post("/coordinator/window", "window", "even").note().contains("Saved."));
        assertEquals("even", TestDb.scalar("select SemType from subject_preference_settings where DepID = 1"));
        assertTrue(coord.post("/coordinator/window", "window", "sometimes").note().contains("Pick odd term"));
        assertEquals("1", String.valueOf(TestDb.scalar("select DepID from subject_preference_settings where SemType = 'even'")));
        assertEquals("null", TestDb.scalar("select SemType from subject_preference_settings where DepID = 2"),
                "other departments keep their own window");

        long evenOffered = count("select count(*) from semester_wise_subjects where Offered = 1 and SemNo % 2 = 0");
        // Offer only Database Systems and AI from the odd term.
        assertTrue(coord.post("/coordinator/offered", "term", "odd", "subject", "16", "subject", "26").note()
                .contains("Offered subjects saved."));
        assertEquals(2, count("select count(*) from semester_wise_subjects where Offered = 1 and SemNo % 2 = 1"));
        assertEquals(evenOffered, count("select count(*) from semester_wise_subjects where Offered = 1 and SemNo % 2 = 0"),
                "even-term subjects are left alone");
    }

    @Test
    void reportShowsWhoPickedWhatInThisDepartment() {
        Browser coord = as(COORDINATOR);
        String bySubject = coord.get("/coordinator/report?view=subject&term=odd").doc().text();
        assertTrue(bySubject.contains("GenAI"), bySubject);
        assertTrue(bySubject.contains("KNS"));
        String byFaculty = coord.get("/coordinator/report?view=faculty&term=odd").doc().text();
        assertTrue(byFaculty.contains("RPM"));
        assertFalse(byFaculty.contains("CN"), "even-term picks aren't in the odd report");
        String bySlot = coord.get("/coordinator/report?view=slot&term=odd").doc().text();
        assertTrue(bySlot.contains("Morning"));
        assertFalse(coord.get("/coordinator/report?view=subject&term=odd").doc().text().contains("NDP"),
                "non-teaching staff aren't listed");
    }

    @Test
    void closingTheTermArchivesThisDepartmentOnly() {
        TestDb.update("insert into subject_preferences (UserID, SubID) values (?, 26), (?, 46), (?, 47)", IRA_ID, IRA_ID, IRA_ID);
        Browser.Page done = as(COORDINATOR).post("/coordinator/close-term");
        assertTrue(done.note().contains("Preferences saved under"), done.note());
        assertEquals(0, picks(KAVYA_ID));
        assertEquals(0, picks(ROHAN_ID));
        assertEquals(3, picks(IRA_ID), "IT is untouched");
        assertEquals(6, count("select count(*) from backup_subject_preferences"));
        assertEquals(2, count("select count(*) from backup_slot_preference"));
    }
}
