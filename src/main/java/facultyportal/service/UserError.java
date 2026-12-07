package facultyportal.service;

/** A problem the person can fix. The message is shown on the page as is. */
public class UserError extends RuntimeException {
    public UserError(String message) {
        super(message, null, false, false);
    }
}
