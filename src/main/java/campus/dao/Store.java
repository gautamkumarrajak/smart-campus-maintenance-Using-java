package campus.dao;

import campus.util.Database;

import java.sql.*;
import java.util.*;

public final class Store {

    // Prepare SQL statement with parameters
    public static PreparedStatement prepare(
            Connection c, String sql, Object... args)
            throws SQLException {

        PreparedStatement p = c.prepareStatement(sql);

        try {
            for (int i = 0; i < args.length; i++) {
                p.setObject(i + 1, args[i]);
            }

            return p;

        } catch (SQLException e) {
            p.close();
            throw e;
        }
    }

    // Execute INSERT, UPDATE and DELETE operations
    public int update(String sql, Object... args)
            throws SQLException {

        try (
            Connection c = Database.connect();
            PreparedStatement p = prepare(c, sql, args)
        ) {
            return p.executeUpdate();
        }
    }

    // Execute SELECT operations
    public List<Map<String, Object>> query(
            String sql, Object... args)
            throws SQLException {

        try (
            Connection c = Database.connect();
            PreparedStatement p = prepare(c, sql, args);
            ResultSet r = p.executeQuery()
        ) {
            List<Map<String, Object>> rows = new ArrayList<>();
            ResultSetMetaData m = r.getMetaData();

            while (r.next()) {

                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= m.getColumnCount(); i++) {
                    row.put(m.getColumnLabel(i), r.getObject(i));
                }

                rows.add(row);
            }

            return rows;
        }
    }
}