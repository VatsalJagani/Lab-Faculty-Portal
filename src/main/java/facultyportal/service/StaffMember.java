package facultyportal.service;

import facultyportal.model.Role;

public record StaffMember(String userName, String initials, String firstName, String lastName, String salutation,
        String userType) {

    public String getUserName() { return userName; }
    public String getInitials() { return initials; }

    public String getName() {
        return ((salutation == null ? "" : salutation + " ") + firstName + " " + (lastName == null ? "" : lastName)).strip();
    }

    public String getRole() {
        return switch (Role.fromDb(userType)) {
            case HOD -> "Head of department";
            case COORDINATOR -> "Subject coordinator";
            case FACULTY -> "Teaching staff";
            case NON_TEACHING -> "Non-teaching staff";
        };
    }
}
