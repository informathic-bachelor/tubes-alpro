package finaltask.searching;

import finaltask.core.SearchResult;

public class InterpolationSearch implements SearchAlgorithm {

    @Override
    public String name() {
        return "Interpolation Search";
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

        int low = 0;
        int high = sortedData.length - 1;
        int found = -1;

        while (low <= high && target >= sortedData[low] && target <= sortedData[high]) {
            comparisons += 2; // bounds check comparison
            if (low == high) {
                comparisons++;
                if (sortedData[low] == target) {
                    found = low;
                }
                break;
            }

            long range = (long) sortedData[high] - sortedData[low];
            int pos = range == 0
                ? low
                : low + (int) (((long) (target - sortedData[low]) * (high - low)) / range);

            pos = Math.max(low, Math.min(high, pos));

            comparisons++;
            if (sortedData[pos] == target) {
                found = pos;
                break;
            }

            comparisons++;
            if (sortedData[pos] < target) {
                low = pos + 1;
            } else {
                high = pos - 1;
            }
        }

        return new SearchResult(name(), sortedData.length, target, found, System.nanoTime() - start, comparisons);
    }
}