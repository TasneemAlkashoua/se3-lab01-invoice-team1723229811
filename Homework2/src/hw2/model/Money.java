package hw2.model;

import java.util.Locale;

/**
 * Small helper that formats amounts the same way on every machine.
 * Locale.US is used on purpose: on a computer whose language is Arabic,
 * String.format could otherwise print Arabic-Indic digits or a comma
 * instead of a decimal point, and the console output would look different.
 */
public final class Money {

    private Money() {
        // utility class, no instances
    }

    /** Example: 1200.0 -> "$1200.00" */
    public static String format(double amount) {
        return String.format(Locale.US, "$%.2f", amount);
    }

    /** Example: 1200.0 -> "1200.00" (no currency sign) */
    public static String plain(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}
