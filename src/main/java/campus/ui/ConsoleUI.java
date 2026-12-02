
package campus.ui;

import campus.model.User;
import campus.service.CampusService;
import java.util.*;
import java.io.Console;

public final class ConsoleUI {

    private final Console console = System.console();

    private final Scanner in =
            console == null ? new Scanner(System.in) : null;

    private final CampusService service = new CampusService();

    // Read normal text input
    private String ask(String prompt) {

        String input;

        if (console != null) {
            input = console.readLine("%s: ", prompt);
        } else {
            System.out.print(prompt + ": ");
            System.out.flush();

            if (!in.hasNextLine()) {
                System.exit(0);
            }

            input = in.nextLine();
        }

        if (input == null) {
            System.exit(0);
        }

        return input.trim();
    }

    // Read password securely
    private String password() {

        if (console != null) {

            char[] input = console.readPassword("Password: ");

            if (input == null) {
                System.exit(0);
            }

            String pass = new String(input);

            Arrays.fill(input, '\0');

            return pass;
        }

        return ask("Password (visible input)");
    }

    // Display options and validate numeric selection
    private String choose(String title, List<String> options) {

        System.out.println("\n" + title);

        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i));
        }

        while (true) {

            try {

                int n = Integer.parseInt(ask("Choice"));

                if (n >= 1 && n <= options.size()) {
                    return options.get(n - 1);
                }

                System.out.println(
                        "Invalid choice. Enter a number between 1 and "
                                + options.size()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Please enter a number."
                );
            }
        }
    }

    // Read and validate a positive ID
    private long readId(String prompt) {

        while (true) {

            try {

                long id = Long.parseLong(ask(prompt));

                if (id > 0) {
                    return id;
                }

                System.out.println("ID must be greater than zero.");

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid numeric ID.");
            }
        }
    }

    // Display database records
    private void show(List<Map<String, Object>> rows) {

        if (rows.isEmpty()) {
            System.out.println("No records.");
            return;
        }

        for (var row : rows) {

            System.out.println("------------------------------");

            row.forEach((k, v) ->
                    System.out.println(k + ": " + v)
            );
        }

        System.out.println("------------------------------");
    }

    // Initialize administrator account
    public void bootstrap() throws Exception {

        service.bootstrap(
                ask("Admin name"),
                ask("Admin email"),
                password()
        );

        System.out.println("Administrator created.");
    }

    // Main application menu
    public void run() {

        while (true) {

            try {

                System.out.println("\n================================");
                System.out.println("          SMART CAMPUS");
                System.out.println("================================");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("0. Exit");

                switch (ask("Choice")) {

                    case "0":
                        System.out.println("Application closed.");
                        return;

                    case "1":

                        service.register(
                                ask("Name"),
                                ask("Email"),
                                password()
                        );

                        System.out.println("Registered as STUDENT.");
                        break;

                    case "2":

                        User user = service.login(
                                ask("Email"),
                                password()
                        );

                        System.out.println("Login successful.");

                        menu(user);
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // Role-based menu
    private void menu(User u) {

        while (true) {

            try {

                u = service.refresh(u);

                System.out.println("\n================================");

                System.out.println(
                        u.name() + " | "
                                + u.role() + " | "
                                + Objects.toString(u.department(), "-")
                );

                System.out.println("================================");

                String role = u.role();

                System.out.println(
                        switch (role) {

                            case "STUDENT" ->
                                    "1. Report complaint\n"
                                    + "2. My complaints\n"
                                    + "3. Statistics";

                            case "STAFF" ->
                                    "1. Department complaints\n"
                                    + "2. Update status\n"
                                    + "3. Statistics\n"
                                    + "4. Request department change\n"
                                    + "5. Request history";

                            case "ADMIN" ->
                                    "1. All users\n"
                                    + "2. Approve staff\n"
                                    + "3. Change staff department\n"
                                    + "4. Department requests\n"
                                    + "5. Review request\n"
                                    + "6. All complaints\n"
                                    + "7. Statistics";

                            default -> "Unknown role";
                        }
                );

                System.out.println("0. Logout");

                String choice = ask("Choice");

                if (choice.equals("0")) {
                    System.out.println("Logged out successfully.");
                    return;
                }

                switch (role) {

                    // STUDENT FUNCTIONALITY

                    case "STUDENT" -> {

                        switch (choice) {

                            case "1" -> {

                                service.report(
                                        u,
                                        ask("Title"),
                                        ask("Description"),
                                        choose(
                                                "Category",
                                                CampusService.CATEGORIES
                                        ),
                                        ask("Building"),
                                        ask("Floor"),
                                        ask("Room"),
                                        ask("Equipment"),
                                        choose(
                                                "Priority",
                                                List.of(
                                                        "LOW",
                                                        "MEDIUM",
                                                        "HIGH",
                                                        "CRITICAL"
                                                )
                                        )
                                );

                                System.out.println(
                                        "Complaint registered."
                                );
                            }

                            case "2" ->
                                    show(service.tickets(u, false));

                            case "3" ->
                                    show(service.tickets(u, true));

                            default ->
                                    System.out.println("Invalid choice.");
                        }
                    }

                    // STAFF FUNCTIONALITY

                    case "STAFF" -> {

                        switch (choice) {

                            case "1" ->
                                    show(service.tickets(u, false));

                            case "2" -> {

                                service.status(
                                        u,
                                        readId("Complaint ID"),
                                        choose(
                                                "Status",
                                                List.of(
                                                        "OPEN",
                                                        "IN_PROGRESS",
                                                        "RESOLVED"
                                                )
                                        )
                                );

                                System.out.println("Status saved.");
                            }

                            case "3" ->
                                    show(service.tickets(u, true));

                            case "4" -> {

                                service.request(
                                        u,
                                        choose(
                                                "Department",
                                                CampusService.DEPARTMENTS
                                        ),
                                        ask("Reason")
                                );

                                System.out.println("Request submitted.");
                            }

                            case "5" ->
                                    show(service.requests(u));

                            default ->
                                    System.out.println("Invalid choice.");
                        }
                    }

                    // ADMIN FUNCTIONALITY

                    case "ADMIN" -> {

                        switch (choice) {

                            case "1" ->
                                    show(service.users(u));

                            case "2", "3" -> {

                                service.promote(
                                        u,
                                        ask("Registered email"),
                                        choose(
                                                "Department",
                                                CampusService.DEPARTMENTS
                                        ),
                                        choice.equals("3")
                                );

                                System.out.println(
                                        "Staff assignment saved."
                                );
                            }

                            case "4" ->
                                    show(service.requests(u));

                            case "5" -> {

                                service.review(
                                        u,
                                        readId("Request ID"),
                                        choose(
                                                "Decision",
                                                List.of(
                                                        "APPROVE",
                                                        "REJECT"
                                                )
                                        ).equals("APPROVE")
                                );

                                System.out.println("Decision saved.");
                            }

                            case "6" ->
                                    show(service.tickets(u, false));

                            case "7" ->
                                    show(service.tickets(u, true));

                            default ->
                                    System.out.println("Invalid choice.");
                        }
                    }

                    default -> {
                        return;
                    }
                }

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
