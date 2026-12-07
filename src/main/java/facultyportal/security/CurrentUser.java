package facultyportal.security;

import facultyportal.model.Role;
import java.io.Serializable;

/** Who is signed in. Kept in the session. */
public record CurrentUser(int userId, String userName, Role role, int departmentId, String gender,
        String displayName, String initials) implements Serializable {

    public static final String ATTRIBUTE = "user";

    public boolean isHod() { return role == Role.HOD; }
    public boolean isCoordinator() { return role == Role.COORDINATOR; }
    public boolean isTeaching() { return role.teaches(); }
    public boolean isFemale() { return "F".equalsIgnoreCase(gender); }

    // Getters for the pages (EL reads bean-style names).
    public String getDisplayName() { return displayName; }
    public String getUserName() { return userName; }
    public String getInitials() { return initials; }
    public boolean getHod() { return isHod(); }
    public boolean getCoordinator() { return isCoordinator(); }
    public boolean getTeaching() { return isTeaching(); }
    public boolean getFemale() { return isFemale(); }
    public boolean getNonTeaching() { return !isTeaching(); }
}
