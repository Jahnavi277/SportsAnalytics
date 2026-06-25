package sportsanalytics.main;

import sportsanalytics.auth.UserManager;
import sportsanalytics.model.*;
import sportsanalytics.trees.AVLTree;
import sportsanalytics.multiway.BTree;
import sportsanalytics.graphs.TournamentGraph;
import sportsanalytics.shortestpath.ShortestPaths;
import sportsanalytics.sorting.SortAlgorithms;
import sportsanalytics.greedydp.GreedyDP;

import java.util.*;

/**
 * SportsAnalytics - Athlete Performance & Tournament Management System.
 *
 * Features:
 *   - Console login + user registration (CSV-backed).
 *   - Role-based menus (Admin / Coach / Athlete).
 *   - CSV persistence for users, athletes, teams, matches, tournaments,
 *     training sessions, and performance records.
 *   - All 6 DSA modules wired to live data.
 */
public class SportsAnalyticsApp {

    private static final Scanner SC = new Scanner(System.in);

    private static final UserManager        USERS   = new UserManager();
    private static final AthleteManager     ATH     = new AthleteManager();
    private static final TeamManager        TEAMS   = new TeamManager();
    private static final MatchManager       MATCH   = new MatchManager();
    private static final TournamentManager  TOURN   = new TournamentManager();
    private static final TrainingManager    TRAIN   = new TrainingManager();
    private static final PerformanceManager PERF    = new PerformanceManager();

    // Auxiliary in-memory DSA structures (M1–M3)
    private static final AVLTree         AVL   = new AVLTree();
    private static final BTree           BTREE = new BTree(3);
    private static final TournamentGraph GRAPH = new TournamentGraph(10);

    public static void main(String[] args) {
        banner();
        populateAuxStructures();

        while (true) {
            System.out.println();
            System.out.println("  1. Register New User");
            System.out.println("  2. Login");
            System.out.println("  3. Exit");
            String c = prompt("Choose an option");
            switch (c) {
                case "1": registerFlow(); break;
                case "2":
                    User u = loginFlow();
                    if (u != null) mainMenu(u);
                    break;
                case "3":
                    System.out.println("Goodbye.");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void banner() {
        System.out.println("=========================================================");
        System.out.println(" SportsAnalytics - Athlete Performance & Tournament      ");
        System.out.println(" Management System                                       ");
        System.out.println("=========================================================");
    }

    private static void populateAuxStructures() {
        List<Athlete> all = ATH.listAll();
        for (Athlete a : all) {
            AVL.insert(a);
            BTREE.insert(a.id);
        }
        // Build sample graph edges from matches
        int edge = 0;
        for (Match m : MATCH.all()) {
            if (edge < 9) { GRAPH.addEdge(edge % 10, (edge + 1) % 10, edge + 1); edge++; }
        }
        System.out.printf("Loaded %d users, %d athletes, %d teams, %d matches, %d tournaments, %d sessions, %d perf records.%n",
            USERS.count(), all.size(), TEAMS.count(), MATCH.count(), TOURN.count(),
            TRAIN.count(), PERF.count());
    }

    // ---- Auth flows ----

    private static void registerFlow() {
        System.out.println("\n-- Register New User --");
        String uid  = prompt("Enter User ID");
        String un   = prompt("Enter Username");
        String pw   = prompt("Enter Password");
        String role = prompt("Enter Role (Admin/Coach/Athlete)");
        String err  = USERS.register(uid, un, pw, role);
        if (err == null) System.out.println("Registration successful. You can now login.");
        else             System.out.println("Error: " + err);
    }

    private static User loginFlow() {
        System.out.println();
        System.out.println("SportsAnalytics - Athlete Performance & Tournament Management System");
        System.out.println();
        String uid = prompt("Enter User ID");
        String pw  = prompt("Enter Password");
        User u = USERS.login(uid, pw);
        if (u == null) { System.out.println("Invalid User ID or Password."); return null; }
        System.out.println("Login Successful! Welcome, " + u.username + " (" + u.role + ")");
        return u;
    }

    // ---- Role-based menus ----

    private static void mainMenu(User u) {
        while (true) {
            System.out.println("\n---------------- " + u.role + " Menu ----------------");
            if (u.role.equals("ADMIN")) {
                System.out.println("  1. Manage Athletes");
                System.out.println("  2. Manage Teams");
                System.out.println("  3. Schedule Matches");
                System.out.println("  4. Manage Tournaments");
                System.out.println("  5. Update Athlete Ranking");
                System.out.println("  6. DSA Analytics Dashboard");
                System.out.println("  7. Manage Users");
                System.out.println("  8. Training Sessions");
                System.out.println("  9. Performance Records");
                System.out.println("  0. Logout");
            } else if (u.role.equals("COACH")) {
                System.out.println("  1. Manage Athletes");
                System.out.println("  2. Manage Teams");
                System.out.println("  3. Schedule Matches");
                System.out.println("  5. Update Athlete Ranking");
                System.out.println("  6. DSA Analytics Dashboard");
                System.out.println("  8. Training Sessions");
                System.out.println("  9. Performance Records");
                System.out.println("  0. Logout");
            } else { // ATHLETE
                System.out.println("  A. View My Profile");
                System.out.println("  B. View Rankings");
                System.out.println("  C. My Training Sessions");
                System.out.println("  D. My Performance Records");
                System.out.println("  0. Logout");
            }
            String c = prompt("Choose an option");
            if (c.equals("0")) { System.out.println("Logged out."); return; }

            switch (c.toUpperCase()) {
                case "1": if (canManageAthletes(u)) athleteMenu();    else deny(); break;
                case "2": if (canManageTeams(u))    teamMenu();        else deny(); break;
                case "3": if (canManageTeams(u))    matchMenu();       else deny(); break;
                case "4": if (u.role.equals("ADMIN")) tournamentMenu();else deny(); break;
                case "5": if (canManageAthletes(u)) updateRanking();   else deny(); break;
                case "6": if (canManageAthletes(u)) dsaDashboard();    else deny(); break;
                case "7": if (u.role.equals("ADMIN")) userMenu();      else deny(); break;
                case "8": if (canManageAthletes(u)) trainingMenu();    else deny(); break;
                case "9": if (canManageAthletes(u)) performanceMenu(); else deny(); break;
                case "A": if (u.role.equals("ATHLETE")) viewMyProfile(u); else deny(); break;
                case "B": viewRankings(); break;
                case "C": if (u.role.equals("ATHLETE")) myTraining(u); else deny(); break;
                case "D": if (u.role.equals("ATHLETE")) myPerf(u);     else deny(); break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static boolean canManageAthletes(User u) { return !u.role.equals("ATHLETE"); }
    private static boolean canManageTeams(User u)    { return !u.role.equals("ATHLETE"); }
    private static void deny() { System.out.println("Access denied for your role."); }

    // ---- Athlete CRUD ----

    private static void athleteMenu() {
        while (true) {
            System.out.println("\n-- Athletes (" + ATH.count() + ") --");
            System.out.println("  1. Add  2. Update  3. Delete  4. Search  5. List  0. Back");
            String c = prompt("Choose");
            switch (c) {
                case "1": addAthlete();    break;
                case "2": updateAthlete(); break;
                case "3": deleteAthlete(); break;
                case "4": searchAthlete(); break;
                case "5": listAthletes();  break;
                case "0": return;
                default: System.out.println("Invalid.");
            }
        }
    }

    private static void addAthlete() {
        Integer id = promptInt("AthleteID"); if (id == null) return;
        if (ATH.searchById(id) != null) { System.out.println("ID exists."); return; }
        String name  = prompt("Name");
        Integer age  = promptInt("Age");
        String sport = prompt("Sport");
        String team  = prompt("Team");
        Integer rank = promptInt("Ranking");
        Double score = promptDouble("Performance score");
        String stats = prompt("Performance statistics");
        Athlete a = new Athlete(id, nz(name), age==null?0:age, nz(sport), nz(team),
                                rank==null?0:rank, score==null?0:score, nz(stats));
        if (ATH.add(a)) { AVL.insert(a); BTREE.insert(a.id); System.out.println("Added: " + a); }
        else System.out.println("Could not add.");
    }

    private static void updateAthlete() {
        Integer id = promptInt("AthleteID"); if (id == null) return;
        Athlete a = ATH.searchById(id);
        if (a == null) { System.out.println("Not found."); return; }
        System.out.println("Current: " + a);
        System.out.println("Press ENTER to keep current value.");
        String name  = prompt("New name");
        Integer age  = promptIntOptional("New age");
        String sport = prompt("New sport");
        String team  = prompt("New team");
        Integer rank = promptIntOptional("New ranking");
        Double score = promptDoubleOptional("New score");
        String stats = prompt("New stats");
        ATH.update(id, name, age, sport, team, rank, score, stats);
        System.out.println("Updated: " + ATH.searchById(id));
    }

    private static void deleteAthlete() {
        Integer id = promptInt("AthleteID"); if (id == null) return;
        System.out.println(ATH.delete(id) ? "Deleted." : "Not found.");
    }

    private static void searchAthlete() {
        System.out.println("1. By ID  2. By Name");
        String c = prompt("Choose");
        if (c.equals("1")) {
            Integer id = promptInt("AthleteID"); if (id == null) return;
            Athlete a = ATH.searchById(id);
            System.out.println(a == null ? "Not found." : a);
        } else if (c.equals("2")) {
            String q = prompt("Name contains");
            List<Athlete> r = ATH.searchByName(q);
            if (r.isEmpty()) System.out.println("No matches.");
            else r.forEach(System.out::println);
        }
    }

    private static void listAthletes() {
        List<Athlete> all = ATH.listAll();
        if (all.isEmpty()) System.out.println("No athletes.");
        else all.forEach(System.out::println);
    }

    // ---- Teams ----

    private static void teamMenu() {
        while (true) {
            System.out.println("\n-- Teams (" + TEAMS.count() + ") --");
            System.out.println("  1. Add  2. Delete  3. List  0. Back");
            String c = prompt("Choose");
            switch (c) {
                case "1": {
                    Integer id = promptInt("TeamID"); if (id == null) break;
                    String n = prompt("Name"); String s = prompt("Sport"); String co = prompt("Coach");
                    if (TEAMS.add(new Team(id, nz(n), nz(s), nz(co)))) System.out.println("Team created.");
                    else System.out.println("ID exists.");
                    break;
                }
                case "2": {
                    Integer id = promptInt("TeamID"); if (id == null) break;
                    System.out.println(TEAMS.delete(id) ? "Deleted." : "Not found.");
                    break;
                }
                case "3":
                    if (TEAMS.all().isEmpty()) System.out.println("No teams.");
                    else TEAMS.all().forEach(System.out::println);
                    break;
                case "0": return;
            }
        }
    }

    // ---- Matches ----

    private static void matchMenu() {
        while (true) {
            System.out.println("\n-- Matches (" + MATCH.count() + ") --");
            System.out.println("  1. Schedule  2. Delete  3. List  4. Recent (stack)  0. Back");
            String c = prompt("Choose");
            switch (c) {
                case "1": {
                    Integer id = promptInt("MatchID"); if (id == null) break;
                    String a = prompt("Team A"); String b = prompt("Team B");
                    String d = prompt("Date (YYYY-MM-DD)"); String v = prompt("Venue");
                    String r = prompt("Result (or blank)");
                    Match candidate = new Match(id, nz(a), nz(b), nz(d), nz(v), nz(r));
                    if (MATCH.get(id) != null) {
                        System.out.println("MatchID already exists.");
                    } else {
                        Match conflict = MATCH.findConflict(candidate);
                        if (conflict != null) {
                            System.out.println("Conflict: " + nz(v) + " is already booked on " +
                                nz(d) + " (Match " + conflict.matchId + ": " +
                                conflict.teamA + " vs " + conflict.teamB + ").");
                            List<MatchManager.Suggestion> options = MATCH.suggestSlots(candidate, 30);
                            if (options.isEmpty()) {
                                System.out.println("No free slot found in the next 30 days at this venue.");
                            } else {
                                System.out.println("Suggested alternatives:");
                                for (int i = 0; i < options.size(); i++)
                                    System.out.println("  " + (i + 1) + ". " + options.get(i));
                                String pick = prompt("Apply suggestion # (or blank to cancel)");
                                if (pick != null && !pick.isBlank()) {
                                    try {
                                        MatchManager.Suggestion chosen = options.get(Integer.parseInt(pick.trim()) - 1);
                                        Match adjusted = new Match(id, candidate.teamA, candidate.teamB,
                                            chosen.date, chosen.venue, candidate.result);
                                        System.out.println(MATCH.add(adjusted)
                                            ? "Scheduled at " + chosen.date + " @ " + chosen.venue + "."
                                            : "Could not schedule match.");
                                    } catch (Exception ex) {
                                        System.out.println("Invalid selection. Match not scheduled.");
                                    }
                                }
                            }
                        } else if (MATCH.add(candidate)) {
                            System.out.println("Scheduled.");
                        } else {
                            System.out.println("Could not schedule match.");
                        }
                    }
                    break;
                }
                case "2": {
                    Integer id = promptInt("MatchID"); if (id == null) break;
                    System.out.println(MATCH.delete(id) ? "Deleted." : "Not found.");
                    break;
                }
                case "3":
                    if (MATCH.all().isEmpty()) System.out.println("No matches.");
                    else MATCH.all().forEach(System.out::println);
                    break;
                case "4":
                    if (MATCH.recent().isEmpty()) System.out.println("No recent matches.");
                    else MATCH.recent().forEach(System.out::println);
                    break;
                case "0": return;
            }
        }
    }

    // ---- Tournaments ----

    private static void tournamentMenu() {
        while (true) {
            System.out.println("\n-- Tournaments (" + TOURN.count() + ") --");
            System.out.println("  1. Create  2. Delete  3. List  0. Back");
            String c = prompt("Choose");
            switch (c) {
                case "1": {
                    Integer id = promptInt("TournamentID"); if (id == null) break;
                    String n = prompt("Name"); String s = prompt("Sport");
                    String sd = prompt("Start date"); String ed = prompt("End date");
                    Tournament candidate = new Tournament(id, nz(n), nz(s), nz(sd), nz(ed));
                    if (TOURN.get(id) != null) {
                        System.out.println("TournamentID already exists.");
                    } else if (TournamentManager.invalidDateRange(candidate)) {
                        System.out.println("Invalid dates: start date is after end date.");
                    } else {
                        Tournament conflict = TOURN.findConflict(candidate);
                        if (conflict != null) {
                            System.out.println("Conflict: another " + nz(s) + " tournament (\"" +
                                conflict.name + "\", id " + conflict.tournamentId + ") overlaps these dates.");
                        } else if (TOURN.add(candidate)) {
                            System.out.println("Created.");
                        } else {
                            System.out.println("Could not create tournament.");
                        }
                    }
                    break;
                }
                case "2": {
                    Integer id = promptInt("TournamentID"); if (id == null) break;
                    System.out.println(TOURN.delete(id) ? "Deleted." : "Not found.");
                    break;
                }
                case "3":
                    if (TOURN.all().isEmpty()) System.out.println("No tournaments.");
                    else TOURN.all().forEach(System.out::println);
                    break;
                case "0": return;
            }
        }
    }

    // ---- Training Sessions ----

    private static void trainingMenu() {
        while (true) {
            System.out.println("\n-- Training Sessions (" + TRAIN.count() + ") --");
            System.out.println("  1. Add  2. Delete  3. List All  4. Sessions for Athlete");
            System.out.println("  5. LIS Duration (M6)  6. Cumulative Intensity (M2 Fenwick)  0. Back");
            String c = prompt("Choose");
            switch (c) {
                case "1": {
                    Integer sid  = promptInt("SessionID");       if (sid  == null) break;
                    Integer aid  = promptInt("AthleteID");       if (aid  == null) break;
                    String  date = prompt("Date (YYYY-MM-DD)");
                    String  type = prompt("Type");
                    Integer dur  = promptInt("Duration (mins)"); if (dur  == null) break;
                    Double  inty = promptDouble("Intensity (0-10)"); if (inty == null) break;
                    String  note = prompt("Notes");
                    if (TRAIN.add(new TrainingSession(sid, aid, nz(date), nz(type), dur, inty, nz(note))))
                        System.out.println("Session added.");
                    else System.out.println("SessionID exists.");
                    break;
                }
                case "2": {
                    Integer id = promptInt("SessionID"); if (id == null) break;
                    System.out.println(TRAIN.delete(id) ? "Deleted." : "Not found.");
                    break;
                }
                case "3":
                    if (TRAIN.all().isEmpty()) System.out.println("No sessions.");
                    else TRAIN.all().forEach(System.out::println);
                    break;
                case "4": {
                    Integer aid = promptInt("AthleteID"); if (aid == null) break;
                    List<TrainingSession> list = TRAIN.forAthlete(aid);
                    if (list.isEmpty()) System.out.println("None found.");
                    else list.forEach(System.out::println);
                    break;
                }
                case "5": {
                    Integer aid = promptInt("AthleteID"); if (aid == null) break;
                    int lis = TRAIN.lisDuration(aid);
                    System.out.println("LIS of training durations for athlete " + aid + ": " + lis);
                    System.out.println("(Longest increasing training load trend length — M6 DP)");
                    break;
                }
                case "6": {
                    Integer aid = promptInt("AthleteID"); if (aid == null) break;
                    Integer upto = promptInt("Up to session index (0-based)"); if (upto == null) break;
                    long ci = TRAIN.cumulativeIntensity(aid, upto);
                    System.out.println("Cumulative intensity (x10) up to index " + upto + ": " + ci);
                    System.out.println("(Fenwick Tree prefix sum — M2)");
                    break;
                }
                case "0": return;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ---- Performance Records ----

    private static void performanceMenu() {
        while (true) {
            System.out.println("\n-- Performance Records (" + PERF.count() + ") --");
            System.out.println("  1. Add  2. Delete  3. List All  4. For Athlete");
            System.out.println("  5. Range Query by Score (M2 B+Tree)  6. Segment Range Sum (M2)  0. Back");
            String c = prompt("Choose");
            switch (c) {
                case "1": {
                    Integer rid  = promptInt("RecordID");     if (rid  == null) break;
                    Integer aid  = promptInt("AthleteID");    if (aid  == null) break;
                    String  sea  = prompt("Season (e.g. 2024-Q2)");
                    Integer mid  = promptInt("MatchID (0 if none)"); if (mid == null) break;
                    Double  snap = promptDouble("Score Snapshot"); if (snap == null) break;
                    String  met  = prompt("Metric");
                    Double  val  = promptDouble("Value");     if (val  == null) break;
                    if (PERF.add(new PerformanceRecord(rid, aid, nz(sea), mid, snap, nz(met), val)))
                        System.out.println("Record added.");
                    else System.out.println("RecordID exists.");
                    break;
                }
                case "2": {
                    Integer id = promptInt("RecordID"); if (id == null) break;
                    System.out.println(PERF.delete(id) ? "Deleted." : "Not found.");
                    break;
                }
                case "3":
                    if (PERF.all().isEmpty()) System.out.println("No records.");
                    else PERF.all().forEach(System.out::println);
                    break;
                case "4": {
                    Integer aid = promptInt("AthleteID"); if (aid == null) break;
                    List<PerformanceRecord> list = PERF.forAthlete(aid);
                    if (list.isEmpty()) System.out.println("None found.");
                    else list.forEach(System.out::println);
                    break;
                }
                case "5": {
                    Double lo = promptDouble("Score lo"); if (lo == null) break;
                    Double hi = promptDouble("Score hi"); if (hi == null) break;
                    List<PerformanceRecord> res = PERF.rangeByScore(lo, hi);
                    if (res.isEmpty()) System.out.println("No records in range.");
                    else { System.out.println("Records with score in [" + lo + "," + hi + "]:"); res.forEach(System.out::println); }
                    System.out.println("(B+ Tree range query — M2)");
                    break;
                }
                case "6": {
                    Integer aid = promptInt("AthleteID"); if (aid == null) break;
                    Integer l = promptInt("Index l"); if (l == null) break;
                    Integer r = promptInt("Index r"); if (r == null) break;
                    long sum = PERF.rangeScoreSum(aid, l, r);
                    System.out.println("Range score sum (x100) [" + l + "," + r + "] for athlete " + aid + ": " + sum);
                    System.out.println("(Segment Tree range sum — M2)");
                    break;
                }
                case "0": return;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ---- DSA Analytics Dashboard ----

    private static void dsaDashboard() {
        while (true) {
            System.out.println("\n===== DSA Analytics Dashboard =====");
            System.out.println("  M1  - BST/AVL: Sorted Athlete Rankings");
            System.out.println("  M2  - B-Tree Keys / Segment / Fenwick demos");
            System.out.println("  M3  - Graph BFS / DFS / Cycle / MST");
            System.out.println("  M4  - Dijkstra / Floyd-Warshall / Topological Sort");
            System.out.println("  M5  - Sorting (Merge/Quick/Heap/Radix)");
            System.out.println("  M6  - Greedy (Activity/Knapsack) + DP (LIS)");
            System.out.println("  0   - Back");
            String c = prompt("Choose module");
            switch (c.toUpperCase()) {
                case "M1": demoM1(); break;
                case "M2": demoM2(); break;
                case "M3": demoM3(); break;
                case "M4": demoM4(); break;
                case "M5": demoM5(); break;
                case "M6": demoM6(); break;
                case "0": return;
                default: System.out.println("Invalid.");
            }
        }
    }

    private static void demoM1() {
        System.out.println("\n-- M1: BST/AVL Sorted Ranking --");
        List<Athlete> sorted = ATH.listAll(); // BST inorder
        System.out.println("BST Inorder (sorted by AthleteID):");
        sorted.forEach(a -> System.out.println("  " + a.id + " | " + a.name + " | score=" + a.score));
        System.out.println("\nAVL Inorder (balanced):");
        AVL.sortedRanking().forEach(a -> System.out.println("  " + a.id + " | " + a.name));
    }

    private static void demoM2() {
        System.out.println("\n-- M2: B-Tree / Segment Tree / Fenwick --");
        System.out.println("B-Tree sorted keys (AthleteIDs): " + BTREE.sortedKeys());
        // Segment tree demo on performance records of athlete 1
        long segSum = PERF.rangeScoreSum(1, 0, 3);
        System.out.println("Segment Tree: Sum of score snapshots for athlete 1, range [0,3] = " + segSum / 100.0);
        // Fenwick demo on training sessions of athlete 1
        long fenSum = TRAIN.cumulativeIntensity(1, 1);
        System.out.println("Fenwick Tree: Cumulative intensity for athlete 1 up to session index 1 = " + fenSum / 10.0);
    }

    private static void demoM3() {
        System.out.println("\n-- M3: Graph BFS / DFS / Cycle Detection / MST --");
        System.out.println("BFS from node 0: " + GRAPH.bfs(0));
        System.out.println("DFS from node 0: " + GRAPH.dfs(0));
        System.out.println("Has cycle: " + GRAPH.hasCycle());
        System.out.println("Prim's MST total weight: " + GRAPH.primMST());
    }

    private static void demoM4() {
        System.out.println("\n-- M4: Shortest Paths / Topological Sort --");
        int V = 5;
        @SuppressWarnings("unchecked")
        List<int[]>[] adj = new List[V];
        for (int i = 0; i < V; i++) adj[i] = new ArrayList<>();
        // Teams 0-4, edges represent performance distance
        adj[0].add(new int[]{1, 10}); adj[0].add(new int[]{2, 15});
        adj[1].add(new int[]{3, 12}); adj[2].add(new int[]{3, 10});
        adj[3].add(new int[]{4, 5});
        int[] dijk = ShortestPaths.dijkstra(V, adj, 0);
        System.out.println("Dijkstra from team 0: " + Arrays.toString(dijk));

        int[][] edges = {{0,1,10},{0,2,15},{1,3,12},{2,3,10},{3,4,5}};
        int[] bf = ShortestPaths.bellmanFord(V, edges, 0);
        System.out.println("Bellman-Ford from team 0: " + Arrays.toString(bf));

        int INF = ShortestPaths.INF;
        int[][] g = {
            {0,10,15,INF,INF},
            {INF,0,INF,12,INF},
            {INF,INF,0,10,INF},
            {INF,INF,INF,0,5},
            {INF,INF,INF,INF,0}
        };
        int[][] fw = ShortestPaths.floydWarshall(g);
        System.out.println("Floyd-Warshall all-pairs row 0: " + Arrays.toString(fw[0]));

        @SuppressWarnings("unchecked")
        List<Integer>[] dag = new List[V];
        for (int i = 0; i < V; i++) dag[i] = new ArrayList<>();
        dag[0].add(1); dag[0].add(2); dag[1].add(3); dag[2].add(3); dag[3].add(4);
        System.out.println("Topological Sort (match schedule): " + ShortestPaths.topologicalSort(V, dag));
    }

    private static void demoM5() {
        System.out.println("\n-- M5: Sorting Algorithms on Athletes --");
        List<Athlete> all = ATH.listAll();
        if (all.isEmpty()) { System.out.println("No athletes loaded."); return; }
        Athlete[] arr = all.toArray(new Athlete[0]);
        SortAlgorithms.mergeSortByScore(arr);
        System.out.println("Merge Sort (by score desc):");
        for (Athlete a : arr) System.out.println("  " + a.name + " -> " + a.score);

        Athlete[] arr2 = all.toArray(new Athlete[0]);
        SortAlgorithms.quickSortByScore(arr2);
        System.out.println("Quick Sort (by score desc):");
        for (Athlete a : arr2) System.out.println("  " + a.name + " -> " + a.score);

        System.out.println("Heap Sort Top-3 athletes:");
        SortAlgorithms.topKByScore(all.toArray(new Athlete[0]), 3)
            .forEach(a -> System.out.println("  " + a.name + " -> " + a.score));

        int[] ids = all.stream().mapToInt(a -> a.id).toArray();
        SortAlgorithms.radixSortIds(ids);
        System.out.println("Radix Sort (AthleteIDs): " + Arrays.toString(ids));
    }

    private static void demoM6() {
        System.out.println("\n-- M6: Greedy + DP --");

        // Activity selection on match time windows
        int[][] matchWindows = {{0,3},{1,4},{3,5},{0,7},{5,9},{8,11},{2,6}};
        List<Integer> selected = GreedyDP.activitySelection(matchWindows);
        System.out.println("Activity Selection (max non-overlapping matches): indices " + selected);

        // Fractional knapsack - training resources
        double[][] resources = {{60,10},{100,20},{120,30},{80,15}}; // {value, weight}
        double cap = 50;
        double maxVal = GreedyDP.fractionalKnapsack(resources, cap);
        System.out.printf("Fractional Knapsack (training resources, capacity=%s): max value=%.2f%n", cap, maxVal);

        // 0/1 knapsack - team selection
        int[] vals = {90, 85, 70, 60, 95};
        int[] wts  = {20, 15, 10, 8,  25};
        int capacity = 40;
        int best = GreedyDP.knapsack01(vals, wts, capacity);
        System.out.println("0/1 Knapsack (team selection, W=" + capacity + "): best value=" + best);

        // LIS on athlete score snapshots
        List<PerformanceRecord> recs = PERF.forAthlete(1);
        if (!recs.isEmpty()) {
            int[] scores = recs.stream().mapToInt(pr -> (int) pr.scoreSnap).toArray();
            System.out.println("LIS (athlete 1 score trend): " + GreedyDP.lis(scores));
        }
    }

    // ---- Ranking ----

    private static void updateRanking() {
        Integer id = promptInt("AthleteID"); if (id == null) return;
        Athlete a = ATH.searchById(id);
        if (a == null) { System.out.println("Not found."); return; }
        Integer r = promptInt("New ranking"); if (r == null) return;
        ATH.update(id, null, null, null, null, r, null, null);
        System.out.println("Ranking updated: " + ATH.searchById(id));
    }

    // ---- Athlete-self views ----

    private static void viewMyProfile(User u) {
        List<Athlete> matches = ATH.searchByName(u.username);
        if (matches.isEmpty())
            System.out.println("No athlete profile linked to username '" + u.username + "'.");
        else matches.forEach(System.out::println);
    }

    private static void viewRankings() {
        List<Athlete> all = ATH.listAll();
        if (all.isEmpty()) { System.out.println("No athletes."); return; }
        all.stream()
           .sorted(Comparator.comparingInt((Athlete a) -> a.ranking == 0 ? Integer.MAX_VALUE : a.ranking))
           .forEach(a -> System.out.println("Rank " + a.ranking + ": " + a.name
               + " (" + a.sport + ", score=" + a.score + ")"));
    }

    private static void myTraining(User u) {
        List<Athlete> profile = ATH.searchByName(u.username);
        if (profile.isEmpty()) { System.out.println("No athlete profile found."); return; }
        int aid = profile.get(0).id;
        List<TrainingSession> list = TRAIN.forAthlete(aid);
        if (list.isEmpty()) System.out.println("No training sessions found.");
        else list.forEach(System.out::println);
    }

    private static void myPerf(User u) {
        List<Athlete> profile = ATH.searchByName(u.username);
        if (profile.isEmpty()) { System.out.println("No athlete profile found."); return; }
        int aid = profile.get(0).id;
        List<PerformanceRecord> list = PERF.forAthlete(aid);
        if (list.isEmpty()) System.out.println("No performance records found.");
        else list.forEach(System.out::println);
    }

    // ---- User Management ----

    private static void userMenu() {
        while (true) {
            System.out.println("\n-- Users (" + USERS.count() + ") --");
            System.out.println("  1. List  2. Register  3. Delete  0. Back");
            String c = prompt("Choose");
            switch (c) {
                case "1":
                    if (USERS.all().isEmpty()) System.out.println("No users.");
                    else USERS.all().forEach(System.out::println);
                    break;
                case "2": registerFlow(); break;
                case "3": {
                    String uid = prompt("User ID to delete");
                    System.out.println(USERS.delete(uid) ? "Deleted." : "Not found.");
                    break;
                }
                case "0": return;
            }
        }
    }

    // ---- Input helpers ----

    private static String nz(String s) { return s == null ? "" : s; }

    private static String prompt(String label) {
        System.out.print(label + ": ");
        if (!SC.hasNextLine()) return "";
        return SC.nextLine().trim();
    }

    private static Integer promptInt(String label) {
        String s = prompt(label);
        if (s.isEmpty()) { System.out.println("Value required."); return null; }
        try { return Integer.parseInt(s); }
        catch (NumberFormatException e) { System.out.println("Invalid integer."); return null; }
    }

    private static Double promptDouble(String label) {
        String s = prompt(label);
        if (s.isEmpty()) { System.out.println("Value required."); return null; }
        try { return Double.parseDouble(s); }
        catch (NumberFormatException e) { System.out.println("Invalid number."); return null; }
    }

    private static Integer promptIntOptional(String label) {
        String s = prompt(label);
        if (s.isEmpty()) return null;
        try { return Integer.parseInt(s); }
        catch (NumberFormatException e) { System.out.println("Invalid, ignored."); return null; }
    }

    private static Double promptDoubleOptional(String label) {
        String s = prompt(label);
        if (s.isEmpty()) return null;
        try { return Double.parseDouble(s); }
        catch (NumberFormatException e) { System.out.println("Invalid, ignored."); return null; }
    }
}
