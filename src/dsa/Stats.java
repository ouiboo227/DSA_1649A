package bookstore.dsa;

public class Stats {
    public long comparisons;
    public long moves;
    public long nanos;
    public void reset(){ comparisons = moves = nanos = 0; }
    @Override public String toString(){
        return "time(ns)=" + nanos + ", cmp=" + comparisons + ", mv=" + moves;
    }
}
