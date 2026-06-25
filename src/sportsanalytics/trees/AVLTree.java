package sportsanalytics.trees;

import sportsanalytics.model.Athlete;
import java.util.*;

/** AVL Tree to keep athlete database balanced (M1). */
public class AVLTree {
    static class Node { Athlete a; Node left,right; int h=1; Node(Athlete a){this.a=a;} }
    private Node root;
    private int h(Node n){ return n==null?0:n.h; }
    private int bf(Node n){ return n==null?0:h(n.left)-h(n.right); }
    private Node rotR(Node y){ Node x=y.left, T=x.right; x.right=y; y.left=T;
        y.h=Math.max(h(y.left),h(y.right))+1; x.h=Math.max(h(x.left),h(x.right))+1; return x; }
    private Node rotL(Node x){ Node y=x.right, T=y.left; y.left=x; x.right=T;
        x.h=Math.max(h(x.left),h(x.right))+1; y.h=Math.max(h(y.left),h(y.right))+1; return y; }
    public void insert(Athlete a){ root=insert(root,a); }
    private Node insert(Node n, Athlete a){
        if(n==null) return new Node(a);
        if(a.id<n.a.id) n.left=insert(n.left,a);
        else if(a.id>n.a.id) n.right=insert(n.right,a);
        else return n;
        n.h=1+Math.max(h(n.left),h(n.right));
        int b=bf(n);
        if(b>1 && a.id<n.left.a.id) return rotR(n);
        if(b<-1 && a.id>n.right.a.id) return rotL(n);
        if(b>1 && a.id>n.left.a.id){ n.left=rotL(n.left); return rotR(n);}
        if(b<-1 && a.id<n.right.a.id){ n.right=rotR(n.right); return rotL(n);}
        return n;
    }
    public List<Athlete> sortedRanking(){ List<Athlete> r=new ArrayList<>(); ino(root,r); return r; }
    private void ino(Node n,List<Athlete> r){ if(n==null) return; ino(n.left,r); r.add(n.a); ino(n.right,r); }
}
