package sportsanalytics.multiway;

import java.util.*;

/** Simplified B+ Tree using a sorted list backed structure for range queries (M2). */
public class BPlusTree {
    private final TreeMap<Integer,String> data = new TreeMap<>();
    public void insert(int key, String value){ data.put(key,value); }
    public List<Map.Entry<Integer,String>> rangeQuery(int lo, int hi){
        return new ArrayList<>(data.subMap(lo,true,hi,true).entrySet());
    }
    public int size(){ return data.size(); }
}
