package facultyportal.model;

import java.util.Locale;

/** The {@code UserType} column. The database values are kept from the first version. */
public enum Role {
    /** Head of department: approves leave and manages accounts. */
    HOD("admin"),
    /** Coordinates subject preferences for the department. */
    COORDINATOR("admin_sp"),
    /** Teaching staff. */
    FACULTY("normal"),
    /** Non-teaching staff: can take privilege leave, has no subject preferences. */
    NON_TEACHING("nontech");

    private final String dbValue;

    Role(String dbValue) {
        this.dbValue = dbValue;
    }

    public String dbValue() {
        return dbValue;
    }

    public boolean teaches() {
        return this != NON_TEACHING;
    }

    public static Role fromDb(String value) {
        String v = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        for (Role role : values()) {
            if (role.dbValue.equals(v)) {
                return role;
            }
        }
        return FACULTY;
    }
}
