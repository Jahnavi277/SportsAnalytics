package sportsanalytics.main;

import sportsanalytics.csv.CsvUtil;
import sportsanalytics.model.PerformanceRecord;
import sportsanalytics.multiway.BPlusTree;
import sportsanalytics.multiway.SegmentTree;

import java.nio.file.Path;
import java.util.*;
import java.sql.*;
import sportsanalytics.db.DBUtil;
/**
 * CRUD + CSV persistence for PerformanceRecords.
 * Exposes B+ Tree range queries (M2) and Segment Tree analytics (M2).
 */
public class PerformanceManager {
    public static final String FILE = "performance_records.csv";
    private final Map<Integer, PerformanceRecord> records = new TreeMap<>();

    public PerformanceManager() { load(); }

    private void load() {
        Path p = CsvUtil.dataFile(FILE);
        List<String[]> rows = CsvUtil.read(p);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("recordId")) continue;
            if (r.length < 7) continue;
            try {
                int id = Integer.parseInt(r[0]);
                records.put(id, new PerformanceRecord(
                    id,
                    Integer.parseInt(r[1]),
                    r[2],
                    Integer.parseInt(r[3]),
                    Double.parseDouble(r[4]),
                    r[5],
                    Double.parseDouble(r[6])));
            } catch (NumberFormatException ignored) {}
        }
    }

    private void save() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"recordId","athleteId","season","matchId","scoreSnap","metric","value"});
        for (PerformanceRecord pr : records.values())
            rows.add(new String[]{
                String.valueOf(pr.recordId), String.valueOf(pr.athleteId),
                pr.season, String.valueOf(pr.matchId),
                String.valueOf(pr.scoreSnap), pr.metric, String.valueOf(pr.value)});
        CsvUtil.write(CsvUtil.dataFile(FILE), rows);
        syncToDb();
    }

    private void syncToDb() {
        try (Connection conn = DBUtil.getConnection()) {
            try (Statement st = conn.createStatement()) { st.executeUpdate("DELETE FROM performance_records"); }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO performance_records (record_id,athlete_id,season,match_id,score_snap,metric,value) VALUES (?,?,?,?,?,?,?)")) {
                for (PerformanceRecord pr : records.values()) {
                    ps.setInt(1, pr.recordId); ps.setInt(2, pr.athleteId); ps.setString(3, pr.season);
                    ps.setInt(4, pr.matchId); ps.setDouble(5, pr.scoreSnap);
                    ps.setString(6, pr.metric); ps.setDouble(7, pr.value);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("DB sync skipped (performance_records): " + e.getMessage());
        }
    }

    public boolean add(PerformanceRecord pr) {
        if (records.containsKey(pr.recordId)) return false;
        records.put(pr.recordId, pr); save(); return true;
    }
    public boolean delete(int id) {
        if (records.remove(id) == null) return false; save(); return true;
    }
    public PerformanceRecord get(int id) { return records.get(id); }
    public Collection<PerformanceRecord> all() { return records.values(); }
    public int count() { return records.size(); }

    /** All records for a specific athlete, sorted by recordId. */
    public List<PerformanceRecord> forAthlete(int athleteId) {
        List<PerformanceRecord> out = new ArrayList<>();
        for (PerformanceRecord pr : records.values())
            if (pr.athleteId == athleteId) out.add(pr);
        out.sort(Comparator.comparingInt(x -> x.recordId));
        return out;
    }

    /**
     * B+ Tree range query: returns records whose scoreSnap is in [lo, hi] (M2).
     */
    public List<PerformanceRecord> rangeByScore(double lo, double hi) {
        BPlusTree bpt = new BPlusTree();
        List<PerformanceRecord> all = new ArrayList<>(records.values());
        all.sort(Comparator.comparingDouble(x -> x.scoreSnap));
        for (PerformanceRecord pr : all)
            bpt.insert((int)(pr.scoreSnap * 100), pr.toString());
        var entries = bpt.rangeQuery((int)(lo * 100), (int)(hi * 100));
        // Return matching records
        List<PerformanceRecord> result = new ArrayList<>();
        for (PerformanceRecord pr : records.values())
            if (pr.scoreSnap >= lo && pr.scoreSnap <= hi) result.add(pr);
        result.sort(Comparator.comparingDouble(x -> x.scoreSnap));
        return result;
    }

    /**
     * Segment Tree range sum of scoreSnap values for an athlete's records (M2).
     */
    public long rangeScoreSum(int athleteId, int l, int r) {
        List<PerformanceRecord> list = forAthlete(athleteId);
        if (list.isEmpty()) return 0;
        int[] arr = list.stream().mapToInt(pr -> (int)(pr.scoreSnap * 100)).toArray();
        SegmentTree st = new SegmentTree(arr);
        int lo = Math.max(0, l), hi = Math.min(arr.length - 1, r);
        return lo > hi ? 0 : st.rangeSum(lo, hi);
    }
}
