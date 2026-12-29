package com.smartbiz.smartbiz_backend.util;

import com.smartbiz.smartbiz_backend.enums.ReportPeriod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;

/** Splits a report period into time buckets, oldest first; the last one contains today. */
public final class PeriodUtils {

    public record Bucket(String label, LocalDateTime start, LocalDateTime end) {
    }

    private PeriodUtils() {
    }

    public static List<Bucket> buckets(ReportPeriod period) {
        LocalDate today = LocalDate.now();
        return switch (period) {
            case WEEKLY -> build(4, "dd MMM", i -> today.minusDays(6).minusWeeks(i), d -> d.plusWeeks(1));
            case MONTHLY -> build(6, "MMM", i -> today.withDayOfMonth(1).minusMonths(i), d -> d.plusMonths(1));
            case YEARLY -> build(4, "yyyy", i -> today.withDayOfYear(1).minusYears(i), d -> d.plusYears(1));
        };
    }

    /** Percentage change from previous to current, to one decimal place. */
    public static double percentChange(double current, double previous) {
        if (previous == 0) return current == 0 ? 0 : 100;
        return Math.round((current - previous) / previous * 1000) / 10.0;
    }

    private static List<Bucket> build(int count, String format,
                                      IntFunction<LocalDate> startOf, UnaryOperator<LocalDate> next) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format, Locale.ENGLISH);
        return IntStream.iterate(count - 1, i -> i >= 0, i -> i - 1)
                .mapToObj(startOf)
                .map(d -> new Bucket(d.format(formatter), d.atStartOfDay(), next.apply(d).atStartOfDay()))
                .toList();
    }
}
