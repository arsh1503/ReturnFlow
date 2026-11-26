package member3;

import java.time.LocalDate;
import java.util.Locale;

/** Small text-formatting helpers shared by the tracker, dashboard and report. */
public final class Fmt {

    private Fmt() { }

    public static String money(double amount) {
        return String.format(Locale.US, "Rs. %,.2f", amount);
    }

    public static String date(LocalDate d) {
        return d == null ? "-" : d.toString();
    }

    public static String orDash(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }

    /** Cuts text to max characters (adds ".." when shortened) so table columns stay aligned. */
    public static String cut(String s, int max) {
        String t = orDash(s);
        return t.length() <= max ? t : t.substring(0, max - 2) + "..";
    }

    public static String line(char c, int length) {
        return String.valueOf(c).repeat(length);
    }
}
