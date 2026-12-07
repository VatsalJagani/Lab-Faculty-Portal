package facultyportal;

/**
 * Runs the portal on http://127.0.0.1:8080 for trying it out:
 *
 * <pre>
 * FP_DB_URL=jdbc:mysql://localhost:3306/faculty_portal FP_DB_USER=... FP_DB_PASSWORD=... \
 *   mvn -q test-compile exec:exec
 * </pre>
 */
public final class DevServer {
    private DevServer() {
    }

    public static void main(String[] args) throws Exception {
        String password = System.getenv("FP_DB_PASSWORD");
        if (password == null) {
            System.err.println("Set FP_DB_URL, FP_DB_USER and FP_DB_PASSWORD first.");
            System.exit(2);
        }
        try (TestServer server = new TestServer(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")),
                System.getenv().getOrDefault("FP_DB_URL", "jdbc:mysql://localhost:3306/faculty_portal"),
                System.getenv().getOrDefault("FP_DB_USER", "faculty_portal"), password)) {
            System.out.println("Faculty Portal is running at " + server.url("/"));
            Thread.currentThread().join();
        }
    }
}
