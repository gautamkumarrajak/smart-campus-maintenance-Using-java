package campus;

import campus.ui.ConsoleUI;
import campus.util.Database;

public class Main {

    public static void main(String[] args) {

        // Verify database connection
        try (var c = Database.connect()) {

            System.out.println("Database connected.");

        } catch (Exception e) {

            System.err.println(
                    "Database connection failed: " + e.getMessage()
            );

            return;
        }

        // Initialize and start the application
        try {

            ConsoleUI ui = new ConsoleUI();

            if (args.length == 1 && args[0].equals("--init-admin")) {
                ui.bootstrap();
            } else {
                ui.run();
            }

        } catch (Exception e) {

            System.err.println(e.getMessage());
        }
    }
}