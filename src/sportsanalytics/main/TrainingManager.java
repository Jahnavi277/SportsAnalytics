package sportsanalytics.main;

import sportsanalytics.csv.CsvUtil;
import java.sql.*;
import sportsanalytics.db.DBUtil;
import sportsanalytics.model.TrainingSession;
import sportsanalytics.multiway.FenwickTree;
import sportsanalytics.multiway.SegmentTree;
import sportsanalytics.greedydp.GreedyDP;

import java.nio.file.Path;
import java.util.*;

/**
 * CRUD + CSV persistence for TrainingSessions.
 * Also exposes Fenwick (M2) and LIS (M6) analytics on session data.
 */
public class TrainingManager {
    public static final String FILE = "training_sessions.csv";
    private final Map<Integer, TrainingSession> sessions = new TreeMap<>();

    public TrainingManager() { load(); }

    private void load() {
        Path p = CsvUtil.dataFile(FILE);
        List<String[]> rows = CsvUtil.read(p);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("sessionId")) continue;
            if (r.length < 7) continue;
            try {
                int id = Integer.parseInt(r[0]);
                sessions.put(id, new TrainingSession(
                    id,
                    Integer.parseInt(r[1]),
                    r[2], r[3],
                    Integer.parseInt(r[4]),
                    Double.parseDouble(r[5]),
                    r[6]));
            } catch (NumberFormatException ignored) {}
        }
    }
    private void save() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"sessionId","athleteId","date","type","durationMins","intensity","notes"});
        for (TrainingSession s : sessions.values())
            rows.add(new String[]{
                String.valueOf(s.sessionId), String.valueOf(s.athleteId),
                s.date, s.type, String.valueOf(s.durationMins),
                String.valueOf(s.intensity), s.notes});
        CsvUtil.write(CsvUtil.dataFile(FILE), rows);
        syncToDb();
    }

    private void syncToDb() {
        try (Connection conn = DBUtil.getConnection()) {
            try (Statement st = conn.createStatement()) { st.executeUpdate("DELETE FROM training_sessions"); }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO training_sessions (session_id,athlete_id,date,type,duration_mins,intensity,notes) VALUES (?,?,?,?,?,?,?)")) {
                for (TrainingSession s : sessions.values()) {
                    ps.setInt(1, s.sessionId); ps.setInt(2, s.athleteId); ps.setString(3, s.date);
                    ps.setString(4, s.type); ps.setInt(5, s.durationMins);
                    ps.setDouble(6, s.intensity); ps.setString(7, s.notes);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("DB sync skipped (training_sessions): " + e.getMessage());
        }
    }
    public boolean add(TrainingSession s) {
        if (sessions.containsKey(s.sessionId)) return false;
        sessions.put(s.sessionId, s); save(); return true;
    }
    public boolean delete(int id) {
        if (sessions.remove(id) == null) return false; save(); return true;
    }
    public TrainingSession get(int id) { return sessions.get(id); }
    public Collection<TrainingSession> all() { return sessions.values(); }
    public int count() { return sessions.size(); }

    /** Sessions for a given athlete, ordered by sessionId. */
    public List<TrainingSession> forAthlete(int athleteId) {
        List<TrainingSession> out = new ArrayList<>();
        for (TrainingSession s : sessions.values())
            if (s.athleteId == athleteId) out.add(s);
        out.sort(Comparator.comparingInt(x -> x.sessionId));
        return out;
    }

    /**
     * Cumulative intensity using Fenwick Tree (M2).
     * Returns prefix sum of intensity*10 for athlete sessions up to index k.
     */
    public long cumulativeIntensity(int athleteId, int upToIndex) {
        List<TrainingSession> list = forAthlete(athleteId);
        if (list.isEmpty() || upToIndex < 0) return 0;
        FenwickTree fen = new FenwickTree(list.size());
        for (int i = 0; i < list.size(); i++)
            fen.update(i, (long)(list.get(i).intensity * 10));
        int end = Math.min(upToIndex, list.size() - 1);
        return fen.prefixSum(end);
    }

    /**
     * LIS on duration sequence for an athlete — reveals improving training load trend (M6).
     * Returns length of the longest increasing subsequence.
     */
    public int lisDuration(int athleteId) {
        List<TrainingSession> list = forAthlete(athleteId);
        int[] durs = list.stream().mapToInt(s -> s.durationMins).toArray();
        return GreedyDP.lis(durs);
    }

    /**
     * Segment tree range-sum of durations for sessions in [l, r] index range (M2).
     */
    public long rangeIntensitySum(int athleteId, int l, int r) {
        List<TrainingSession> list = forAthlete(athleteId);
        if (list.isEmpty()) return 0;
        int[] arr = list.stream().mapToInt(s -> (int)(s.intensity * 10)).toArray();
        SegmentTree st = new SegmentTree(arr);
        int lo = Math.max(0, l), hi = Math.min(arr.length - 1, r);
        return lo > hi ? 0 : st.rangeSum(lo, hi);
    }
}
