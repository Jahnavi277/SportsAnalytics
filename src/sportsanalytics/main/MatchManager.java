package sportsanalytics.main;
import sportsanalytics.csv.CsvUtil;

import sportsanalytics.model.Match;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.sql.*;
import sportsanalytics.db.DBUtil;

/**
 * CRUD + CSV persistence for Matches. Loaded matches are also pushed onto
 * a Queue (scheduled order) and a Stack (recent first) to satisfy the
 * "populate Queues and Stacks automatically" requirement.
 */
public class MatchManager {
    public static final String FILE = "matches.csv";
    private final Map<Integer, Match> matches = new TreeMap<>();
    private final Deque<Match> scheduleQueue = new ArrayDeque<>();
    private final Deque<Match> recentStack   = new ArrayDeque<>();

    public MatchManager() { load(); }

    private void load() {
        Path p = CsvUtil.dataFile(FILE);
        List<String[]> rows = CsvUtil.read(p);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("matchId")) continue;
            if (r.length < 6) continue;
            try {
                int id = Integer.parseInt(r[0]);
                Match m = new Match(id, r[1], r[2], r[3], r[4], r[5]);
                matches.put(id, m);
                scheduleQueue.offer(m);
                recentStack.push(m);
            } catch (NumberFormatException ignored) {}
        }
    }

    private void save() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"matchId","teamA","teamB","date","venue","result"});
        for (Match m : matches.values())
            rows.add(new String[]{String.valueOf(m.matchId), m.teamA, m.teamB,
                                  m.date, m.venue, m.result});
        CsvUtil.write(CsvUtil.dataFile(FILE), rows);
        syncToDb();
    }

    private void syncToDb() {
        try (Connection conn = DBUtil.getConnection()) {
            try (Statement st = conn.createStatement()) { st.executeUpdate("DELETE FROM matches"); }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO matches (match_id,team_a,team_b,date,venue,result) VALUES (?,?,?,?,?,?)")) {
                for (Match m : matches.values()) {
                    ps.setInt(1, m.matchId); ps.setString(2, m.teamA); ps.setString(3, m.teamB);
                    ps.setString(4, m.date); ps.setString(5, m.venue); ps.setString(6, m.result);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("DB sync skipped (matches): " + e.getMessage());
        }
    }
    /**
     * Returns a conflicting match if scheduling {@code m} would collide with an
     * already-scheduled match, or {@code null} if there is no conflict.
     * A collision occurs when another match (different matchId) shares the same
     * date AND the same venue — regardless of which teams are involved, since a
     * venue can only host one match at a time.
     */
    public Match findConflict(Match m) {
        for (Match other : matches.values()) {
            if (other.matchId == m.matchId) continue;
            if (eq(other.date, m.date) && eq(other.venue, m.venue)) return other;
        }
        return null;
    }

    private static boolean eq(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    /** Schedules a match. Fails if the matchId already exists or if the venue
     *  is already booked for another match on the same date. */
    public boolean add(Match m) {
        if (matches.containsKey(m.matchId)) return false;
        if (findConflict(m) != null) return false;
        matches.put(m.matchId, m);
        scheduleQueue.offer(m);
        recentStack.push(m);
        save();
        return true;
    }
    public boolean delete(int id) {
        Match m = matches.remove(id);
        if (m == null) return false;
        scheduleQueue.remove(m); recentStack.remove(m);
        save(); return true;
    }
    public Match get(int id) { return matches.get(id); }
    public Collection<Match> all() { return matches.values(); }
    public Deque<Match> queue() { return scheduleQueue; }
    public Deque<Match> recent() { return recentStack; }
    public int count() { return matches.size(); }

    // ---------------------------------------------------------------
    // Conflict-aware scheduler
    // ---------------------------------------------------------------

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    /** A free slot the scheduler can offer instead of a colliding one. */
    public static class Suggestion {
        public final String date;
        public final String venue;
        public final String reason;
        public Suggestion(String date, String venue, String reason) {
            this.date = date; this.venue = venue; this.reason = reason;
        }
        @Override public String toString() {
            return date + " @ " + venue + " (" + reason + ")";
        }
    }

    /** Distinct venues seen across all scheduled matches, in first-seen order. */
    private List<String> knownVenues() {
        LinkedHashSet<String> v = new LinkedHashSet<>();
        for (Match m : matches.values()) if (m.venue != null && !m.venue.isBlank()) v.add(m.venue);
        return new ArrayList<>(v);
    }

    /** True if no other match (excluding excludeId) already occupies this date+venue. */
    private boolean isFree(String date, String venue, Integer excludeId) {
        for (Match other : matches.values()) {
            if (excludeId != null && other.matchId == excludeId) continue;
            if (eq(other.date, date) && eq(other.venue, venue)) return false;
        }
        return true;
    }

    /**
     * Suggests free slots for a match that currently collides, without the
     * caller needing to know anything about how scheduling is implemented.
     * Strategy (in order of preference, since they minimize disruption to the
     * organizer's original plan):
     *   1. Same date, a different venue that's unbooked.
     *   2. Same venue, the nearest future date (up to {@code maxDaysAhead})
     *      that's unbooked.
     * Returns up to 2 suggestions (may be fewer if none are found).
     */
    public List<Suggestion> suggestSlots(Match m, int maxDaysAhead) {
        List<Suggestion> out = new ArrayList<>();

        // 1) Same date, alternate venue.
        for (String venue : knownVenues()) {
            if (eq(venue, m.venue)) continue;
            if (isFree(m.date, venue, m.matchId)) {
                out.add(new Suggestion(m.date, venue, "same date, free venue"));
                break;
            }
        }

        // 2) Same venue, nearest free date.
        LocalDate start;
        try {
            start = LocalDate.parse(m.date, ISO);
        } catch (DateTimeParseException | NullPointerException ex) {
            start = null;
        }
        if (start != null) {
            for (int delta = 1; delta <= maxDaysAhead; delta++) {
                String candidateDate = start.plusDays(delta).format(ISO);
                if (isFree(candidateDate, m.venue, m.matchId)) {
                    out.add(new Suggestion(candidateDate, m.venue,
                        "same venue, next free date (+" + delta + "d)"));
                    break;
                }
            }
        }

        return out;
    }
}