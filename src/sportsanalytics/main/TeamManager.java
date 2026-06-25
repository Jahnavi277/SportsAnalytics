package sportsanalytics.main;

import sportsanalytics.csv.CsvUtil;

import sportsanalytics.model.Team;

import java.nio.file.Path;
import java.util.*;
import java.sql.*;
import sportsanalytics.db.DBUtil;
/** CRUD + CSV persistence for Teams. */
public class TeamManager {
    public static final String FILE = "teams.csv";
    private final Map<Integer, Team> teams = new TreeMap<>();

    public TeamManager() { load(); }

    private void load() {
        Path p = CsvUtil.dataFile(FILE);
        List<String[]> rows = CsvUtil.read(p);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("teamId")) continue;
            if (r.length < 4) continue;
            try {
                int id = Integer.parseInt(r[0]);
                teams.put(id, new Team(id, r[1], r[2], r[3]));
            } catch (NumberFormatException ignored) {}
        }
    }

    private void save() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"teamId","name","sport","coach"});
        for (Team t : teams.values())
            rows.add(new String[]{String.valueOf(t.teamId), t.name, t.sport, t.coach});
        CsvUtil.write(CsvUtil.dataFile(FILE), rows);
        syncToDb();
    }

    private void syncToDb() {
        try (Connection conn = DBUtil.getConnection()) {
            try (Statement st = conn.createStatement()) { st.executeUpdate("DELETE FROM teams"); }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO teams (team_id,name,sport,coach) VALUES (?,?,?,?)")) {
                for (Team t : teams.values()) {
                    ps.setInt(1, t.teamId); ps.setString(2, t.name);
                    ps.setString(3, t.sport); ps.setString(4, t.coach);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("DB sync skipped (teams): " + e.getMessage());
        }
    }
    public boolean add(Team t) {
        if (teams.containsKey(t.teamId)) return false;
        teams.put(t.teamId, t); save(); return true;
    }
    public boolean delete(int id) {
        if (teams.remove(id) == null) return false; save(); return true;
    }
    public Team get(int id) { return teams.get(id); }
    public Collection<Team> all() { return teams.values(); }
    public int count() { return teams.size(); }
}