package com.codequest.app.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DateHelper {
    private DateHelper() {}

    public static String today() {
        return LocalDate.now().toString();
    }

    public static String weekStart() {
        return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString();
    }

    /** ISO dates for the last n days, oldest first, ending today. */
    public static List<String> lastDays(int n) {
        List<String> out = new ArrayList<>();
        LocalDate d = LocalDate.now().minusDays(n - 1L);
        for (int i = 0; i < n; i++) {
            out.add(d.toString());
            d = d.plusDays(1);
        }
        return out;
    }

    public static String shortDay(String iso) {
        return LocalDate.parse(iso).getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.getDefault());
    }
}
