package facultyportal.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** EL functions for the pages (see WEB-INF/fp.tld). */
public final class Format {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.ENGLISH);

    private Format() {
    }

    public static String date(LocalDate date) {
        return date == null ? "" : DAY.format(date);
    }

    /** 1.0 becomes "1", 0.5 stays "0.5". */
    public static String days(Number value) {
        if (value == null) {
            return "";
        }
        return new BigDecimal(value.toString()).stripTrailingZeros().toPlainString();
    }

    /** "1 day", "2.5 days". */
    public static String dayCount(Number value) {
        String n = days(value);
        return n + ("1".equals(n) ? " day" : " days");
    }
}
