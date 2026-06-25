package sportsanalytics.sorting;

import sportsanalytics.model.Athlete;
import java.util.*;

/** Merge / Quick / Heap / Radix / Counting sorts for athlete records (M5). */
public class SortAlgorithms {

    /** Merge sort athletes by score descending. */
    public static void mergeSortByScore(Athlete[] a){ mergeSort(a,0,a.length-1); }
    private static void mergeSort(Athlete[] a,int l,int r){
        if(l>=r) return; int m=(l+r)/2; mergeSort(a,l,m); mergeSort(a,m+1,r); merge(a,l,m,r);
    }
    private static void merge(Athlete[] a,int l,int m,int r){
        Athlete[] tmp=new Athlete[r-l+1]; int i=l,j=m+1,k=0;
        while(i<=m && j<=r) tmp[k++] = a[i].score >= a[j].score ? a[i++] : a[j++];
        while(i<=m) tmp[k++]=a[i++]; while(j<=r) tmp[k++]=a[j++];
        System.arraycopy(tmp,0,a,l,tmp.length);
    }

    /** Quick sort athletes by score descending. */
    public static void quickSortByScore(Athlete[] a){ quick(a,0,a.length-1); }
    private static void quick(Athlete[] a,int l,int r){
        if(l>=r) return; double piv=a[(l+r)/2].score; int i=l,j=r;
        while(i<=j){
            while(a[i].score>piv) i++;
            while(a[j].score<piv) j--;
            if(i<=j){ Athlete t=a[i]; a[i]=a[j]; a[j]=t; i++; j--; }
        }
        quick(a,l,j); quick(a,i,r);
    }

    /** Heap sort to find top-K athletes by score. */
    public static List<Athlete> topKByScore(Athlete[] a,int k){
        PriorityQueue<Athlete> minHeap = new PriorityQueue<>(Comparator.comparingDouble(x->x.score));
        for(Athlete x:a){ minHeap.add(x); if(minHeap.size()>k) minHeap.poll(); }
        List<Athlete> r=new ArrayList<>(minHeap);
        r.sort((x,y)->Double.compare(y.score,x.score));
        return r;
    }

    /** Counting sort by athlete ID (assumes non-negative IDs). */
    public static void countingSortById(Athlete[] a){
        int max=0; for(Athlete x:a) max=Math.max(max,x.id);
        int[] cnt=new int[max+2];
        for(Athlete x:a) cnt[x.id+1]++;
        for(int i=1;i<cnt.length;i++) cnt[i]+=cnt[i-1];
        Athlete[] out=new Athlete[a.length];
        for(Athlete x:a) out[cnt[x.id]++]=x;
        System.arraycopy(out,0,a,0,a.length);
    }

    /** Radix sort athlete IDs (LSD, base 10). */
    public static void radixSortIds(int[] ids){
        if(ids.length==0) return;
        int max=Arrays.stream(ids).max().getAsInt();
        for(int exp=1; max/exp>0; exp*=10) countingByDigit(ids,exp);
    }
    private static void countingByDigit(int[] a,int exp){
        int[] out=new int[a.length]; int[] c=new int[10];
        for(int x:a) c[(x/exp)%10]++;
        for(int i=1;i<10;i++) c[i]+=c[i-1];
        for(int i=a.length-1;i>=0;i--){ int d=(a[i]/exp)%10; out[--c[d]]=a[i]; }
        System.arraycopy(out,0,a,0,a.length);
    }
}
