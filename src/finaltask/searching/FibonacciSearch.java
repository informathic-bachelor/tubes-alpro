package finaltask.searching;

import finaltask.core.SearchResult;

public class FibonacciSearch implements SearchAlgorithm {

    @Override
    public String name() {
        return "Fibonacci Search";
    }

    @Override
    public boolean requiresSortedInput() {
        return true;
    }

    @Override
    public int search(int[] sortedData, int target) {
        return searchWithMetrics(sortedData, target).index();
    }

    @Override
    public SearchResult searchWithMetrics(int[] sortedData, int target) {
        long comparisons = 0L;
        long start = System.nanoTime();

        if (sortedData == null || sortedData.length == 0) {
            return new SearchResult(name(), 0, target, -1, System.nanoTime() - start, 0L);
        }

        int n = sortedData.length;
        int fibMm2 = 0;
        int fibMm1 = 1;
        int fibM = fibMm2 + fibMm1;

        while (fibM < n) {
            fibMm2 = fibMm1;
            fibMm1 = fibM;
            fibM = fibMm2 + fibMm1;
        }

        int offset = -1;
        int found = -1;

        while (fibM > 1) {
            int i = Math.min(offset + fibMm2, n - 1);

            comparisons++;
            if (sortedData[i] < target) {
                fibM = fibMm1;
                fibMm1 = fibMm2;
                fibMm2 = fibM - fibMm1;
                offset = i;
            } else {
                comparisons++;
                if (sortedData[i] > target) {
                    fibM = fibMm2;
                    fibMm1 = fibMm1 - fibMm2;
                    fibMm2 = fibM - fibMm1;
                } else {
                    found = i;
                    break;
                }
            }
        }

        if (found == -1 && fibMm1 == 1 && offset + 1 < n) {
            comparisons++;
            if (sortedData[offset + 1] == target) {
                found = offset + 1;
            }
        }

        return new SearchResult(name(), n, target, found, System.nanoTime() - start, comparisons);
    }
}