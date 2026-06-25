package sportsanalytics.model;

public class Athlete {
    public int id;
    public String name;
    public int age;
    public String sport;
    public String team;
    public int ranking;
    public double score;          // overall performance score
    public String performanceStats; // free-form stats (e.g. "Goals:12, Assists:5")

    public Athlete(int id, String name, int age, String sport, String team,
                   int ranking, double score, String performanceStats) {
        this.id = id; this.name = name; this.age = age; this.sport = sport;
        this.team = team; this.ranking = ranking; this.score = score;
        this.performanceStats = performanceStats;
    }

    /** Backward-compatible constructor used by some DSA demo helpers. */
    public Athlete(int id, String name, String team, double score) {
        this(id, name, 0, "", team, 0, score, "");
    }

    @Override public String toString() {
        return String.format(
            "Athlete[id=%d, name=%s, age=%d, sport=%s, team=%s, rank=%d, score=%.2f, stats=%s]",
            id, name, age, sport, team, ranking, score, performanceStats);
    }
}
