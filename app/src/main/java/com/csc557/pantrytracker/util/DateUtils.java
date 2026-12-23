package com.csc557.pantrytracker.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Converts dates between the database format (2026-12-15) and the screen format (15 Dec 2026).
 * java.time works on minSdk 26 without extra setup.
 */
public final class DateUtils {

    // Locale.ENGLISH keeps month names in English even on a phone set to Malay.
    private static final DateTimeFormatter DB_FORMAT =
            DateTimeFormatter.ofPattern(Constants.DB_DATE_FORMAT, Locale.ENGLISH);
    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern(Constants.DISPLAY_DATE_FORMAT, Locale.ENGLISH);

    private DateUtils() {
    }

    /** Builds the text saved in SQLite. month is 1 to 12 (DatePicker gives 0 to 11, so add 1 first). */
    public static String toDbDate(int year, int month, int dayOfMonth) {
        return LocalDate.of(year, month, dayOfMonth).format(DB_FORMAT);
    }

    /** "2026-12-15" -> LocalDate, used to open the DatePicker on the saved date. */
    public static LocalDate parseDbDate(String dbDate) {
        return LocalDate.parse(dbDate, DB_FORMAT);
    }

    /** "2026-12-15" -> "15 Dec 2026" for the screen. */
    public static String toDisplayDate(String dbDate) {
        if (dbDate == null || dbDate.isEmpty()) {
            return "";
        }
        try {
            return parseDbDate(dbDate).format(DISPLAY_FORMAT);
        } catch (DateTimeParseException e) {
            return dbDate;
        }
    }
}
