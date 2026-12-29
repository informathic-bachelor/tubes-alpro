package finaltask.sorting;

import finaltask.core.SortResult;

public class BubbleSort implements SortAlgorithm {
    @Override
    public String name() {
        return "Bubble Sort";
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
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                comparisons++;
                if (data[j] > data[j + 1]) {
                    int temp = data[j];
                    data[j] = data[j + 1];
                    data[j + 1] = temp;
                    swaps++;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }

        long elapsedNanos = System.nanoTime() - start;
        return new SortResult(name(), n, elapsedNanos, comparisons, swaps);
    }
}
