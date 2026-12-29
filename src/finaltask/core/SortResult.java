package finaltask.core;

public record SortResult(
    String algorithm,
    String condition,
    int size,
    long avgElapsedNanos,
    long avgComparisons,
    long avgSwaps,
    boolean sortedValid
) {}