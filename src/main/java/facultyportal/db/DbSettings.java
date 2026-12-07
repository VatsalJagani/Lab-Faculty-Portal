package facultyportal.db;

/**
 * Where the database is. Each value comes from a Java system property, then an environment
 * variable, then a default for a local MySQL:
 *
 * <ul>
 *   <li>{@code FP_DB_URL} (default {@code jdbc:mysql://localhost:3306/faculty_portal})</li>
 *   <li>{@code FP_DB_USER} (default {@code faculty_portal})</li>
 *   <li>{@code FP_DB_PASSWORD} (no default; required)</li>
 * </ul>
 */
public record DbSettings(String url, String user, String password, int poolSize, boolean validateSchema) {

    public static DbSettings fromEnvironment() {
        String password = value("FP_DB_PASSWORD", null);
        if (password == null) {
            throw new IllegalStateException("Set FP_DB_PASSWORD (and FP_DB_URL, FP_DB_USER) before starting the portal.");
        }
        return new DbSettings(
                value("FP_DB_URL", "jdbc:mysql://localhost:3306/faculty_portal"),
                value("FP_DB_USER", "faculty_portal"),
                password,
                Integer.parseInt(value("FP_DB_POOL_SIZE", "10")),
                Boolean.parseBoolean(value("FP_DB_VALIDATE", "false")));
    }

    private static String value(String name, String fallback) {
        String v = System.getProperty(name);
        if (v == null || v.isBlank()) {
            v = System.getenv(name);
        }
        return v == null || v.isBlank() ? fallback : v;
    }
}
