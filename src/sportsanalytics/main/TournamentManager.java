package sportsanalytics.main;

import sportsanalytics.csv.CsvUtil;
import sportsanalytics.model.Tournament;

import java.nio.file.Path;
import java.util.*;
import java.sql.*;
import sportsanalytics.db.DBUtil;

/** CRUD + CSV persistence for Tournaments. */
public class TournamentManager {
    public static final String FILE = "tournaments.csv";
    private final Map<Integer, Tournament> ts = new TreeMap<>();

    public TournamentManager() { load(); }

    private void load() {
        Path p = CsvUtil.dataFile(FILE);
        List<String[]> rows = CsvUtil.read(p);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("tournamentId")) continue;
            if (r.length < 5) continue;
            try {
                int id = Integer.parseInt(r[0]);
                ts.put(id, new Tournament(id, r[1], r[2], r[3], r[4]));
            } catch (NumberFormatException ignored) {}
        }
    }

    private void save() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"tournamentId","name","sport","startDate","endDate"});
        for (Tournament t : ts.values())
            rows.add(new String[]{String.valueOf(t.tournamentId), t.name, t.sport,
                                  t.startDate, t.endDate});
        CsvUtil.write(CsvUtil.dataFile(FILE), rows);
        syncToDb();
    }

    private void syncToDb() {
        try (Connection conn = DBUtil.getConnection()) {
            try (Statement st = conn.createStatement()) { st.executeUpdate("DELETE FROM tournaments"); }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO tournaments (tournament_id,name,sport,start_date,end_date) VALUES (?,?,?,?,?)")) {
                for (Tournament t : ts.values()) {
                    ps.setInt(1, t.tournamentId); ps.setString(2, t.name); ps.setString(3, t.sport);
                    ps.setString(4, t.startDate); ps.setString(5, t.endDate);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("DB sync skipped (tournaments): " + e.getMessage());
        }
    }
    /**
     * Returns a conflicting tournament if creating {@code t} would collide with
     * an already-scheduled tournament of the same sport whose date range overlaps
     * {@code t}'s date range, or {@code null} if there is no conflict. Dates are
     * compared as ISO strings (YYYY-MM-DD), which sort correctly lexicographically.
     */
    public Tournament findConflict(Tournament t) {
        for (Tournament other : ts.values()) {
            if (other.tournamentId == t.tournamentId) continue;
            if (!eqIgnoreCase(other.sport, t.sport)) continue;
            if (datesOverlap(other.startDate, other.endDate, t.startDate, t.endDate))
                return other;
        }
        return null;
    }

    private static boolean eqIgnoreCase(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    /** True if [aStart,aEnd] and [bStart,bEnd] overlap (inclusive). */
    private static boolean datesOverlap(String aStart, String aEnd, String bStart, String bEnd) {
        if (isBlank(aStart) || isBlank(aEnd) || isBlank(bStart) || isBlank(bEnd)) return false;
        return aStart.compareTo(bEnd) <= 0 && bStart.compareTo(aEnd) <= 0;
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    /** True if the tournament's startDate is after its endDate (invalid range). */
    public static boolean invalidDateRange(Tournament t) {
        if (isBlank(t.startDate) || isBlank(t.endDate)) return false;
        return t.startDate.compareTo(t.endDate) > 0;
    }

    /** Creates a tournament. Fails if the tournamentId already exists, the date
     *  range is invalid (start after end), or it overlaps another tournament of
     *  the same sport. */
    public boolean add(Tournament t) {
        if (ts.containsKey(t.tournamentId)) return false;
        if (invalidDateRange(t)) return false;
        if (findConflict(t) != null) return false;
        ts.put(t.tournamentId, t); save(); return true;
    }
    public boolean delete(int id) {
        if (ts.remove(id) == null) return false; save(); return true;
    }
    public Tournament get(int id) { return ts.get(id); }
    public Collection<Tournament> all() { return ts.values(); }
    public int count() { return ts.size(); }
}