package sportsanalytics.multiway;

/** Segment Tree for season performance trend (range sum) - M2. */
public class SegmentTree {
    private final int n; private final long[] t;
    public SegmentTree(int[] a){ n=a.length; t=new long[4*n]; build(1,0,n-1,a); }
    private void build(int node,int l,int r,int[] a){
        if(l==r){ t[node]=a[l]; return; }
        int m=(l+r)/2; build(node*2,l,m,a); build(node*2+1,m+1,r,a);
        t[node]=t[node*2]+t[node*2+1];
    }
    public long rangeSum(int ql,int qr){ return query(1,0,n-1,ql,qr); }
    private long query(int node,int l,int r,int ql,int qr){
        if(qr<l||r<ql) return 0;
        if(ql<=l&&r<=qr) return t[node];
        int m=(l+r)/2; return query(node*2,l,m,ql,qr)+query(node*2+1,m+1,r,ql,qr);
    }
    public void update(int idx,int val){ update(1,0,n-1,idx,val); }
    private void update(int node,int l,int r,int i,int v){
        if(l==r){ t[node]=v; return; }
        int m=(l+r)/2;
        if(i<=m) update(node*2,l,m,i,v); else update(node*2+1,m+1,r,i,v);
        t[node]=t[node*2]+t[node*2+1];
    }
}
