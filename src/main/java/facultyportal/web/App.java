package facultyportal.web;

import facultyportal.db.Database;
import facultyportal.db.DbSettings;
import facultyportal.security.LoginThrottle;
import facultyportal.service.AccountService;
import facultyportal.service.LeaveService;
import facultyportal.service.PreferenceService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.time.Clock;
import java.time.ZoneId;

/** Everything the pages need, created when the app starts and closed when it stops. */
@WebListener
public final class App implements ServletContextListener {
    static final String ATTRIBUTE = App.class.getName();

    private Database db;
    private AccountService accounts;
    private LeaveService leave;
    private PreferenceService preferences;
    private LoginThrottle throttle;

    public static App from(ServletContext context) {
        return (App) context.getAttribute(ATTRIBUTE);
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        String zone = System.getProperty("FP_TIME_ZONE", System.getenv().getOrDefault("FP_TIME_ZONE", "Asia/Kolkata"));
        Clock clock = Clock.system(ZoneId.of(zone));
        db = new Database(DbSettings.fromEnvironment());
        accounts = new AccountService(db);
        leave = new LeaveService(db, clock);
        preferences = new PreferenceService(db, leave);
        throttle = new LoginThrottle(clock);
        event.getServletContext().setAttribute(ATTRIBUTE, this);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (db != null) {
            db.close();
        }
    }

    public AccountService accounts() { return accounts; }
    public LeaveService leave() { return leave; }
    public PreferenceService preferences() { return preferences; }
    public LoginThrottle throttle() { return throttle; }
}
