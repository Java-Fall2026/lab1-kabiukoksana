package ua.carrental.util;

import java.util.Locale;

class FormatHelper {

    private FormatHelper() {
    }

    static String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    static String capitalize(String value) {
        String text = value.trim().toLowerCase(Locale.ROOT);

        if (text.isEmpty()) {
            return text;
        }

        return text.substring(0, 1).toUpperCase(Locale.ROOT)
                + text.substring(1);
    }

    static String formatMoney(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
