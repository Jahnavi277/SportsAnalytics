package sportsanalytics.model;

public class User {
    public String userId;
    public String username;
    public String passwordHash; // SHA-256 hex
    public String role;         // ADMIN, COACH, ATHLETE

    public User(String userId, String username, String passwordHash, String role) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    @Override public String toString() {
        return String.format("User[id=%s, name=%s, role=%s]", userId, username, role);
    }
}