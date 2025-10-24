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

        // Test database connection
        logger.info("Testing database connection...");
        DatabaseConnection.testConnection();

        // Initialize database schema if needed
        DatabaseInitializer.initializeDatabase();

        // Start console UI
        ConsoleUI ui = new ConsoleUI();
        ui.start();
    }


}
