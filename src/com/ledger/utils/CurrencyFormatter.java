package com.ledger.utils;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Currency;
import java.util.Locale;
import java.util.logging.Logger;

/**
 * Utility class for formatting and parsing currency values.
 * Provides consistent currency display throughout the application.
 */
public class CurrencyFormatter {
    
    private static final Logger logger = Logger.getLogger(CurrencyFormatter.class.getName());
    
    // Default currency code (can be configured)
    private static final String DEFAULT_CURRENCY = "USD";
    private static final Locale DEFAULT_LOCALE = Locale.US;
    
    // Formatters
    private static final DecimalFormat AMOUNT_FORMAT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat COMPACT_FORMAT = new DecimalFormat("#,##0");
    private static final NumberFormat CURRENCY_FORMAT = 
            NumberFormat.getCurrencyInstance(DEFAULT_LOCALE);
    
    /**
     * Formats amount with currency symbol ($1,234.56)
     */
    public static String format(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }
    
    /**
     * Formats amount without currency symbol (1,234.56)
     */
    public static String formatAmount(double amount) {
        return AMOUNT_FORMAT.format(amount);
    }
    
    /**
     * Formats amount with currency symbol and custom locale
     */
    public static String format(double amount, Locale locale) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(locale);
        return formatter.format(amount);
    }
    
    /**
     * Formats amount with specific currency code
     */
    public static String format(double amount, String currencyCode) {
        try {
            NumberFormat formatter = NumberFormat.getCurrencyInstance(DEFAULT_LOCALE);
            formatter.setCurrency(Currency.getInstance(currencyCode));
            return formatter.format(amount);
        } catch (IllegalArgumentException e) {
            logger.warning("Invalid currency code: " + currencyCode);
            return format(amount);
        }
    }
    
    /**
     * Formats amount in compact format without decimals ($1,235)
     */
    public static String formatCompact(double amount) {
        return "$" + COMPACT_FORMAT.format(amount);
    }
    
    /**
     * Formats amount in abbreviated format (1.2K, 1.5M, 2.3B)
     */
    public static String formatAbbreviated(double amount) {
        if (amount < 0) {
            return "-" + formatAbbreviated(-amount);
        }
        
        if (amount < 1000) {
            return "$" + AMOUNT_FORMAT.format(amount);
        } else if (amount < 1_000_000) {
            return String.format("$%.1fK", amount / 1000);
        } else if (amount < 1_000_000_000) {
            return String.format("$%.1fM", amount / 1_000_000);
        } else {
            return String.format("$%.1fB", amount / 1_000_000_000);
        }
    }
    
    /**
     * Formats percentage (5.25%)
     */
    public static String formatPercentage(double rate) {
        return String.format("%.2f%%", rate * 100);
    }
    
    /**
     * Formats percentage with custom decimal places
     */
    public static String formatPercentage(double rate, int decimalPlaces) {
        String format = "%." + decimalPlaces + "f%%";
        return String.format(format, rate * 100);
    }
    
    /**
     * Formats interest rate (0.05 → 5.00%)
     */
    public static String formatInterestRate(double rate) {
        return formatPercentage(rate, 2);
    }
    
    /**
     * Parses currency string to double
     * Handles: $1,234.56, 1234.56, $1234, etc.
     */
    public static double parse(String amountStr) throws ParseException {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return 0.0;
        }
        
        // Remove currency symbols, spaces, and commas
        String cleaned = amountStr.trim()
                .replace("$", "")
                .replace("€", "")
                .replace("£", "")
                .replace("¥", "")
                .replace(",", "")
                .replace(" ", "");
        
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            throw new ParseException("Invalid currency format: " + amountStr, 0);
        }
    }
    
    /**
     * Parses percentage string to decimal
     * Handles: 5%, 5.5%, 5.25, etc.
     */
    public static double parsePercentage(String percentageStr) throws ParseException {
        if (percentageStr == null || percentageStr.trim().isEmpty()) {
            return 0.0;
        }
        
        String cleaned = percentageStr.trim().replace("%", "").replace(" ", "");
        
        try {
            double value = Double.parseDouble(cleaned);
            // If value seems to be already in decimal form (< 1), return as-is
            if (value < 1.0 && value >= 0) {
                return value;
            }
            // Otherwise convert percentage to decimal
            return value / 100.0;
        } catch (NumberFormatException e) {
            throw new ParseException("Invalid percentage format: " + percentageStr, 0);
        }
    }
    
    /**
     * Formats amount with sign indicator
     */
    public static String formatWithSign(double amount) {
        String formatted = format(Math.abs(amount));
        if (amount >= 0) {
            return "+ " + formatted;
        } else {
            return "- " + formatted;
        }
    }
    
    /**
     * Formats amount in accounting format (negative in parentheses)
     */
    public static String formatAccounting(double amount) {
        if (amount >= 0) {
            return format(amount);
        } else {
            return "(" + format(Math.abs(amount)) + ")";
        }
    }
    
    /**
     * Formats amount with color indicator for display
     * Returns a formatted string with indicator character
     */
    public static String formatWithIndicator(double amount) {
        String formatted = format(Math.abs(amount));
        if (amount > 0) {
            return "▲ " + formatted; // Green/up indicator
        } else if (amount < 0) {
            return "▼ " + formatted; // Red/down indicator
        } else {
            return "  " + formatted;
        }
    }
    
    /**
     * Validates if a string is a valid currency amount
     */
    public static boolean isValidAmount(String amountStr) {
        try {
            parse(amountStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
    
    /**
     * Validates if a string is a valid percentage
     */
    public static boolean isValidPercentage(String percentageStr) {
        try {
            parsePercentage(percentageStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
    
    /**
     * Rounds amount to 2 decimal places
     */
    public static double round(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
    
    /**
     * Rounds amount to specified decimal places
     */
    public static double round(double amount, int decimalPlaces) {
        double multiplier = Math.pow(10, decimalPlaces);
        return Math.round(amount * multiplier) / multiplier;
    }
    
    /**
     * Compares two amounts with tolerance for floating-point errors
     */
    public static boolean equals(double amount1, double amount2) {
        return Math.abs(amount1 - amount2) < 0.01;
    }
    
    /**
     * Formats a range of amounts
     */
    public static String formatRange(double minAmount, double maxAmount) {
        return format(minAmount) + " - " + format(maxAmount);
    }
    
    /**
     * Gets currency symbol for default currency
     */
    public static String getCurrencySymbol() {
        return Currency.getInstance(DEFAULT_CURRENCY).getSymbol(DEFAULT_LOCALE);
    }
    
    /**
     * Gets currency symbol for specific currency code
     */
    public static String getCurrencySymbol(String currencyCode) {
        try {
            return Currency.getInstance(currencyCode).getSymbol(DEFAULT_LOCALE);
        } catch (IllegalArgumentException e) {
            logger.warning("Invalid currency code: " + currencyCode);
            return "$";
        }
    }
}
