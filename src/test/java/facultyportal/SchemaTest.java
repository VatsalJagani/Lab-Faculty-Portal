package facultyportal;

import static org.junit.jupiter.api.Assertions.*;

import facultyportal.db.Database;
import facultyportal.db.DbSettings;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The code and the database agree, for a fresh install and for an upgraded first-version database. */
class SchemaTest {

    @BeforeAll
    static void needsDatabase() {
        TestDb.assumeConfigured();
    }

    private static void validate() {
        try (Database db = new Database(new DbSettings(TestDb.URL, TestDb.USER, TestDb.PASSWORD, 2, true))) {
            assertEquals(Long.valueOf(0), db.inTransaction(s -> s.createNativeQuery(
                    "select count(*) from users where UserName = 'nobody'", Long.class).getSingleResult()));
        }
    }

    @Test
    void freshSchemaMatchesTheCode() {
        TestDb.reset("db/schema.sql");
        validate();
    }

    @Test
    void firstVersionDatabaseUpgradesCleanly() {
        TestDb.reset("src/test/resources/legacy-schema.sql");
        TestDb.update("insert into departments (DepID, DepName, ShortName) values (1, 'Computer', 'ce')");
        TestDb.update("insert into employees (ID, Salutation, FirstName, MiddleName, LastName, BirthDate, JoinDate, DepID, "
                + "Gender, Working, Designation, Category, Type) values (1, 'Dr.', 'A', 'B', 'C', '1980-01-01', "
                + "'2010-01-01', 1, 'F', 1, 'Professor', 'GIA', 'Permanent')");
        TestDb.update("insert into users (UserName, Password, UserID, UserType, Initials) values ('ceabc', 'x', 1, 'admin', 'ABC')");
        TestDb.update("insert into emp_leave_info (UserID, SLTaken, CLTaken, DLTaken, MLTaken) values (1, 0, 2, 0, -1)");
        TestDb.update("insert into emp_leave_request (EmpLeaveID, UserID, LeaveType, ApplyDate, StartDate, EndDate, NoOfDays, "
                + "Reason, AddressDuringLeave, Status) values (1, 1, 1, '2017-01-01', '2017-01-02', '2017-01-02', 1, 'r', 'a', 'pending')");
        runUpgrade();
        runUpgrade(); // running it twice is harmless
        validate();
        assertEquals("Pending", TestDb.scalar("select Status from emp_leave_request"));
        assertEquals(0f, ((Number) TestDb.scalar("select MLTaken from emp_leave_info where UserID = 1")).floatValue());
        assertEquals("utf8mb4", TestDb.scalar("select character_set_name from information_schema.columns "
                + "where table_schema = database() and table_name = 'users' and column_name = 'UserName'"));
        assertEquals(255L, ((Number) TestDb.scalar("select character_maximum_length from information_schema.columns "
                + "where table_schema = database() and table_name = 'users' and column_name = 'Password'")).longValue());
    }

    private static void runUpgrade() {
        try (var c = TestDb.connect(); var st = c.createStatement()) {
            st.execute(java.nio.file.Files.readString(java.nio.file.Path.of("db/upgrade-2027.sql")));
            while (st.getMoreResults() || st.getUpdateCount() != -1) {
                // drain every result of the script
            }
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }
}
