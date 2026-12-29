package finaltask.core;

public record SortResult(
    String algorithm,
    int size,
    long elapsedNanos,
    long comparisons,
    long swaps
) {
    public static SortResult timingOnly(String algorithm, int size, long elapsedNanos) {
        return new SortResult(algorithm, size, elapsedNanos, -1L, -1L);
    }
}
