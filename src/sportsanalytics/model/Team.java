package sportsanalytics.model;

public class Team {
    public int teamId;
    public String name;
    public String sport;
    public String coach;

    public Team(int teamId, String name, String sport, String coach) {
        this.teamId = teamId; this.name = name; this.sport = sport; this.coach = coach;
    }

    @Override public String toString() {
        return String.format("Team[id=%d, name=%s, sport=%s, coach=%s]",
                             teamId, name, sport, coach);
    }
}