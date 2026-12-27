package library;

import java.util.Locale;

/** Formats cents for people. */
public final class MoneyFormat {

    private MoneyFormat() {
    }

    public static String format(long cents) {
        return String.format(Locale.ROOT, "%d.%02d", cents / 100, cents % 100);
    }
}
