SportsAnalytics - Athlete Performance & Tournament Management System
=====================================================================

Importing into Eclipse
----------------------
  File -> Import -> Existing Projects into Workspace -> Select archive file
  Choose SportsAnalytics.zip, then Finish.
  Run sportsanalytics.main.SportsAnalyticsApp as a Java Application.

Login / Registration
--------------------
When the app starts you see:
  1. Register New User
  2. Login
  3. Exit

Default seed accounts (passwords in plain text for reference):
  User ID : admin1  | Password: Admin@123  | Role: ADMIN
  User ID : coach1  | Password: Coach@123  | Role: COACH
  User ID : U003    | Password: Athlete@123| Role: ATHLETE (maps to Arjun Sharma)

The first time, register at least one ADMIN user. Roles: Admin, Coach, Athlete.

CSV Data Storage (persistent)
-----------------------------
All data is automatically saved to / loaded from CSV files in the `data/`
folder next to the project working directory:

  data/users.csv                User accounts (passwords stored as SHA-256 hash)
  data/athletes.csv             Athletes (BST + AVL + B-Tree populated at startup)
  data/teams.csv                Teams
  data/matches.csv              Matches (also pushed onto Queue + Stack at startup)
  data/tournaments.csv          Tournaments
  data/training_sessions.csv    Training sessions (Fenwick + LIS analytics)
  data/performance_records.csv  Performance snapshots (Segment Tree + B+ Tree)

Every Add / Update / Delete immediately rewrites the corresponding CSV file.

CSV Column Schemas
------------------
athletes.csv           : id, name, age, sport, team, ranking, score, stats
teams.csv              : teamId, name, sport, coach
matches.csv            : matchId, teamA, teamB, date, venue, result
tournaments.csv        : tournamentId, name, sport, startDate, endDate
users.csv              : userId, username, passwordHash, role
training_sessions.csv  : sessionId, athleteId, date, type, durationMins, intensity, notes
performance_records.csv: recordId, athleteId, season, matchId, scoreSnap, metric, value

Role-Based Access
-----------------
  Admin   - All modules, user management, full analytics dashboard.
  Coach   - Athletes, teams, matches, training, performance, analytics.
  Athlete - View own profile, rankings, my training sessions, my perf records.

DSA Modules
-----------
  M1 Trees          : BST, AVL Tree          (sportsanalytics.trees)
                      - BST indexes athlete records by AthleteID
                      - AVL Tree maintains balanced performance database
                      - Inorder traversals generate sorted ranking lists

  M2 Multiway Trees : B-Tree, B+Tree,
                      Segment Tree, Fenwick  (sportsanalytics.multiway)
                      - B-Tree indexes athlete performance keys
                      - B+ Tree for range queries on score snapshots
                      - Segment Tree for cumulative score analytics
                      - Fenwick Tree for cumulative training intensity

  M3 Graphs         : BFS/DFS/Cycle/Prim MST (sportsanalytics.graphs)
                      - TournamentGraph represents teams and match relationships
                      - BFS/DFS analyze tournament progression
                      - Cycle detection in tournament brackets
                      - Prim's MST for training network design

  M4 Shortest Paths : Dijkstra, Bellman-Ford,
                      Floyd-Warshall, TopSort (sportsanalytics.shortestpath)
                      - Dijkstra for optimal match progression paths
                      - Bellman-Ford for weighted competition rankings
                      - Floyd-Warshall for all-team comparisons
                      - Topological Sort for match scheduling

  M5 Sorting        : Merge/Quick/Heap/
                      Counting/Radix         (sportsanalytics.sorting)
                      - Merge Sort: athletes by performance score
                      - Quick Sort: rank players by score
                      - Heap Sort: identify top-K athletes
                      - Radix/Counting Sort: sort athlete IDs

  M6 Greedy + DP    : Activity Selection,
                      Fractional & 0/1 Knap,
                      LIS                    (sportsanalytics.greedydp)
                      - Activity Selection: max non-overlapping matches
                      - Fractional Knapsack: training resource allocation
                      - 0/1 Knapsack: team selection strategy
                      - LIS: athlete improvement trend analysis

New Features Added
------------------
  1. TrainingSession model + TrainingManager  (training analytics)
  2. PerformanceRecord model + PerformanceManager (time-series scoring)
  3. training_sessions.csv and performance_records.csv data files
  4. Full DSA Analytics Dashboard (Admin/Coach menu option 6)
     - Each module (M1–M6) has a live demo using real loaded data
  5. Athlete self-service: view own training and performance records
  6. Seed CSV files with 10 athletes, 7 teams, 8 matches, 5 tournaments,
     12 training sessions, 12 performance records, 3 users
