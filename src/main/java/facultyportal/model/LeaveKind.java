package facultyportal.model;

import java.math.BigDecimal;

/** The leave types a person can apply for. Ids match the {@code leave_info} table. */
public enum LeaveKind {
    CASUAL(1, "Casual leave"),
    HALF_CASUAL(1, "Half-day casual leave"),
    SICK(2, "Sick leave"),
    DUTY(3, "Duty leave"),
    PRIVILEGE(4, "Privilege leave"),
    MATERNITY(5, "Maternity leave");

    private final int typeId;
    private final String label;

    LeaveKind(int typeId, String label) {
        this.typeId = typeId;
        this.label = label;
    }

    public int typeId() { return typeId; }
    public String label() { return label; }
    public String getLabel() { return label; }
    public String getName() { return name(); }

    /** Days counted for a request from {@code start} to {@code end}, both included. */
    public BigDecimal days(java.time.LocalDate start, java.time.LocalDate end) {
        if (this == HALF_CASUAL) {
            return new BigDecimal("0.5");
        }
        return BigDecimal.valueOf(java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1);
    }

    public static String nameOf(int typeId) {
        for (LeaveKind kind : values()) {
            if (kind.typeId == typeId && kind != HALF_CASUAL) {
                return kind.label;
            }
        }
        return "Leave";
    }
}
