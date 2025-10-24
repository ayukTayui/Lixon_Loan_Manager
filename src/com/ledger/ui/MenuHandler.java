package com.ledger.ui;

import java.util.logging.Logger;

    /**
     * Handles menu-related business logic and orchestrates operations.
     * This class acts as a controller between the UI layer and the service layer,
     * delegating user menu choices to appropriate service methods.
     */
    public class MenuHandler {
        private static final Logger logger = Logger.getLogger(MenuHandler.class.getName());

        // Dependencies
        private final InputValidator inputValidator;
        private final DisplayFormatter displayFormatter;
        // TODO: Inject DebtorService when implemented
        // private final DebtorService debtorService;

        /**
         * Constructs a MenuHandler with required dependencies.
         *
         * @param inputValidator validator for user input
         * @param displayFormatter formatter for displaying data
         */
        public MenuHandler(InputValidator inputValidator, DisplayFormatter displayFormatter) {
            if (inputValidator == null || displayFormatter == null) {
                throw new IllegalArgumentException("Dependencies cannot be null");
            }
            this.inputValidator = inputValidator;
            this.displayFormatter = displayFormatter;
            // this.debtorService = debtorService;
        }

        /**
         * Routes the menu choice to the appropriate handler method.
         *
         * @param choice the menu option selected by the user (1-5)
         * @return true if the application should continue running, false to exit
         */
        public boolean handleMenuChoice(int choice) {
            logger.info("Processing menu choice: " + choice);

            try {
                switch (choice) {
                    case 1:
                        handleViewDebtors();
                        break;
                    case 2:
                        handleAddDebtor();
                        break;
                    case 3:
                        handleUpdateDebtor();
                        break;
                    case 4:
                        handleDeleteDebtor();
                        break;
                    case 5:
                        return handleExit();
                    default:
                        System.out.println("Invalid choice. Please select 1-5.");
                }
            } catch (Exception e) {
                logger.severe("Error processing menu choice: " + e.getMessage());
                System.out.println("An error occurred: " + e.getMessage());
            }

            return true; // Continue running
        }

        /**
         * Handles the "View Debtors" operation.
         * Retrieves all debtors from the service layer and displays them.
         */
        private void handleViewDebtors() {
            System.out.println("\n=== VIEW DEBTORS ===");

            try {
                // TODO: Replace with actual service call
                // List<Debtor> debtors = debtorService.getAllDebtors();

                // if (debtors.isEmpty()) {
                //     System.out.println("No debtors found in the system.");
                //     return;
                // }

                // Display debtors using the formatter
                // String formattedTable = displayFormatter.formatTable(debtors,
                //     "ID", "Name", "Amount Owed", "Contact", "Date Added");
                // System.out.println(formattedTable);

                System.out.println("TODO: Implement view debtors functionality");

            } catch (Exception e) {
                logger.warning("Error viewing debtors: " + e.getMessage());
                System.out.println("Failed to retrieve debtors. Please try again.");
            }
        }

        /**
         * Handles the "Add Debtor" operation.
         * Collects debtor information from user and saves it via the service layer.
         */
        private void handleAddDebtor() {
            System.out.println("\n=== ADD NEW DEBTOR ===");

            try {
                // Collect debtor information using InputValidator
                String name = inputValidator.getValidString("Enter debtor name: ", 2);
                double amountOwed = inputValidator.getValidAmount("Enter amount owed: ");
                String contact = inputValidator.getValidString("Enter contact (phone/email): ");

                // Optional: Get additional details
                String notes = inputValidator.getValidString("Enter notes (optional, press Enter to skip): ");
                if (notes.isEmpty()) {
                    notes = null;
                }

                // Confirm before saving
                System.out.println("\nDebtor Details:");
                System.out.println("Name: " + name);
                System.out.println("Amount Owed: $" + String.format("%.2f", amountOwed));
                System.out.println("Contact: " + contact);

                boolean confirmed = inputValidator.getConfirmation("Save this debtor?");

                if (confirmed) {
                    // TODO: Replace with actual service call
                    // Debtor newDebtor = new Debtor(name, amountOwed, contact, notes);
                    // debtorService.addDebtor(newDebtor);

                    System.out.println("✓ Debtor added successfully!");
                    logger.info("New debtor added: " + name);
                } else {
                    System.out.println("Operation cancelled.");
                }

            } catch (Exception e) {
                logger.warning("Error adding debtor: " + e.getMessage());
                System.out.println("Failed to add debtor. Please try again.");
            }
        }

        /**
         * Handles the "Update Debtor" operation.
         * Allows user to modify existing debtor information.
         */
        private void handleUpdateDebtor() {
            System.out.println("\n=== UPDATE DEBTOR ===");

            try {
                // TODO: First, display list of debtors to choose from
                // handleViewDebtors();

                int debtorId = inputValidator.getValidInteger(
                        "\nEnter debtor ID to update: ", 1, Integer.MAX_VALUE);

                // TODO: Replace with actual service call
                // Debtor debtor = debtorService.getDebtorById(debtorId);
                // if (debtor == null) {
                //     System.out.println("Debtor not found with ID: " + debtorId);
                //     return;
                // }

                // Display current debtor information
                // System.out.println("\nCurrent Information:");
                // System.out.println(displayFormatter.formatDebtor(debtor));

                System.out.println("\nWhat would you like to update?");
                System.out.println("1. Name");
                System.out.println("2. Amount Owed");
                System.out.println("3. Contact Information");
                System.out.println("4. All Fields");

                int updateChoice = inputValidator.getValidInteger("Enter choice: ", 1, 4);

                // Handle update based on choice
                switch (updateChoice) {
                    case 1:
                        String newName = inputValidator.getValidString("Enter new name: ", 2);
                        // debtor.setName(newName);
                        break;
                    case 2:
                        double newAmount = inputValidator.getValidAmount("Enter new amount: ");
                        // debtor.setAmountOwed(newAmount);
                        break;
                    case 3:
                        String newContact = inputValidator.getValidString("Enter new contact: ");
                        // debtor.setContact(newContact);
                        break;
                    case 4:
                        // Update all fields
                        String name = inputValidator.getValidString("Enter new name: ", 2);
                        double amount = inputValidator.getValidAmount("Enter new amount: ");
                        String contact = inputValidator.getValidString("Enter new contact: ");
                        // debtor.setName(name);
                        // debtor.setAmountOwed(amount);
                        // debtor.setContact(contact);
                        break;
                }

                boolean confirmed = inputValidator.getConfirmation("Save changes?");
                if (confirmed) {
                    // TODO: Save changes
                    // debtorService.updateDebtor(debtor);
                    System.out.println("✓ Debtor updated successfully!");
                    logger.info("Debtor updated: ID " + debtorId);
                } else {
                    System.out.println("Changes discarded.");
                }

            } catch (Exception e) {
                logger.warning("Error updating debtor: " + e.getMessage());
                System.out.println("Failed to update debtor. Please try again.");
            }
        }

        /**
         * Handles the "Delete Debtor" operation.
         * Removes a debtor from the system after confirmation.
         */
        private void handleDeleteDebtor() {
            System.out.println("\n=== DELETE DEBTOR ===");

            try {
                // TODO: Display list of debtors first
                // handleViewDebtors();

                int debtorId = inputValidator.getValidInteger(
                        "\nEnter debtor ID to delete: ", 1, Integer.MAX_VALUE);

                // TODO: Replace with actual service call
                // Debtor debtor = debtorService.getDebtorById(debtorId);
                // if (debtor == null) {
                //     System.out.println("Debtor not found with ID: " + debtorId);
                //     return;
                // }

                // Display debtor information before deletion
                // System.out.println("\nDebtor to be deleted:");
                // System.out.println(displayFormatter.formatDebtor(debtor));

                System.out.println("\n⚠ WARNING: This action cannot be undone!");
                boolean confirmed = inputValidator.getConfirmation("Are you sure you want to delete this debtor?");

                if (confirmed) {
                    // Double confirmation for critical operation
                    boolean doubleConfirmed = inputValidator.getConfirmation(
                            "Are you absolutely sure? This will permanently delete the record.");

                    if (doubleConfirmed) {
                        // TODO: Delete the debtor
                        // debtorService.deleteDebtor(debtorId);
                        System.out.println("✓ Debtor deleted successfully!");
                        logger.info("Debtor deleted: ID " + debtorId);
                    } else {
                        System.out.println("Deletion cancelled.");
                    }
                } else {
                    System.out.println("Deletion cancelled.");
                }

            } catch (Exception e) {
                logger.warning("Error deleting debtor: " + e.getMessage());
                System.out.println("Failed to delete debtor. Please try again.");
            }
        }

        /**
         * Handles the application exit operation.
         *
         * @return false to signal the application should stop
         */
        private boolean handleExit() {
            System.out.println("\n=== EXIT APPLICATION ===");
            boolean confirmed = inputValidator.getConfirmation("Are you sure you want to exit?");

            if (confirmed) {
                System.out.println("Thank you for using Debtors Ledger. Goodbye!");
                logger.info("User exited application");
                return false; // Signal to stop
            }

            return true; // Continue running
        }
}
