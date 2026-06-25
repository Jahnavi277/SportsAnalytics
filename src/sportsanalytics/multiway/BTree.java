package sportsanalytics.multiway;

import java.util.*;

/** Simple B-Tree of integers (athlete performance keys) - M2. */
public class BTree {
    private final int t;
    static class Node {
        int n; int[] keys; Node[] c; boolean leaf;
        Node(int t, boolean leaf){ this.leaf=leaf; keys=new int[2*t-1]; c=new Node[2*t]; }
    }
    private Node root;
    public BTree(int t){ this.t=t; root=new Node(t,true); }
    public boolean search(int k){ return search(root,k); }
    private boolean search(Node x,int k){
        int i=0; while(i<x.n && k>x.keys[i]) i++;
        if(i<x.n && k==x.keys[i]) return true;
        if(x.leaf) return false;
        return search(x.c[i],k);
    }
    public void insert(int k){
        Node r=root;
        if(r.n==2*t-1){ Node s=new Node(t,false); root=s; s.c[0]=r; split(s,0,r); insertNonFull(s,k); }
        else insertNonFull(r,k);
    }
    private void split(Node x,int i,Node y){
        Node z=new Node(t,y.leaf); z.n=t-1;
        for(int j=0;j<t-1;j++) z.keys[j]=y.keys[j+t];
        if(!y.leaf) for(int j=0;j<t;j++) z.c[j]=y.c[j+t];
        y.n=t-1;
        for(int j=x.n;j>=i+1;j--) x.c[j+1]=x.c[j];
        x.c[i+1]=z;
        for(int j=x.n-1;j>=i;j--) x.keys[j+1]=x.keys[j];
        x.keys[i]=y.keys[t-1]; x.n++;
    }
    private void insertNonFull(Node x,int k){
        int i=x.n-1;
        if(x.leaf){ while(i>=0 && k<x.keys[i]){ x.keys[i+1]=x.keys[i]; i--; } x.keys[i+1]=k; x.n++; }
        else { while(i>=0 && k<x.keys[i]) i--; i++;
            if(x.c[i].n==2*t-1){ split(x,i,x.c[i]); if(k>x.keys[i]) i++; }
            insertNonFull(x.c[i],k);
        }
    }
    public List<Integer> sortedKeys(){ List<Integer> r=new ArrayList<>(); traverse(root,r); return r; }
    private void traverse(Node x,List<Integer> r){
        int i; for(i=0;i<x.n;i++){ if(!x.leaf) traverse(x.c[i],r); r.add(x.keys[i]); }
        if(!x.leaf) traverse(x.c[i],r);
    }
}
