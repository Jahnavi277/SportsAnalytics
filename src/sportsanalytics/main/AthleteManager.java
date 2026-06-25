package sportsanalytics.main;
import java.sql.*;
import sportsanalytics.db.DBUtil;
import sportsanalytics.model.Athlete;
import sportsanalytics.trees.BST;
import sportsanalytics.csv.CsvUtil;
import java.nio.file.Path;
import java.util.*;

/**
 * CRUD manager for Athlete profiles.
 * Backed by a BST (M1) indexed by AthleteID for fast search/insert/delete,
 * with linear scans for name-based search. Persists every change to
 * data/athletes.csv.
 */
public class AthleteManager {
    public static final String FILE = "athletes.csv";
    private final BST bst = new BST();

    public AthleteManager() { load(); }

    private void load() {
        Path p = CsvUtil.dataFile(FILE);
        List<String[]> rows = CsvUtil.read(p);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("id")) continue;
            if (r.length < 8) continue;
            try {
                bst.insert(new Athlete(
                    Integer.parseInt(r[0]), r[1],
                    Integer.parseInt(r[2]), r[3], r[4],
                    Integer.parseInt(r[5]), Double.parseDouble(r[6]), r[7]));
            } catch (NumberFormatException ignored) {}
        }
    }

    private void save() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"id","name","age","sport","team","ranking","score","stats"});
        for (Athlete a : bst.inorder()) {
            rows.add(new String[]{
                String.valueOf(a.id), a.name, String.valueOf(a.age),
                a.sport, a.team, String.valueOf(a.ranking),
                String.valueOf(a.score), a.performanceStats });
        }
        CsvUtil.write(CsvUtil.dataFile(FILE), rows);
        syncToDb();
    }

    private void syncToDb() {
        String del = "DELETE FROM athletes";
        String ins = "INSERT INTO athletes (id,name,age,sport,team,ranking,score,performance_stats) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection()) {
            try (Statement st = conn.createStatement()) { st.executeUpdate(del); }
            try (PreparedStatement ps = conn.prepareStatement(ins)) {
                for (Athlete a : bst.inorder()) {
                    ps.setInt(1, a.id); ps.setString(2, a.name); ps.setInt(3, a.age);
                    ps.setString(4, a.sport); ps.setString(5, a.team); ps.setInt(6, a.ranking);
                    ps.setDouble(7, a.score); ps.setString(8, a.performanceStats);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("DB sync skipped (athletes): " + e.getMessage());
        }
    }

    public boolean add(Athlete a) {
        if (bst.search(a.id) != null) return false;
        bst.insert(a);
        save();
        return true;
    }

    public Athlete searchById(int id) {
        return bst.search(id);
    }

    public List<Athlete> searchByName(String namePart) {
        List<Athlete> out = new ArrayList<>();
        String q = namePart.toLowerCase();
        for (Athlete a : bst.inorder()) {
            if (a.name.toLowerCase().contains(q)) out.add(a);
        }
        return out;
    }

    public boolean update(int id, String name, Integer age, String sport,
                          String team, Integer ranking, Double score, String stats) {
        Athlete a = bst.search(id);
        if (a == null) return false;
        if (name  != null && !name.isEmpty())  a.name  = name;
        if (age   != null)                     a.age   = age;
        if (sport != null && !sport.isEmpty()) a.sport = sport;
        if (team  != null && !team.isEmpty())  a.team  = team;
        if (ranking != null)                   a.ranking = ranking;
        if (score   != null)                   a.score   = score;
        if (stats != null && !stats.isEmpty()) a.performanceStats = stats;
        save();
        return true;
    }

    public boolean delete(int id) {
        if (bst.search(id) == null) return false;
        bst.delete(id);
        save();
        return true;
    }

    public List<Athlete> listAll() {
        return bst.inorder();
    }

    public int count() {
        return bst.inorder().size();
    }
}
