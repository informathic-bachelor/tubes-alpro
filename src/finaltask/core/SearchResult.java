package finaltask.core;

public record SearchResult(
    String algorithm,
    String targetPosition,
    int size,
    int target,
    int foundIndex,
    long avgElapsedNanos,
    long avgComparisons
) {}