

import com.ledger.AppContext;
import com.ledger.database.DatabaseConnection;
import com.ledger.database.DatabaseInitializer;
import com.ledger.ui.ConsoleUI;
import java.util.logging.Logger;

public class LedgerManager {

    private static final Logger logger = Logger.getLogger(LedgerManager.class.getName());

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   DEBTORS LEDGER MANAGEMENT SYSTEM v2.0 (JDBC)        ║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");

        // Step 1: Test database connection
        System.out.println("Step 1: Testing database connection...");
        DatabaseConnection.testConnection();

        // Step 2: Initialize database schema
        System.out.println("\nStep 2: Initializing database schema...");
        try {
            DatabaseInitializer.initializeDatabase();
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            logger.severe("Database initialization failed: " + e.getMessage());
        return;
        }

        // Step 3: Start application UI
        System.out.println("\nStep 3: Starting application...");
        AppContext appContext = new AppContext();
        ConsoleUI ui = new ConsoleUI(appContext);
        ui.start();

        System.out.println("\n✅ Application ready!");
    }
}
