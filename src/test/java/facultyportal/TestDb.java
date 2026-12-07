package facultyportal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assumptions;

/**
 * The database the tests use. Set FP_TEST_DB_URL, FP_TEST_DB_USER and FP_TEST_DB_PASSWORD
 * (CI does). Without them the database tests are skipped, unless FP_TEST_REQUIRE_DB is set.
 * Every table in that database is dropped and created again, so never point it at real data.
 */
public final class TestDb {
    public static final String URL = env("FP_TEST_DB_URL");
    public static final String USER = env("FP_TEST_DB_USER");
    public static final String PASSWORD = env("FP_TEST_DB_PASSWORD");

    private TestDb() {
    }

    private static String env(String name) {
        String v = System.getProperty(name, System.getenv(name));
        return v == null || v.isBlank() ? null : v;
    }

    public static void assumeConfigured() {
        boolean configured = URL != null && USER != null && PASSWORD != null;
        if (!configured && env("FP_TEST_REQUIRE_DB") != null) {
            throw new IllegalStateException("FP_TEST_REQUIRE_DB is set but FP_TEST_DB_URL/USER/PASSWORD are not");
        }
        Assumptions.assumeTrue(configured, "No test database configured");
    }

    public static Connection connect() throws SQLException {
        String url = URL + (URL.contains("?") ? "&" : "?") + "allowMultiQueries=true";
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    /** Drops every table and loads the given scripts from the repository. */
    public static void reset(String... scripts) {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            List<String> tables = new ArrayList<>();
            try (ResultSet rs = s.executeQuery("show tables")) {
                while (rs.next()) {
                    tables.add(rs.getString(1));
                }
            }
            s.execute("set foreign_key_checks = 0");
            for (String t : tables) {
                s.execute("drop table `" + t.replace("`", "") + "`");
            }
            s.execute("set foreign_key_checks = 1");
            for (String script : scripts) {
                s.execute(Files.readString(Path.of(script), StandardCharsets.UTF_8));
            }
        } catch (SQLException | IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void resetSample() {
        reset("db/schema.sql", "db/sample-data.sql");
    }

    public static Object scalar(String sql, Object... params) {
        try (Connection c = connect(); var ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getObject(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    public static int update(String sql, Object... params) {
        try (Connection c = connect(); var ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
