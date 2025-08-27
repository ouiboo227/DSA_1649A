package bookstore.dsa;

import java.util.Comparator;
import java.util.List;

public class Searches {
    public static <T> int linear(List<T> list, T key, Comparator<? super T> cmp, Stats s) {
        long t0 = System.nanoTime();
        for (int i = 0; i < list.size(); i++) {
            s.comparisons++;
            if (cmp.compare(list.get(i), key) == 0) {
                s.nanos += System.nanoTime() - t0;
                return i;
            }
        }
        s.nanos += System.nanoTime() - t0;
        return -1;
    }

    public static <T> int binary(List<T> sorted, T key, Comparator<? super T> cmp, Stats s) {
        long t0 = System.nanoTime();
        int lo = 0, hi = sorted.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            s.comparisons++;
            int c = cmp.compare(sorted.get(mid), key);
            if (c == 0) { s.nanos += System.nanoTime() - t0; return mid; }
            if (c < 0) lo = mid + 1; else hi = mid - 1;
        }
        s.nanos += System.nanoTime() - t0;
        return -1;
    }
}
