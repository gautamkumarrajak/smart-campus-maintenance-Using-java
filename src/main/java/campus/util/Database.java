package campus.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {

    // Establish MySQL database connection
    public static Connection connect() throws SQLException {

        String password = System.getenv("DB_PASSWORD");

        if (password == null) {
            throw new SQLException("Set DB_PASSWORD first.");
        }

        return DriverManager.getConnection(
                System.getenv().getOrDefault(
                        "DB_URL",
                        "jdbc:mysql://localhost:3306/smart_campus_java"
                ),
                System.getenv().getOrDefault(
                        "DB_USERNAME",
                        "root"
                ),
                password
        );
    }
}