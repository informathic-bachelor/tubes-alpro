package finaltask.searching;

import finaltask.core.SearchResult;

public interface SearchAlgorithm {
    String name();

    boolean requiresSortedInput();

    int search(int[] sortedData, int target);

    SearchResult searchWithMetrics(int[] sortedData, int target);
}