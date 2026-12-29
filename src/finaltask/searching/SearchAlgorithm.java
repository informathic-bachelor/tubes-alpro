package finaltask.searching;

public interface SearchAlgorithm {
    String name();

    boolean requiresSortedInput();

    SearchMetrics searchWithMetrics(int[] sortedData, int target);

    record SearchMetrics(int foundIndex, long elapsedNanos, long comparisons) {}
}