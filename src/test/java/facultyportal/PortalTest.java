package facultyportal;

import java.net.ServerSocket;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/** Starts one portal for a test class and loads fresh sample data before each test. */
public abstract class PortalTest {
    protected static TestServer server;

    @BeforeAll
    static void start() throws Exception {
        TestDb.assumeConfigured();
        TestDb.resetSample();
        int port;
        try (ServerSocket s = new ServerSocket(0)) {
            port = s.getLocalPort();
        }
        server = new TestServer(port, TestDb.URL, TestDb.USER, TestDb.PASSWORD);
    }

    @AfterAll
    static void stop() throws Exception {
        if (server != null) {
            server.close();
            server = null;
        }
    }

    @BeforeEach
    void freshData() {
        TestDb.resetSample();
        server.forgetFailedSignIns();
    }

    protected Browser browser() {
        return new Browser(server);
    }

    protected Browser as(String user) {
        Browser b = browser();
        b.signIn(user);
        return b;
    }

    protected static LocalDate today() {
        return LocalDate.now(ZoneId.of("Asia/Kolkata"));
    }

    protected static float taken(int userId, String column) {
        return ((Number) TestDb.scalar("select " + column + " from emp_leave_info where UserID = ?", userId)).floatValue();
    }

    protected static long count(String sql, Object... params) {
        return ((Number) TestDb.scalar(sql, params)).longValue();
    }
}
