package campus.service;

import campus.dao.Store;
import campus.model.User;
import campus.util.*;

import java.sql.*;
import java.util.*;

public final class CampusService {

    private final Store db = new Store();

    // Complaint categories
    public static final List<String> CATEGORIES = List.of(
            "Electrical",
            "Computer & IT",
            "Network & Internet",
            "Plumbing",
            "Furniture",
            "Classroom Equipment",
            "Other"
    );

    // Maintenance departments
    public static final List<String> DEPARTMENTS = List.of(
            "Electrical Maintenance",
            "IT Support",
            "Network Support",
            "Plumbing Maintenance",
            "General Maintenance",
            "Technical Support"
    );


    // ==================== CATEGORY ROUTING ====================

    public static String route(String category) {

        int i = CATEGORIES.indexOf(category);

        if (i < 0) {
            throw new IllegalArgumentException("Invalid category");
        }

        return DEPARTMENTS.get(i == 6 ? 4 : i);
    }


    // ==================== INPUT VALIDATION ====================

    private static String valid(String s, int max) {

        if (s == null || s.isBlank() || s.length() > max) {
            throw new IllegalArgumentException(
                    "Required text, maximum " + max + " characters"
            );
        }

        return s.trim();
    }

    private static String email(String s) {

        s = valid(s, 254).toLowerCase(Locale.ROOT);

        if (!s.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Invalid email");
        }

        return s;
    }

    private static void department(String d) {

        if (!DEPARTMENTS.contains(d)) {
            throw new IllegalArgumentException("Invalid department");
        }
    }

    private static User user(Map<String, Object> r) {

        return new User(
                ((Number) r.get("id")).longValue(),
                (String) r.get("name"),
                (String) r.get("email"),
                (String) r.get("role"),
                (String) r.get("department")
        );
    }


    // ==================== USER REGISTRATION ====================

    public void register(
            String name,
            String email,
            String password
    ) throws Exception {

        create(name, email, password, "STUDENT");
    }

    private void create(
            String name,
            String mail,
            String password,
            String role
    ) throws Exception {

        if (password.length() < 8 || password.length() > 128) {
            throw new IllegalArgumentException(
                    "Password must have 8–128 characters"
            );
        }

        db.update(
                "INSERT INTO users(name,email,password_hash,role) "
                        + "VALUES(?,?,?,?)",
                valid(name, 100),
                email(mail),
                Passwords.hash(password),
                role
        );
    }


    // ==================== ADMIN INITIALIZATION ====================

    public void bootstrap(
            String name,
            String mail,
            String password
    ) throws Exception {

        if (!db.query(
                "SELECT id FROM users WHERE role='ADMIN'"
        ).isEmpty()) {

            throw new IllegalArgumentException("Admin already exists");
        }

        create(name, mail, password, "ADMIN");
    }


    // ==================== AUTHENTICATION ====================

    public User login(
            String mail,
            String password
    ) throws Exception {

        var rows = db.query(
                "SELECT * FROM users WHERE email=?",
                email(mail)
        );

        if (rows.isEmpty()
                || !Passwords.verify(
                        password,
                        (String) rows.get(0).get("password_hash")
                )) {

            throw new IllegalArgumentException("Invalid credentials");
        }

        return user(rows.get(0));
    }

    public User refresh(User u) throws SQLException {

        var rows = db.query(
                "SELECT id,name,email,role,department "
                        + "FROM users WHERE id=?",
                u.id()
        );

        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Account unavailable");
        }

        return user(rows.get(0));
    }

    private User require(
            User u,
            String role
    ) throws SQLException {

        u = refresh(u);

        if (!role.equals(u.role())) {
            throw new IllegalArgumentException("Access denied");
        }

        return u;
    }


    // ==================== COMPLAINT REGISTRATION ====================

    public void report(
            User u,
            String title,
            String desc,
            String category,
            String building,
            String floor,
            String room,
            String equipment,
            String priority
    ) throws SQLException {

        u = require(u, "STUDENT");

        if (!List.of(
                "LOW", "MEDIUM", "HIGH", "CRITICAL"
        ).contains(priority)) {

            throw new IllegalArgumentException("Invalid priority");
        }

        db.update(
                "INSERT INTO tickets("
                        + "student_id,title,description,category,"
                        + "department,building,floor,room,equipment,priority"
                        + ") VALUES(?,?,?,?,?,?,?,?,?,?)",

                u.id(),
                valid(title, 150),
                valid(desc, 1000),
                category,
                route(category),
                valid(building, 100),
                valid(floor, 30),
                valid(room, 50),
                valid(equipment, 100),
                priority
        );
    }


    // ==================== COMPLAINT RETRIEVAL ====================

    public List<Map<String, Object>> tickets(
            User u,
            boolean stats
    ) throws SQLException {

        u = refresh(u);

        String sql = stats
                ? "SELECT status,COUNT(*) AS total FROM tickets"
                : "SELECT id,title,description,category,department,"
                        + "building,floor,room,equipment,priority,"
                        + "status,created_at FROM tickets";

        String end = stats
                ? " GROUP BY status"
                : " ORDER BY id DESC";

        return switch (u.role()) {

            case "STUDENT" -> db.query(
                    sql + " WHERE student_id=?" + end,
                    u.id()
            );

            case "STAFF" -> db.query(
                    sql + " WHERE department=?" + end,
                    u.department()
            );

            case "ADMIN" -> db.query(sql + end);

            default -> throw new IllegalArgumentException(
                    "Access denied"
            );
        };
    }


    // ==================== COMPLAINT STATUS UPDATE ====================

    public void status(
            User u,
            long id,
            String status
    ) throws SQLException {

        u = require(u, "STAFF");

        if (!List.of(
                "OPEN", "IN_PROGRESS", "RESOLVED"
        ).contains(status)) {

            throw new IllegalArgumentException("Invalid status");
        }

        if (db.update(
                "UPDATE tickets SET status=? "
                        + "WHERE id=? AND department=?",
                status,
                id,
                u.department()
        ) == 0) {

            throw new IllegalArgumentException(
                    "Complaint unavailable or unchanged"
            );
        }
    }


    // ==================== USER MANAGEMENT ====================

    public List<Map<String, Object>> users(
            User u
    ) throws SQLException {

        require(u, "ADMIN");

        return db.query(
                "SELECT id,name,email,role,department "
                        + "FROM users ORDER BY id"
        );
    }

    public void promote(
            User u,
            String mail,
            String dept,
            boolean change
    ) throws SQLException {

        require(u, "ADMIN");

        department(dept);

        if (db.update(
                "UPDATE users SET role='STAFF',department=? "
                        + "WHERE email=? AND role=?",
                dept,
                email(mail),
                change ? "STAFF" : "STUDENT"
        ) == 0) {

            throw new IllegalArgumentException(
                    "Eligible account not found or unchanged"
            );
        }
    }


    // ==================== DEPARTMENT CHANGE REQUEST ====================

    public void request(
            User u,
            String dept,
            String reason
    ) throws SQLException {

        u = require(u, "STAFF");

        department(dept);

        if (dept.equals(u.department())) {
            throw new IllegalArgumentException(
                    "Already assigned to department"
            );
        }

        db.update(
                "INSERT INTO department_requests("
                        + "staff_id,old_department,"
                        + "requested_department,reason"
                        + ") VALUES(?,?,?,?)",

                u.id(),
                u.department(),
                dept,
                valid(reason, 500)
        );
    }


    // ==================== VIEW DEPARTMENT REQUESTS ====================

    public List<Map<String, Object>> requests(
            User u
    ) throws SQLException {

        u = refresh(u);

        String sql =
                "SELECT r.id,u.email,r.old_department,"
                        + "r.requested_department,r.reason,"
                        + "r.status,r.created_at "
                        + "FROM department_requests r "
                        + "JOIN users u ON u.id=r.staff_id";

        return switch (u.role()) {

            case "STAFF" -> db.query(
                    sql + " WHERE r.staff_id=? ORDER BY r.id DESC",
                    u.id()
            );

            case "ADMIN" -> db.query(
                    sql + " ORDER BY r.id DESC"
            );

            default -> throw new IllegalArgumentException(
                    "Access denied"
            );
        };
    }


    // ==================== REVIEW DEPARTMENT REQUESTS ====================

    public void review(
            User u,
            long id,
            boolean approve
    ) throws SQLException {

        require(u, "ADMIN");

        try (Connection c = Database.connect()) {

            c.setAutoCommit(false);

            try (
                PreparedStatement p = Store.prepare(
                        c,
                        "SELECT * FROM department_requests "
                                + "WHERE id=? AND status='PENDING' "
                                + "FOR UPDATE",
                        id
                );

                ResultSet r = p.executeQuery()
            ) {

                if (!r.next()) {
                    throw new IllegalArgumentException(
                            "Pending request not found"
                    );
                }

                if (approve) {

                    try (
                        PreparedStatement q = Store.prepare(
                                c,
                                "UPDATE users SET department=? "
                                        + "WHERE id=? AND role='STAFF' "
                                        + "AND department=?",

                                r.getString("requested_department"),
                                r.getLong("staff_id"),
                                r.getString("old_department")
                        )
                    ) {

                        if (q.executeUpdate() != 1) {
                            throw new IllegalArgumentException(
                                    "Staff department changed; "
                                            + "reject stale request"
                            );
                        }
                    }
                }

                try (
                    PreparedStatement q = Store.prepare(
                            c,
                            "UPDATE department_requests "
                                    + "SET status=? WHERE id=?",

                            approve ? "APPROVED" : "REJECTED",
                            id
                    )
                ) {

                    q.executeUpdate();
                }

                c.commit();

            } catch (SQLException | RuntimeException e) {

                c.rollback();

                throw e;
            }
        }
    }
}