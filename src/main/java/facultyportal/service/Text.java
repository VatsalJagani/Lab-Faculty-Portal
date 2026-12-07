package facultyportal.service;

/** Small checks for form input. */
public final class Text {
    private Text() {
    }

    /** Trimmed value, or an error naming the field when it is empty or too long. */
    public static String required(String value, String field, int max) {
        String v = value == null ? "" : value.strip();
        if (v.isEmpty()) {
            throw new UserError("Fill in " + field + ".");
        }
        if (v.length() > max) {
            throw new UserError(capitalize(field) + " can be at most " + max + " characters.");
        }
        return v;
    }

    public static String optional(String value, String field, int max) {
        String v = value == null ? "" : value.strip();
        if (v.length() > max) {
            throw new UserError(capitalize(field) + " can be at most " + max + " characters.");
        }
        return v;
    }

    public static int number(String value, String field) {
        try {
            return Integer.parseInt(value == null ? "" : value.strip());
        } catch (NumberFormatException e) {
            throw new UserError("Pick " + field + ".");
        }
    }

    public static java.time.LocalDate date(String value, String field) {
        try {
            return java.time.LocalDate.parse(value == null ? "" : value.strip());
        } catch (java.time.format.DateTimeParseException e) {
            throw new UserError("Pick " + field + ".");
        }
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
