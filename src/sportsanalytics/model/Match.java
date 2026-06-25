package sportsanalytics.model;

public class Match {
    public int matchId;
    public String teamA;
    public String teamB;
    public String date;
    public String venue;
    public String result;

    public Match(int matchId, String teamA, String teamB, String date, String venue, String result) {
        this.matchId = matchId; this.teamA = teamA; this.teamB = teamB;
        this.date = date; this.venue = venue; this.result = result;
    }

    @Override public String toString() {
        return String.format("Match[id=%d, %s vs %s, date=%s, venue=%s, result=%s]",
                             matchId, teamA, teamB, date, venue, result);
    }
}