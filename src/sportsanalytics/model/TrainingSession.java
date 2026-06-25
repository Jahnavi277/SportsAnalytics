package sportsanalytics.model;

/**
 * Represents a training session for an athlete.
 * Used in Training Analytics (LIS for improvement trends, Fenwick/Segment for cumulative stats).
 */
public class TrainingSession {
    public int sessionId;
    public int athleteId;
    public String date;
    public String type;       // e.g. Endurance, Strength, Skill
    public int durationMins;
    public double intensity;  // 0.0 – 10.0
    public String notes;

    public TrainingSession(int sessionId, int athleteId, String date, String type,
                           int durationMins, double intensity, String notes) {
        this.sessionId   = sessionId;
        this.athleteId   = athleteId;
        this.date        = date;
        this.type        = type;
        this.durationMins = durationMins;
        this.intensity   = intensity;
        this.notes       = notes;
    }

    @Override public String toString() {
        return String.format(
            "TrainingSession[id=%d, athlete=%d, date=%s, type=%s, dur=%dmin, intensity=%.1f, notes=%s]",
            sessionId, athleteId, date, type, durationMins, intensity, notes);
    }
}
