package com.blooddonation.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Date/time utility helpers.
 */
public class DateUtils {

    public static final DateTimeFormatter DATE_FMT     = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateUtils() {}

    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FMT) : "N/A";
    }

    public static String formatDateTime(LocalDateTime dt) {
        return dt != null ? dt.format(DATETIME_FMT) : "N/A";
    }

    public static LocalDate parseDate(String s) {
        return s != null && !s.isBlank() ? LocalDate.parse(s.trim(), DATE_FMT) : null;
    }

    public static boolean canDonateAgain(LocalDate lastDonationDate) {
        if (lastDonationDate == null) return true;
        return ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now()) >= 90;
    }

    public static long daysSinceLastDonation(LocalDate lastDonationDate) {
        if (lastDonationDate == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now());
    }

    public static LocalDateTime now() {
        return LocalDateTime.now();
    }
}
