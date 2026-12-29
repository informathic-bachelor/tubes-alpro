package finaltask.core;

public record SearchResult(
    String algorithm,
    int size,
    int target,
    int index,
    long elapsedNanos,
    long comparisons
) {}