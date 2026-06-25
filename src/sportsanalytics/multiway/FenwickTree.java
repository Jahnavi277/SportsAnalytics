package sportsanalytics.multiway;

/** Fenwick / BIT for cumulative scoring stats - M2. */
public class FenwickTree {
    private final long[] bit; private final int n;
    public FenwickTree(int n){ this.n=n; bit=new long[n+1]; }
    public void update(int i,long delta){ for(++i; i<=n; i+= i & -i) bit[i]+=delta; }
    public long prefixSum(int i){ long s=0; for(++i; i>0; i-= i & -i) s+=bit[i]; return s; }
    public long rangeSum(int l,int r){ return prefixSum(r) - (l==0?0:prefixSum(l-1)); }
}
