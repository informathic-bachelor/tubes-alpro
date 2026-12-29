package finaltask.sorting;

public interface SortAlgorithm {
    String name();

    SortMetrics sortWithMetrics(int[] data);

    record SortMetrics(long elapsedNanos, long comparisons, long swaps) {}
}
