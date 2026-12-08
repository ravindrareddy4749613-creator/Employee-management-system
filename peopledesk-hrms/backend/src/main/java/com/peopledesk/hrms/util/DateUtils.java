package com.peopledesk.hrms.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class DateUtils {

    private DateUtils() {
    }

    /** Counts Monday-Friday days from {@code from} to {@code to}, both included. */
    public static int countWeekdays(LocalDate from, LocalDate to) {
        int count = 0;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            DayOfWeek day = d.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                count++;
            }
        }
        return count;
    }

    /** The last {@code count} months, oldest first, ending with the current month. */
    public static List<YearMonth> lastMonths(int count) {
        YearMonth now = YearMonth.now();
        List<YearMonth> months = new ArrayList<>();
        for (int i = count - 1; i >= 0; i--) {
            months.add(now.minusMonths(i));
        }
        return months;
    }
}
