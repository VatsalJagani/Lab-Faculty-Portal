package facultyportal.model;

import java.util.Locale;

/** Odd terms teach semesters 1, 3, 5...; even terms teach 2, 4, 6... */
public enum Term {
    ODD, EVEN;

    public String dbValue() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String getLabel() {
        return this == ODD ? "Odd term" : "Even term";
    }

    public String getValue() {
        return dbValue();
    }

    public boolean includes(int semNo) {
        return semNo % 2 == (this == ODD ? 1 : 0);
    }

    /** Returns null for anything that is not "odd" or "even", which means closed. */
    public static Term parse(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "odd" -> ODD;
            case "even" -> EVEN;
            default -> null;
        };
    }
}
