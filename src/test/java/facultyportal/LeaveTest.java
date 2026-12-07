package facultyportal;

import static facultyportal.SampleData.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;

class LeaveTest extends PortalTest {

    /** Applies as Kavya with classes covered by the given colleagues, one per day from the start. */
    private Browser.Page apply(Browser b, String kind, LocalDate start, LocalDate end, int... coveredBy) {
        List<String> f = new ArrayList<>(List.of("kind", kind, "start", start.toString(), "end", end.toString(),
                "reason", "Conference talk", "address", "Pune", "remark", ""));
        for (int i = 0; i < coveredBy.length; i++) {
            f.addAll(List.of("slotDate", start.plusDays(i).toString(), "slotTime", "10:30", "slotSemester", "5",
                    "slotDivision", "A", "slotRoom", "204", "slotSubject", "DBS", "slotFaculty",
                    String.valueOf(coveredBy[i])));
        }
        return b.post("/leave/apply", f.toArray(String[]::new));
    }

    private static int lastLeaveId() {
        return ((Number) TestDb.scalar("select max(EmpLeaveID) from emp_leave_request")).intValue();
    }

    private static String slotKey(int leaveId, int faculty) {
        Object[] row = new Object[2];
        row[0] = TestDb.scalar("select Date from load_arrangement where EmpLeaveID = ? and AssignedFaculty = ?", leaveId, faculty);
        row[1] = TestDb.scalar("select Time from load_arrangement where EmpLeaveID = ? and AssignedFaculty = ?", leaveId, faculty);
        return leaveId + "|" + row[0] + "|" + row[1];
    }

    @Test
    void fullJourneyFromRequestToApproval() {
        Browser kavya = as(KAVYA);
        LocalDate start = today().plusDays(7);
        Browser.Page sent = apply(kavya, "CASUAL", start, start.plusDays(1), ROHAN_ID, HOD_ID);
        assertEquals("/leave", sent.path(), sent.note());
        assertTrue(sent.note().contains("Leave request sent"));
        int id = lastLeaveId();
        assertEquals(2.0f, ((Number) TestDb.scalar("select NoOfDays from emp_leave_request where EmpLeaveID = ?", id)).floatValue(),
                "two calendar days, both included");
        assertEquals(1 + 2, taken(KAVYA_ID, "CLTaken"), 0.001);
        assertEquals(2, count("select count(*) from load_arrangement where EmpLeaveID = ?", id));

        // Not yet in the head's queue: classes are not covered.
        Browser hod = as(HOD);
        assertTrue(hod.get("/hod/leave").html().contains("Still arranging class cover"));
        assertTrue(hod.post("/hod/leave/decide", "id", String.valueOf(id), "decision", "approve").note()
                .contains("Every class has to be covered"));

        // Rohan takes his class; the head declines hers.
        Browser rohan = as(ROHAN);
        Browser.Page cover = rohan.get("/cover");
        assertTrue(cover.html().contains("Dr. Kavya Shah"));
        assertTrue(rohan.post("/cover/answer", "slot", slotKey(id, ROHAN_ID), "answer", "accept").note()
                .contains("You're taking that class"));
        assertTrue(hod.post("/cover/answer", "slot", slotKey(id, HOD_ID), "answer", "decline").note().contains("Declined"));
        assertTrue(rohan.post("/cover/answer", "slot", slotKey(id, ROHAN_ID), "answer", "decline").note()
                .contains("already answered"));

        // Kavya asks the coordinator instead, who accepts.
        Browser.Page mine = kavya.get("/leave");
        assertTrue(mine.html().contains("A colleague declined"));
        assertTrue(kavya.post("/leave/reassign", "slot", slotKey(id, HOD_ID), "faculty", String.valueOf(COORDINATOR_ID))
                .note().contains("Asked your colleague"));
        as(COORDINATOR).post("/cover/answer", "slot", slotKey(id, COORDINATOR_ID), "answer", "accept");

        // Now the head can decide.
        Browser.Page queue = hod.get("/hod/leave");
        Element card = queue.doc().select("section.card").first();
        assertNotNull(card);
        assertTrue(card.text().contains("Dr. Kavya Shah"));
        assertTrue(hod.post("/hod/leave/decide", "id", String.valueOf(id), "decision", "approve", "remark", "Enjoy").note()
                .contains("Leave approved"));
        assertEquals("Approved", TestDb.scalar("select Status from emp_leave_request where EmpLeaveID = ?", id));
        assertTrue(kavya.get("/leave").html().contains("Enjoy"));
        // Deciding twice is refused.
        assertTrue(hod.post("/hod/leave/decide", "id", String.valueOf(id), "decision", "reject").note()
                .contains("already been decided"));
        assertEquals(3, taken(KAVYA_ID, "CLTaken"), 0.001, "no refund after a refused second decision");
    }

    @Test
    void leaveWithNoClassesGoesStraightToTheHead() {
        apply(as(KAVYA), "DUTY", today().plusDays(1), today().plusDays(1));
        assertEquals(1, as(HOD).get("/hod/leave").doc().select("form[action$=/hod/leave/decide]").size());
    }

    @Test
    void rejectingGivesTheDaysBack() {
        apply(as(KAVYA), "SICK", today(), today().plusDays(2));
        assertEquals(3, taken(KAVYA_ID, "SLTaken"), 0.001);
        int id = lastLeaveId();
        as(HOD).post("/hod/leave/decide", "id", String.valueOf(id), "decision", "reject", "remark", "Clash with exams");
        assertEquals(0, taken(KAVYA_ID, "SLTaken"), 0.001);
        assertEquals("Rejected", TestDb.scalar("select Status from emp_leave_request where EmpLeaveID = ?", id));
    }

    @Test
    void cancellingGivesTheDaysBackAndWithdrawsTheCoverRequests() {
        Browser kavya = as(KAVYA);
        apply(kavya, "CASUAL", today().plusDays(2), today().plusDays(2), ROHAN_ID);
        int id = lastLeaveId();
        assertEquals(2, taken(KAVYA_ID, "CLTaken"), 0.001);
        assertTrue(kavya.post("/leave/cancel", "id", String.valueOf(id)).note().contains("Request cancelled"));
        assertEquals(1, taken(KAVYA_ID, "CLTaken"), 0.001);
        assertEquals("Cancelled", TestDb.scalar("select Status from load_arrangement where EmpLeaveID = ?", id));
        assertTrue(as(ROHAN).get("/cover").doc().select("button[value=accept]").isEmpty());
        assertTrue(kavya.post("/leave/cancel", "id", String.valueOf(id)).note().contains("Only a pending request"));
    }

    @Test
    void halfDayCountsHalfAndOneDayCountsOne() {
        Browser kavya = as(KAVYA);
        apply(kavya, "HALF_CASUAL", today().plusDays(1), today().plusDays(9));
        assertEquals(1.5f, taken(KAVYA_ID, "CLTaken"), 0.001);
        assertEquals(today().plusDays(1).toString(),
                TestDb.scalar("select EndDate from emp_leave_request where EmpLeaveID = ?", lastLeaveId()).toString(),
                "half a day is one date");
        apply(kavya, "CASUAL", today().plusDays(3), today().plusDays(3));
        assertEquals(2.5f, taken(KAVYA_ID, "CLTaken"), 0.001);
    }

    @Test
    void balanceIsChecked() {
        // Kavya has taken 1 of 12 casual days.
        Browser.Page page = apply(as(KAVYA), "CASUAL", today().plusDays(1), today().plusDays(12));
        assertTrue(page.note().contains("You have 11 days of casual leave left, and this request needs 12."), page.note());
        assertEquals(0, count("select count(*) from emp_leave_request"));
        assertEquals("Conference talk", page.doc().select("input[name=reason]").attr("value"), "form keeps what was typed");
        apply(as(KAVYA), "CASUAL", today().plusDays(1), today().plusDays(11));
        assertEquals(1, count("select count(*) from emp_leave_request"));
    }

    @Test
    void dutyLeaveHasNoLimit() {
        apply(as(KAVYA), "DUTY", today().plusDays(1), today().plusDays(40));
        assertEquals(42, taken(KAVYA_ID, "DLTaken"), 0.001);
    }

    @Test
    void datesAreChecked() {
        Browser kavya = as(KAVYA);
        assertTrue(apply(kavya, "CASUAL", today().minusDays(1), today()).note().contains("can't start in the past"));
        assertTrue(apply(kavya, "CASUAL", today().plusDays(5), today().plusDays(4)).note().contains("can't be before"));
        assertTrue(apply(kavya, "DUTY", today(), today().plusDays(200)).note().contains("at most 180 days"));
        assertTrue(kavya.post("/leave/apply", "kind", "CASUAL", "start", "next week", "reason", "x", "address", "y")
                .note().contains("Pick the first day"));
        assertEquals(0, count("select count(*) from emp_leave_request"));
    }

    @Test
    void leaveTypesFollowTheRules() {
        assertTrue(apply(as(ROHAN), "PRIVILEGE", today().plusDays(1), today().plusDays(1)).note()
                .contains("can't apply for privilege leave"), "privilege leave is for non-teaching staff");
        assertTrue(apply(as(ROHAN), "MATERNITY", today().plusDays(1), today().plusDays(1)).note()
                .contains("can't apply for maternity leave"));
        assertTrue(apply(as(ROHAN), "SOMETHING", today().plusDays(1), today().plusDays(1)).note().contains("Pick a leave type"));
        assertEquals(0, count("select count(*) from emp_leave_request"));
        apply(as(NISHA), "PRIVILEGE", today().plusDays(1), today().plusDays(2));
        apply(as(KAVYA), "MATERNITY", today().plusDays(30), today().plusDays(31));
        assertEquals(2, count("select count(*) from emp_leave_request"));
        assertFalse(as(ROHAN).get("/leave/apply").html().contains("value=\"PRIVILEGE\""));
        assertTrue(as(NISHA).get("/leave/apply").html().contains("value=\"PRIVILEGE\""));
    }

    @Test
    void coverRequestsAreChecked() {
        Browser kavya = as(KAVYA);
        LocalDate d = today().plusDays(4);
        assertTrue(apply(kavya, "CASUAL", d, d, KAVYA_ID).note().contains("Pick a colleague from your department"),
                "not yourself");
        assertTrue(apply(kavya, "CASUAL", d, d, IRA_ID).note().contains("Pick a colleague from your department"),
                "not another department");
        assertTrue(apply(kavya, "CASUAL", d, d, NISHA_ID).note().contains("Pick a colleague from your department"),
                "not non-teaching staff");
        assertTrue(kavya.post("/leave/apply", "kind", "CASUAL", "start", d.toString(), "end", d.toString(),
                "reason", "r", "address", "a", "slotDate", d.plusDays(3).toString(), "slotTime", "09:00",
                "slotSemester", "3", "slotSubject", "DSA", "slotFaculty", String.valueOf(ROHAN_ID))
                .note().contains("has to fall within your leave"));
        assertTrue(kavya.post("/leave/apply", "kind", "CASUAL", "start", d.toString(), "end", d.toString(),
                "reason", "r", "address", "a",
                "slotDate", d.toString(), "slotTime", "09:00", "slotSemester", "3", "slotSubject", "DSA", "slotFaculty", String.valueOf(ROHAN_ID),
                "slotDate", d.toString(), "slotTime", "09:00", "slotSemester", "5", "slotSubject", "OS", "slotFaculty", String.valueOf(HOD_ID))
                .note().contains("same date and time"));
        assertEquals(0, count("select count(*) from emp_leave_request"));
        assertEquals(1, taken(KAVYA_ID, "CLTaken"), 0.001, "nothing was taken from the balance");
    }

    @Test
    void peopleCanOnlyTouchTheirOwnRequests() {
        apply(as(KAVYA), "CASUAL", today().plusDays(3), today().plusDays(3), ROHAN_ID);
        int id = lastLeaveId();
        String key = slotKey(id, ROHAN_ID);
        assertTrue(as(HOD).post("/cover/answer", "slot", key, "answer", "accept").note().contains("wasn't asked of you"));
        assertTrue(as(ROHAN).post("/leave/cancel", "id", String.valueOf(id)).note().contains("isn't yours"));
        assertTrue(as(ROHAN).post("/leave/reassign", "slot", key, "faculty", String.valueOf(HOD_ID)).note()
                .contains("isn't part of your leave"));
        assertTrue(as(IT_HOD).post("/hod/leave/decide", "id", String.valueOf(id), "decision", "reject").note()
                .contains("isn't from your department"));
        assertEquals("Pending", TestDb.scalar("select Status from emp_leave_request where EmpLeaveID = ?", id));
        assertEquals("Pending", TestDb.scalar("select Status from load_arrangement where EmpLeaveID = ?", id));
        assertTrue(as(KAVYA).post("/leave/reassign", "slot", key, "faculty", String.valueOf(HOD_ID)).note()
                .contains("Only a declined class"));
        assertFalse(as(IT_HOD).get("/hod/leave").html().contains("Kavya"), "other departments don't see it");
    }

    @Test
    void historyIsForYourOwnDepartment() {
        apply(as(KAVYA), "DUTY", today().plusDays(2), today().plusDays(2));
        Browser hod = as(HOD);
        assertTrue(hod.get("/hod/history?user=" + KAVYA).html().contains("Conference talk"));
        assertTrue(as(IT_HOD).get("/hod/history?user=" + KAVYA).note().contains("Pick someone from your department"));
    }

    @Test
    void newYearSavesThisDepartmentsRecordsAndResetsBalances() {
        apply(as(KAVYA), "CASUAL", today().plusDays(2), today().plusDays(2), ROHAN_ID);
        apply(as(IRA), "DUTY", today().plusDays(2), today().plusDays(2));
        Browser hod = as(HOD);
        assertTrue(hod.get("/hod/year-end").html().contains("1 request is still pending"));
        Browser.Page done = hod.post("/hod/year-end");
        String label = today().getYear() + "-" + (today().getMonthValue() >= 8 ? "odd" : "even");
        assertTrue(done.note().contains(label), done.note());
        assertEquals(0, taken(KAVYA_ID, "CLTaken"), 0.001);
        assertEquals(1, count("select count(*) from backup_emp_leave_request where Year = ? and UserID = ?", label, KAVYA_ID));
        assertEquals(1, count("select count(*) from backup_load_arrangement where Year = ?", label));
        assertEquals(1, count("select count(*) from emp_leave_request where UserID = ?", IRA_ID), "IT is untouched");
        assertEquals(0, count("select count(*) from emp_leave_request where UserID = ?", KAVYA_ID));
        Browser.Page past = as(KAVYA).get("/leave?term=" + label);
        assertTrue(past.html().contains("Earlier terms"));
        assertTrue(past.html().contains("Conference talk"));
    }

    @Test
    void twoRequestsAtOnceCantOverdrawTheBalance() throws Exception {
        TestDb.update("update emp_leave_info set CLTaken = 10 where UserID = ?", KAVYA_ID);
        Browser kavya = as(KAVYA);
        var pool = java.util.concurrent.Executors.newFixedThreadPool(4);
        List<java.util.concurrent.Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            int offset = i;
            futures.add(pool.submit(() -> apply(kavya, "CASUAL", today().plusDays(2 + offset * 3),
                    today().plusDays(3 + offset * 3))));
        }
        for (var f : futures) {
            f.get();
        }
        pool.shutdown();
        assertEquals(1, count("select count(*) from emp_leave_request"), "only one 2-day request fits in 2 days left");
        assertEquals(12, taken(KAVYA_ID, "CLTaken"), 0.001);
    }
}
