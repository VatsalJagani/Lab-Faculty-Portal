package facultyportal.model;

/** Semester numbers 1 to 8 are B.Tech., 9 and up are M.Tech., as in the first version. */
public final class Semesters {
    private Semesters() {
    }

    public static String label(int semNo) {
        return semNo > 8 ? "M.Tech. " + (semNo - 8) : "B.Tech. " + semNo;
    }

    public static boolean valid(int semNo) {
        return semNo >= 1 && semNo <= 12;
    }
}
