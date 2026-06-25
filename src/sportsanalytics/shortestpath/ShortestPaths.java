package sportsanalytics.shortestpath;

import java.util.*;

/** Dijkstra, Bellman-Ford, Floyd-Warshall, Topological Sort (M4). */
public class ShortestPaths {
    public static final int INF = Integer.MAX_VALUE/4;

    public static int[] dijkstra(int V, List<int[]>[] adj, int src){
        int[] dist=new int[V]; Arrays.fill(dist,INF); dist[src]=0;
        PriorityQueue<int[]> pq=new PriorityQueue<>((a,b)->a[1]-b[1]);
        pq.add(new int[]{src,0});
        while(!pq.isEmpty()){
            int[] c=pq.poll(); int u=c[0],d=c[1];
            if(d>dist[u]) continue;
            for(int[] e:adj[u]){
                int v=e[0],w=e[1];
                if(dist[u]+w<dist[v]){ dist[v]=dist[u]+w; pq.add(new int[]{v,dist[v]}); }
            }
        }
        return dist;
    }

    public static int[] bellmanFord(int V, int[][] edges, int src){
        int[] dist=new int[V]; Arrays.fill(dist,INF); dist[src]=0;
        for(int i=0;i<V-1;i++)
            for(int[] e:edges)
                if(dist[e[0]]<INF && dist[e[0]]+e[2]<dist[e[1]]) dist[e[1]]=dist[e[0]]+e[2];
        return dist;
    }

    public static int[][] floydWarshall(int[][] g){
        int n=g.length; int[][] d=new int[n][n];
        for(int i=0;i<n;i++) d[i]=g[i].clone();
        for(int k=0;k<n;k++) for(int i=0;i<n;i++) for(int j=0;j<n;j++)
            if(d[i][k]<INF && d[k][j]<INF && d[i][k]+d[k][j]<d[i][j]) d[i][j]=d[i][k]+d[k][j];
        return d;
    }

    public static List<Integer> topologicalSort(int V, List<Integer>[] adj){
        int[] in=new int[V];
        for(int u=0;u<V;u++) for(int v:adj[u]) in[v]++;
        Queue<Integer> q=new ArrayDeque<>();
        for(int i=0;i<V;i++) if(in[i]==0) q.add(i);
        List<Integer> order=new ArrayList<>();
        while(!q.isEmpty()){
            int u=q.poll(); order.add(u);
            for(int v:adj[u]) if(--in[v]==0) q.add(v);
        }
        return order;
    }
}
