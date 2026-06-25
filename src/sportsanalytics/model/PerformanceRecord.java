package sportsanalytics.model;

/**
 * A time-series snapshot of an athlete's performance score.
 * Drives Segment Tree range-sum queries and LIS analysis.
 */
public class PerformanceRecord {
    public int recordId;
    public int athleteId;
    public String season;    // e.g. "2024-Q1"
    public int matchId;      // 0 if not match-specific
    public double scoreSnap; // performance score at this point in time
    public String metric;    // e.g. "Goals", "WinRate", "100m"
    public double value;     // raw metric value

    public PerformanceRecord(int recordId, int athleteId, String season,
                              int matchId, double scoreSnap, String metric, double value) {
        this.recordId  = recordId;
        this.athleteId = athleteId;
        this.season    = season;
        this.matchId   = matchId;
        this.scoreSnap = scoreSnap;
        this.metric    = metric;
        this.value     = value;
    }

    @Override public String toString() {
        return String.format(
            "PerfRecord[id=%d, athlete=%d, season=%s, match=%d, score=%.2f, %s=%.2f]",
            recordId, athleteId, season, matchId, scoreSnap, metric, value);
    }
}
