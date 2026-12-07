package facultyportal.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import facultyportal.model.Account;
import facultyportal.model.CoverSlot;
import facultyportal.model.Department;
import facultyportal.model.Employee;
import facultyportal.model.LeaveBalance;
import facultyportal.model.LeaveRequest;
import facultyportal.model.LeaveType;
import facultyportal.model.PreferenceWindow;
import facultyportal.model.SemesterSubject;
import facultyportal.model.SlotPreference;
import facultyportal.model.Subject;
import facultyportal.model.SubjectPreference;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.Function;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.jpa.HibernatePersistenceConfiguration;

/** The connection pool and Hibernate, set up once when the app starts. */
public final class Database implements AutoCloseable {
    private static final Pattern MARIADB_VERSION = Pattern.compile("(\\d+\\.\\d+\\.\\d+)-MariaDB");
    private final HikariDataSource pool;
    private final SessionFactory sessions;

    public Database(DbSettings settings) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(settings.url());
        config.setUsername(settings.user());
        config.setPassword(settings.password());
        config.setMaximumPoolSize(settings.poolSize());
        config.setPoolName("faculty-portal");
        config.setAutoCommit(false);
        // Each statement sees what other requests have committed, so a row read after taking its lock
        // is the current one (MySQL's default, REPEATABLE READ, would show an older snapshot).
        config.setTransactionIsolation("TRANSACTION_READ_COMMITTED");
        this.pool = new HikariDataSource(config);
        try {
            HibernatePersistenceConfiguration hibernate = new HibernatePersistenceConfiguration("faculty-portal");
            String mariaDb = mariaDbVersion(pool);
            if (mariaDb != null) {
                // XAMPP ships MariaDB, which the MySQL driver reports as "MySQL 5.5.5".
                hibernate.property("jakarta.persistence.database-product-name", "MariaDB")
                        .property("jakarta.persistence.database-product-version", mariaDb);
            }
            this.sessions = hibernate
                    .managedClasses(Account.class, CoverSlot.class, Department.class, Employee.class,
                            LeaveBalance.class, LeaveRequest.class, LeaveType.class, PreferenceWindow.class,
                            SemesterSubject.class, SlotPreference.class, Subject.class, SubjectPreference.class)
                    .property("jakarta.persistence.nonJtaDataSource", pool)
                    .property("hibernate.connection.provider_disables_autocommit", "true")
                    .property("hibernate.hbm2ddl.auto", settings.validateSchema() ? "validate" : "none")
                    .property("hibernate.jdbc.time_zone", "UTC")
                    .createEntityManagerFactory();
        } catch (RuntimeException e) {
            pool.close();
            throw e;
        }
    }

    /** The real version of a MariaDB server, such as "10.11.6", or null for MySQL. */
    static String mariaDbVersion(HikariDataSource pool) {
        try (Connection c = pool.getConnection()) {
            Matcher m = MARIADB_VERSION.matcher(c.getMetaData().getDatabaseProductVersion());
            return m.find() ? m.group(1) : null;
        } catch (SQLException e) {
            throw new IllegalStateException("Can't reach the database: " + e.getMessage(), e);
        }
    }

    /** Runs the work in one transaction, rolled back if it throws. */
    public <T> T inTransaction(Function<Session, T> work) {
        return sessions.fromTransaction(work);
    }

    public void run(Consumer<Session> work) {
        sessions.inTransaction(work);
    }

    @Override
    public void close() {
        sessions.close();
        pool.close();
    }
}
