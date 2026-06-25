package sportsanalytics.auth;

import sportsanalytics.csv.CsvUtil;
import java.sql.*;
import sportsanalytics.db.DBUtil;
import sportsanalytics.model.User;

import java.nio.file.Path;
import java.util.*;

public class UserManager {
    public static final String FILE = "users.csv";
    private final Map<String, User> users = new LinkedHashMap<>();

    public UserManager() { load(); }

    private void load() {
        Path p = CsvUtil.dataFile(FILE);
        List<String[]> rows = CsvUtil.read(p);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("userId")) continue; // header
            if (r.length < 4) continue;
            users.put(r[0], new User(r[0], r[1], r[2], r[3]));
        }
    }

    private void save() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"userId","username","passwordHash","role"});
        for (User u : users.values()) {
            rows.add(new String[]{u.userId, u.username, u.passwordHash, u.role});
        }
        CsvUtil.write(CsvUtil.dataFile(FILE), rows);
        syncToDb();
    }

    private void syncToDb() {
        try (Connection conn = DBUtil.getConnection()) {
            try (Statement st = conn.createStatement()) { st.executeUpdate("DELETE FROM users"); }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (user_id,username,password_hash,role) VALUES (?,?,?,?)")) {
                for (User u : users.values()) {
                    ps.setString(1, u.userId); ps.setString(2, u.username);
                    ps.setString(3, u.passwordHash); ps.setString(4, u.role);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("DB sync skipped (users): " + e.getMessage());
        }
    }

    public boolean exists(String userId) { return users.containsKey(userId); }
    public int count() { return users.size(); }

    /** Register a new user. Returns null on success, or an error message. */
    public String register(String userId, String username, String password, String role) {
        if (userId == null || userId.trim().isEmpty()) return "User ID cannot be empty.";
        if (username == null || username.trim().isEmpty()) return "Username cannot be empty.";
        if (password == null || password.isEmpty())       return "Password cannot be empty.";
        if (role == null || role.trim().isEmpty())        return "Role cannot be empty.";
        String r = role.trim().toUpperCase();
        if (!r.equals("ADMIN") && !r.equals("COACH") && !r.equals("ATHLETE"))
            return "Role must be Admin, Coach, or Athlete.";
        if (users.containsKey(userId)) return "User ID '" + userId + "' already exists.";
        users.put(userId, new User(userId, username, PasswordHash.sha256(password), r));
        save();
        return null;
    }

    /** Validates credentials; returns the User on success, else null. */
    public User login(String userId, String password) {
        User u = users.get(userId);
        if (u == null) return null;
        if (!u.passwordHash.equals(PasswordHash.sha256(password))) return null;
        return u;
    }

    public Collection<User> all() { return users.values(); }

    public boolean delete(String userId) {
        if (users.remove(userId) != null) { save(); return true; }
        return false;
    }
}