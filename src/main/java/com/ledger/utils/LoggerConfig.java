package com.ledger.utils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;
/**
 * Utility class for configuring application logging.
 * Sets up file and console handlers with custom formatting.
 */
public class LoggerConfig {

    private static final String LOG_FILE = "com.ledger-app.log";
    private static final String LOG_LEVEL_PROPERTY = "com.ledger.log.level";
    private static boolean initialized = false;

    /**
     * Sets up and returns a configured logger for the specified class
     */
    public static Logger setupLogger(String className) {
        Logger logger = Logger.getLogger(className);

        // Only configure root logger once
        if (!initialized) {
            configureRootLogger();
            initialized = true;
        }

        return logger;
    }

    /**
     * Configures the root logger with file and console handlers
     */
    private static void configureRootLogger() {
        Logger rootLogger = Logger.getLogger("");

        // Remove default handlers
        Handler[] handlers = rootLogger.getHandlers();
        for (Handler handler : handlers) {
            rootLogger.removeHandler(handler);
        }

        // Set log level from system property or default to INFO
        Level logLevel = getConfiguredLogLevel();
        rootLogger.setLevel(logLevel);

        try {
            // Add file handler
            FileHandler fileHandler = createFileHandler();
            rootLogger.addHandler(fileHandler);

            // Add console handler
            ConsoleHandler consoleHandler = createConsoleHandler();
            rootLogger.addHandler(consoleHandler);

        } catch (IOException e) {
            System.err.println("Failed to configure logger: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates and configures a file handler
     */
    private static FileHandler createFileHandler() throws IOException {
        FileHandler fileHandler = new FileHandler(LOG_FILE, true); // Append mode
        fileHandler.setLevel(Level.ALL);
        fileHandler.setFormatter(new CustomFormatter());
        return fileHandler;
    }

    /**
     * Creates and configures a console handler
     */
    private static ConsoleHandler createConsoleHandler() {
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.WARNING); // Only show warnings and errors in console
        consoleHandler.setFormatter(new SimpleFormatter());
        return consoleHandler;
    }

    /**
     * Gets configured log level from system property
     */
    private static Level getConfiguredLogLevel() {
        String levelStr = System.getProperty(LOG_LEVEL_PROPERTY, "INFO");

        try {
            return Level.parse(levelStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid log level: " + levelStr + ". Using INFO.");
            return Level.INFO;
        }
    }

    /**
     * Custom log formatter
     */
    private static class CustomFormatter extends Formatter {

        private static final DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

        @Override
        public String format(LogRecord record) {
            StringBuilder sb = new StringBuilder();

            // Timestamp
            LocalDateTime dateTime = LocalDateTime.ofInstant(
                    record.getInstant(),
                    java.time.ZoneId.systemDefault()
            );
            sb.append(dateTime.format(dateFormatter));
            sb.append(" ");

            // Level
            sb.append(String.format("%-7s", record.getLevel().getName()));
            sb.append(" ");

            // Thread name
            sb.append("[").append(Thread.currentThread().getName()).append("] ");

            // Logger name (shortened)
            String loggerName = record.getLoggerName();
            if (loggerName != null) {
                String[] parts = loggerName.split("\\.");
                if (parts.length > 0) {
                    sb.append(parts[parts.length - 1]);
                } else {
                    sb.append(loggerName);
                }
            }
            sb.append(" - ");

            // Message
            sb.append(formatMessage(record));
            sb.append("\n");

            // Exception if present
            if (record.getThrown() != null) {
                sb.append(formatThrowable(record.getThrown()));
            }

            return sb.toString();
        }

        /**
         * Formats throwable with stack trace
         */
        private String formatThrowable(Throwable thrown) {
            StringBuilder sb = new StringBuilder();
            sb.append("Exception: ").append(thrown.getClass().getName());
            sb.append(": ").append(thrown.getMessage()).append("\n");

            for (StackTraceElement element : thrown.getStackTrace()) {
                sb.append("    at ").append(element.toString()).append("\n");
            }

            // Include cause if present
            if (thrown.getCause() != null) {
                sb.append("Caused by: ");
                sb.append(formatThrowable(thrown.getCause()));
            }

            return sb.toString();
        }
    }

    /**
     * Sets the log level for all loggers
     */
    public static void setLogLevel(Level level) {
        Logger rootLogger = Logger.getLogger("");
        rootLogger.setLevel(level);

        for (Handler handler : rootLogger.getHandlers()) {
            if (handler instanceof FileHandler) {
                handler.setLevel(Level.ALL);
            } else if (handler instanceof ConsoleHandler) {
                handler.setLevel(level);
            }
        }
    }

    /**
     * Sets the log level from string
     */
    public static void setLogLevel(String levelStr) {
        try {
            Level level = Level.parse(levelStr.toUpperCase());
            setLogLevel(level);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid log level: " + levelStr);
        }
    }

    /**
     * Enables debug logging (sets level to FINE)
     */
    public static void enableDebugLogging() {
        setLogLevel(Level.FINE);
        System.out.println("Debug logging enabled");
    }

    /**
     * Disables debug logging (sets level to INFO)
     */
    public static void disableDebugLogging() {
        setLogLevel(Level.INFO);
        System.out.println("Debug logging disabled");
    }

    /**
     * Logs application startup information
     */
    public static void logStartup(String applicationName, String version) {
        Logger logger = Logger.getLogger(LoggerConfig.class.getName());
        logger.info("========================================");
        logger.info(applicationName + " v" + version);
        logger.info("Started at: " + LocalDateTime.now());
        logger.info("Java Version: " + System.getProperty("java.version"));
        logger.info("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        logger.info("User: " + System.getProperty("user.name"));
        logger.info("========================================");
    }

    /**
     * Logs application shutdown information
     */
    public static void logShutdown() {
        Logger logger = Logger.getLogger(LoggerConfig.class.getName());
        logger.info("========================================");
        logger.info("Application shutting down");
        logger.info("Shutdown at: " + LocalDateTime.now());
        logger.info("========================================");
    }
}
