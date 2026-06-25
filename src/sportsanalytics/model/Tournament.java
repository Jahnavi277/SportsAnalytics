package sportsanalytics.model;

public class Tournament {
    public int tournamentId;
    public String name;
    public String sport;
    public String startDate;
    public String endDate;

    public Tournament(int tournamentId, String name, String sport, String startDate, String endDate) {
        this.tournamentId = tournamentId; this.name = name; this.sport = sport;
        this.startDate = startDate; this.endDate = endDate;
    }

    @Override public String toString() {
        return String.format("Tournament[id=%d, name=%s, sport=%s, %s -> %s]",
                             tournamentId, name, sport, startDate, endDate);
    }
}