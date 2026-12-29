package finaltask.sorting;

public class SelectionSort implements SortAlgorithm {
    @Override
    public String name() {
        return "Selection Sort";
    }

    @Override
    public SortMetrics sortWithMetrics(int[] data) {
        if (data == null || data.length < 2) {
            return new SortMetrics(0L, 0L, 0L);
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

        return new SortMetrics(System.nanoTime() - start, comparisons, swaps);
    }
}