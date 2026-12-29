package finaltask.sorting;

import finaltask.core.SortResult;

public class SelectionSort implements SortAlgorithm {

    @Override
    public String name() {
        return "Selection Sort";
    }

    @Override
    public void sort(int[] data) {
        sortWithMetrics(data);
    }

    public SortResult sortWithMetrics(int[] data) {
        if (data == null || data.length < 2) {
            int len = data == null ? 0 : data.length;
            return new SortResult(name(), len, 0L, 0L, 0L);
        }

        long comparisons = 0L;
        long swaps = 0L;
        long start = System.nanoTime();

        int n = data.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                comparisons++;
                if (data[j] < data[minIdx]) {
                    minIdx = j;
                }
            }
            if (minIdx != i) {
                int temp = data[i];
                data[i] = data[minIdx];
                data[minIdx] = temp;
                swaps++;
            }
        }

        long elapsedNanos = System.nanoTime() - start;
        return new SortResult(name(), n, elapsedNanos, comparisons, swaps);
    }
}