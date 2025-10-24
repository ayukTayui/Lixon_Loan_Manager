package com.ledger.utils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.logging.Logger;

/**
 * Utility class for date and time operations.
 * Provides formatting, parsing, and calculation utilities.
 */
public class DateUtils {
    
    private static final Logger logger = Logger.getLogger(DateUtils.class.getName());
    
    // Common date formatters
    public static final DateTimeFormatter DEFAULT_DATE_FORMAT = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public static final DateTimeFormatter DISPLAY_DATE_FORMAT = 
            DateTimeFormatter.ofPattern("MMM dd, yyyy");
    
    public static final DateTimeFormatter SHORT_DATE_FORMAT = 
            DateTimeFormatter.ofPattern("MM/dd/yyyy");
    
    public static final DateTimeFormatter DEFAULT_DATETIME_FORMAT = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static final DateTimeFormatter DISPLAY_DATETIME_FORMAT = 
            DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");
    
    public static final DateTimeFormatter TIME_FORMAT = 
            DateTimeFormatter.ofPattern("HH:mm:ss");
    
    /**
     * Formats a LocalDate to default format (yyyy-MM-dd)
     */
    public static String formatDate(LocalDate date) {
        if (date == null) return "N/A";
        return date.format(DEFAULT_DATE_FORMAT);
    }
    
    /**
     * Formats a LocalDate to display format (MMM dd, yyyy)
     */
    public static String formatDateDisplay(LocalDate date) {
        if (date == null) return "N/A";
        return date.format(DISPLAY_DATE_FORMAT);
    }
    
    /**
     * Formats a LocalDate with custom format
     */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null) return "N/A";
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return date.format(formatter);
        } catch (Exception e) {
            logger.warning("Invalid date format pattern: " + pattern);
            return formatDate(date);
        }
    }
    
    /**
     * Formats a LocalDateTime to default format
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "N/A";
        return dateTime.format(DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * Formats a LocalDateTime to display format
     */
    public static String formatDateTimeDisplay(LocalDateTime dateTime) {
        if (dateTime == null) return "N/A";
        return dateTime.format(DISPLAY_DATETIME_FORMAT);
    }
    
    /**
     * Parses a date string in default format
     */
    public static LocalDate parseDate(String dateStr) throws DateTimeParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(dateStr, DEFAULT_DATE_FORMAT);
    }
    
    /**
     * Parses a date string with custom format
     */
    public static LocalDate parseDate(String dateStr, String pattern) throws DateTimeParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return LocalDate.parse(dateStr, formatter);
    }
    
    /**
     * Parses a date string trying multiple common formats
     */
    public static LocalDate parseDateFlexible(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        
        DateTimeFormatter[] formatters = {
            DEFAULT_DATE_FORMAT,
            SHORT_DATE_FORMAT,
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ISO_LOCAL_DATE
        };
        
        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException e) {
                // Try next format
            }
        }
        
        throw new DateTimeParseException("Unable to parse date: " + dateStr, dateStr, 0);
    }
    
    /**
     * Parses a datetime string
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) throws DateTimeParseException {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateTimeStr, DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * Checks if a date is in the past
     */
    public static boolean isPast(LocalDate date) {
        if (date == null) return false;
        return date.isBefore(LocalDate.now());
    }
    
    /**
     * Checks if a date is in the future
     */
    public static boolean isFuture(LocalDate date) {
        if (date == null) return false;
        return date.isAfter(LocalDate.now());
    }
    
    /**
     * Checks if a date is today
     */
    public static boolean isToday(LocalDate date) {
        if (date == null) return false;
        return date.equals(LocalDate.now());
    }
    
    /**
     * Checks if a date is overdue
     */
    public static boolean isOverdue(LocalDate dueDate) {
        if (dueDate == null) return false;
        return dueDate.isBefore(LocalDate.now());
    }
    
    /**
     * Calculates days between two dates
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) return 0;
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
    
    /**
     * Calculates months between two dates
     */
    public static long monthsBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) return 0;
        return ChronoUnit.MONTHS.between(startDate, endDate);
    }
    
    /**
     * Calculates years between two dates
     */
    public static long yearsBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) return 0;
        return ChronoUnit.YEARS.between(startDate, endDate);
    }
    
    /**
     * Adds days to a date
     */
    public static LocalDate addDays(LocalDate date, long days) {
        if (date == null) return null;
        return date.plusDays(days);
    }
    
    /**
     * Adds months to a date
     */
    public static LocalDate addMonths(LocalDate date, long months) {
        if (date == null) return null;
        return date.plusMonths(months);
    }
    
    /**
     * Adds years to a date
     */
    public static LocalDate addYears(LocalDate date, long years) {
        if (date == null) return null;
        return date.plusYears(years);
    }
    
    /**
     * Gets the start of current month
     */
    public static LocalDate getStartOfMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }
    
    /**
     * Gets the end of current month
     */
    public static LocalDate getEndOfMonth() {
        return LocalDate.now().withDayOfMonth(
            LocalDate.now().lengthOfMonth()
        );
    }
    
    /**
     * Gets the start of current year
     */
    public static LocalDate getStartOfYear() {
        return LocalDate.now().withDayOfYear(1);
    }
    
    /**
     * Gets the end of current year
     */
    public static LocalDate getEndOfYear() {
        return LocalDate.now().withDayOfYear(
            LocalDate.now().lengthOfYear()
        );
    }
    
    /**
     * Formats duration in human-readable format
     */
    public static String formatDuration(Duration duration) {
        if (duration == null) return "N/A";
        
        long days = duration.toDays();
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();
        
        StringBuilder sb = new StringBuilder();
        
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (seconds > 0 || sb.length() == 0) sb.append(seconds).append("s");
        
        return sb.toString().trim();
    }
    
    /**
     * Formats period between two dates in human-readable format
     */
    public static String formatPeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) return "N/A";
        
        long years = yearsBetween(startDate, endDate);
        long months = monthsBetween(startDate, endDate) % 12;
        long days = daysBetween(
            startDate.plusYears(years).plusMonths(months), 
            endDate
        );
        
        StringBuilder sb = new StringBuilder();
        
        if (years > 0) sb.append(years).append(" year").append(years > 1 ? "s " : " ");
        if (months > 0) sb.append(months).append(" month").append(months > 1 ? "s " : " ");
        if (days > 0) sb.append(days).append(" day").append(days > 1 ? "s" : "");
        
        return sb.length() > 0 ? sb.toString().trim() : "0 days";
    }
    
    /**
     * Gets current timestamp in milliseconds
     */
    public static long getCurrentTimestamp() {
        return Instant.now().toEpochMilli();
    }
    
    /**
     * Converts LocalDateTime to milliseconds
     */
    public static long toMillis(LocalDateTime dateTime) {
        if (dateTime == null) return 0;
        return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
    
    /**
     * Converts milliseconds to LocalDateTime
     */
    public static LocalDateTime fromMillis(long millis) {
        return LocalDateTime.ofInstant(
            Instant.ofEpochMilli(millis), 
            ZoneId.systemDefault()
        );
    }
    
    /**
     * Validates if a date string is valid
     */
    public static boolean isValidDate(String dateStr) {
        try {
            parseDateFlexible(dateStr);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    /**
     * Gets a relative time description (e.g., "2 days ago", "in 3 weeks")
     */
    public static String getRelativeTime(LocalDate date) {
        if (date == null) return "N/A";
        
        LocalDate now = LocalDate.now();
        long days = daysBetween(now, date);
        
        if (days == 0) return "Today";
        if (days == 1) return "Tomorrow";
        if (days == -1) return "Yesterday";
        
        if (days > 0) {
            // Future
            if (days < 7) return "in " + days + " days";
            if (days < 30) return "in " + (days / 7) + " weeks";
            if (days < 365) return "in " + (days / 30) + " months";
            return "in " + (days / 365) + " years";
        } else {
            // Past
            days = Math.abs(days);
            if (days < 7) return days + " days ago";
            if (days < 30) return (days / 7) + " weeks ago";
            if (days < 365) return (days / 30) + " months ago";
            return (days / 365) + " years ago";
        }
    }
}
