package sportsanalytics.trees;

import sportsanalytics.model.Athlete;
import java.util.*;

/** Binary Search Tree indexed by AthleteID (M1). */
public class BST {
    static class Node { Athlete a; Node left, right; Node(Athlete a){this.a=a;} }
    private Node root;

    public void insert(Athlete a){ root = insert(root,a); }
    private Node insert(Node n, Athlete a){
        if(n==null) return new Node(a);
        if(a.id < n.a.id) n.left = insert(n.left,a);
        else if(a.id > n.a.id) n.right = insert(n.right,a);
        return n;
    }
    public Athlete search(int id){
        Node n=root;
        while(n!=null){
            if(id==n.a.id) return n.a;
            n = id<n.a.id ? n.left : n.right;
        }
        return null;
    }
    public void delete(int id){ root = delete(root,id); }
    private Node delete(Node n,int id){
        if(n==null) return null;
        if(id<n.a.id) n.left=delete(n.left,id);
        else if(id>n.a.id) n.right=delete(n.right,id);
        else {
            if(n.left==null) return n.right;
            if(n.right==null) return n.left;
            Node s=n.right; while(s.left!=null) s=s.left;
            n.a=s.a; n.right=delete(n.right,s.a.id);
        }
        return n;
    }
    public List<Athlete> inorder(){ List<Athlete> r=new ArrayList<>(); inorder(root,r); return r; }
    private void inorder(Node n,List<Athlete> r){ if(n==null) return; inorder(n.left,r); r.add(n.a); inorder(n.right,r); }
}
