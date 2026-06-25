package sportsanalytics.graphs;

import java.util.*;

/** Graph of teams/matches with BFS, DFS, MST (Prim's) - M3. */
public class TournamentGraph {
    public final int V;
    public final List<int[]>[] adj; // each entry {neighbor, weight}

    @SuppressWarnings("unchecked")
    public TournamentGraph(int V){
        this.V=V; adj=new List[V];
        for(int i=0;i<V;i++) adj[i]=new ArrayList<>();
    }
    public void addEdge(int u,int v,int w){
        adj[u].add(new int[]{v,w}); adj[v].add(new int[]{u,w});
    }
    public List<Integer> bfs(int s){
        List<Integer> order=new ArrayList<>();
        boolean[] vis=new boolean[V]; Queue<Integer> q=new ArrayDeque<>();
        vis[s]=true; q.add(s);
        while(!q.isEmpty()){ int x=q.poll(); order.add(x);
            for(int[] e:adj[x]) if(!vis[e[0]]){ vis[e[0]]=true; q.add(e[0]); } }
        return order;
    }
    public List<Integer> dfs(int s){
        List<Integer> order=new ArrayList<>();
        boolean[] vis=new boolean[V]; dfs(s,vis,order); return order;
    }
    private void dfs(int u,boolean[] vis,List<Integer> order){
        vis[u]=true; order.add(u);
        for(int[] e:adj[u]) if(!vis[e[0]]) dfs(e[0],vis,order);
    }
    public boolean hasCycle(){
        boolean[] vis=new boolean[V];
        for(int i=0;i<V;i++) if(!vis[i] && cycleDFS(i,-1,vis)) return true;
        return false;
    }
    private boolean cycleDFS(int u,int parent,boolean[] vis){
        vis[u]=true;
        for(int[] e:adj[u]){
            if(!vis[e[0]]){ if(cycleDFS(e[0],u,vis)) return true; }
            else if(e[0]!=parent) return true;
        }
        return false;
    }
    /** Prim's MST total weight (training network). */
    public int primMST(){
        boolean[] in=new boolean[V]; PriorityQueue<int[]> pq=new PriorityQueue<>((a,b)->a[1]-b[1]);
        pq.add(new int[]{0,0}); int total=0,count=0;
        while(!pq.isEmpty() && count<V){
            int[] cur=pq.poll(); if(in[cur[0]]) continue;
            in[cur[0]]=true; total+=cur[1]; count++;
            for(int[] e:adj[cur[0]]) if(!in[e[0]]) pq.add(new int[]{e[0],e[1]});
        }
        return total;
    }
}
