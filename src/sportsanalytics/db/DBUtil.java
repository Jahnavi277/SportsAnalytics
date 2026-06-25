package sportsanalytics.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private static final String URL = "jdbc:postgresql://localhost:5432/sportsanalytics";
    private static final String USER = "postgres";       // your pgAdmin login role
    private static final String PASSWORD = "panda"; // the password you set in pgAdmin

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

//add to DBUtil.java
public static boolean isAvailable() {
 try (Connection c = getConnection()) { return true; }
 catch (SQLException e) { return false; }
}
}