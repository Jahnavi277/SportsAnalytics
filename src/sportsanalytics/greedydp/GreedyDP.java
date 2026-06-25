package sportsanalytics.greedydp;

import java.util.*;

/** Greedy + DP routines for tournament resource & strategy decisions (M6). */
public class GreedyDP {

    /** Activity selection: pick max non-overlapping matches.
     *  Each match: {start, end}. Returns indices selected. */
    public static List<Integer> activitySelection(int[][] matches){
        Integer[] idx=new Integer[matches.length];
        for(int i=0;i<idx.length;i++) idx[i]=i;
        Arrays.sort(idx,(a,b)->matches[a][1]-matches[b][1]);
        List<Integer> sel=new ArrayList<>(); int lastEnd=Integer.MIN_VALUE;
        for(int i:idx) if(matches[i][0]>=lastEnd){ sel.add(i); lastEnd=matches[i][1]; }
        return sel;
    }

    /** Fractional Knapsack to allocate training resources.
     *  items[i] = {value, weight}. Returns max value. */
    public static double fractionalKnapsack(double[][] items, double capacity){
        Integer[] idx=new Integer[items.length];
        for(int i=0;i<idx.length;i++) idx[i]=i;
        Arrays.sort(idx,(a,b)->Double.compare(items[b][0]/items[b][1], items[a][0]/items[a][1]));
        double val=0;
        for(int i:idx){
            if(capacity<=0) break;
            double take=Math.min(items[i][1],capacity);
            val += take*(items[i][0]/items[i][1]); capacity-=take;
        }
        return val;
    }

    /** 0/1 Knapsack for team selection (integer weights). */
    public static int knapsack01(int[] values,int[] weights,int W){
        int n=values.length; int[][] dp=new int[n+1][W+1];
        for(int i=1;i<=n;i++) for(int w=0;w<=W;w++){
            dp[i][w]=dp[i-1][w];
            if(weights[i-1]<=w) dp[i][w]=Math.max(dp[i][w], dp[i-1][w-weights[i-1]]+values[i-1]);
        }
        return dp[n][W];
    }

    /** Longest Increasing Subsequence length of athlete improvement trend. */
    public static int lis(int[] arr){
        List<Integer> tails=new ArrayList<>();
        for(int x:arr){
            int i=Collections.binarySearch(tails,x);
            if(i<0) i=-(i+1);
            if(i==tails.size()) tails.add(x); else tails.set(i,x);
        }
        return tails.size();
    }
}
