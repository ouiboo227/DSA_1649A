package bookstore.dsa;

import java.util.Comparator;

public class Sorts {
    public static <T> void insertionSort(T[] a, Comparator<? super T> cmp, Stats s) {
        long t0 = System.nanoTime();
        for (int i = 1; i < a.length; i++) {
            T key = a[i];
            int j = i - 1;
            while (j >= 0) {
                s.comparisons++;
                if (cmp.compare(a[j], key) > 0) { a[j + 1] = a[j]; s.moves++; j--; }
                else break;
            }
            a[j + 1] = key; s.moves++;
        }
        s.nanos += System.nanoTime() - t0;
    }

    public static <T> void mergeSort(T[] a, Comparator<? super T> cmp, Stats s) {
        long t0 = System.nanoTime();
        @SuppressWarnings("unchecked") T[] tmp = (T[]) new Object[a.length];
        msort(a, tmp, 0, a.length - 1, cmp, s);
        s.nanos += System.nanoTime() - t0;
    }
    private static <T> void msort(T[] a, T[] tmp, int l, int r, Comparator<? super T> cmp, Stats s) {
        if (l >= r) return;
        int m = (l + r) >>> 1;
        msort(a, tmp, l, m, cmp, s);
        msort(a, tmp, m + 1, r, cmp, s);
        merge(a, tmp, l, m, r, cmp, s);
    }
    private static <T> void merge(T[] a, T[] tmp, int l, int m, int r, Comparator<? super T> cmp, Stats s) {
        int i = l, j = m + 1, k = l;
        while (i <= m && j <= r) {
            s.comparisons++;
            if (cmp.compare(a[i], a[j]) <= 0) tmp[k++] = a[i++];
            else tmp[k++] = a[j++];
            s.moves++;
        }
        while (i <= m) { tmp[k++] = a[i++]; s.moves++; }
        while (j <= r) { tmp[k++] = a[j++]; s.moves++; }
        for (int t = l; t <= r; t++) a[t] = tmp[t];
    }
}
