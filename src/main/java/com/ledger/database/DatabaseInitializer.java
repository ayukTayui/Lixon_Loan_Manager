package com.ledger.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

public class DatabaseInitializer {
    private static final Logger logger = Logger.getLogger(DatabaseInitializer.class.getName());
    private static final String SCHEMA_FILE = "schema.sql";
    private static final String SQL_DELIMITER = ";";

    public static void initializeDatabase() {
        logger.info("Initializing database schema...");

        try (Connection conn = DatabaseConnection.getConnection()) {
            String schemaSQL = readSchemaFile();
            executeSchema(conn, schemaSQL);
            logger.info("✅ Database schema initialized successfully");
        } catch (SQLException e) {
            logger.severe("❌ Failed to initialize database: " + e.getMessage());
            throw new RuntimeException("Database initialization failed", e);
        } catch (IOException e) {
            logger.severe("❌ Failed to read schema file: " + e.getMessage());
            throw new RuntimeException("Schema file not found or unreadable", e);
        }
    }

    private static String readSchemaFile() throws IOException {
        StringBuilder schema = new StringBuilder();

        try (InputStream input = DatabaseInitializer.class.getClassLoader()
                .getResourceAsStream(SCHEMA_FILE)) {
                logger.info("Reading schema file...");
            if (input == null) {
                throw new IOException("Schema file not found: " + SCHEMA_FILE);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    schema.append(line).append("\n");
                }
            }
        }

        return schema.toString();
    }

//    private static void executeSchema(Connection conn, String schemaSQL) throws SQLException {
//        String[] statements = schemaSQL.split(SQL_DELIMITER);
//
//        try (Statement stmt = conn.createStatement()) {
//            for (String sql : statements) {
//                String trimmedSQL = sql.trim();
//                if (!trimmedSQL.isEmpty() && !trimmedSQL.startsWith("--")) {
//                    stmt.execute(trimmedSQL);
//                }
//            }
//        }
//        logger.info("Schema file executed successfully");
//    }


    private static void executeSchema(Connection conn, String schemaSQL) throws SQLException {
        String[] statements = schemaSQL.split(SQL_DELIMITER);

        try (Statement stmt = conn.createStatement()) {
            for (String sql : statements) {
                String trimmedSQL = sql.trim();
                if (trimmedSQL.isEmpty() || trimmedSQL.startsWith("--")) {
                    continue;
                }

                try {
                    stmt.execute(trimmedSQL);
                } catch (SQLException e) {
                    if (isIgnorableSchemaError(e)) {
                        logger.warning("Skipping schema statement (already applied): " + e.getMessage());
                        continue;
                    }
                    throw e;
                }
            }
        }
        logger.info("Schema file executed successfully");
    }

    private static boolean isIgnorableSchemaError(SQLException e) {
        // MySQL common DDL “already exists” errors:
        // 1060 = Duplicate column name
        // 1061 = Duplicate key name (index already exists)
        // 1091 = Can't DROP ...; check that column/key exists (useful if you ever add DROP statements)
        int code = e.getErrorCode();
        return code == 1060 || code == 1061 || code == 1091;
    }
}
