package facultyportal.model;

/** Status strings stored in the database, kept from the first version. */
public final class LeaveStatus {
    public static final String PENDING = "Pending";
    public static final String APPROVED = "Approved";
    public static final String REJECTED = "Rejected";
    public static final String CANCELLED = "Cancelled";

    private LeaveStatus() {
    }
}
