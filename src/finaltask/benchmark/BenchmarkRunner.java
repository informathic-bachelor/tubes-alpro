package finaltask.benchmark;

import finaltask.generator.CaseStudy;
import finaltask.generator.DataGenerator;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import finaltask.core.SearchResult;
import finaltask.core.SortResult;
import finaltask.searching.SearchAlgorithm;
import finaltask.sorting.SortAlgorithm;

public final class BenchmarkRunner {
    private final int trials;

    public BenchmarkRunner(int trials) {
        this.trials = Math.max(5, trials);
    }

    public void runAndExport(
        Path csvPath,
        DataGenerator generator,
        List<SortAlgorithm> sorters,
        List<SearchAlgorithm> searchers
    ) throws IOException {
        Files.createDirectories(csvPath.toAbsolutePath().getParent());

        List<SortResult> sortRows = new ArrayList<>();
        List<SearchResult> searchRows = new ArrayList<>();

        for (int size : DataGenerator.EXPERIMENT_SIZES) {
            int[] randomBase = generator.slicePrefix(size);

            int[] ascendingBase = Arrays.copyOf(randomBase, randomBase.length);
            Arrays.sort(ascendingBase);

            int[] descendingBase = reverseCopy(ascendingBase);

            for (SortAlgorithm sorter : sorters) {
                sortRows.add(benchmarkSort(sorter, "Random", randomBase));
                sortRows.add(benchmarkSort(sorter, "Ascending", ascendingBase));
                sortRows.add(benchmarkSort(sorter, "Descending", descendingBase));
            }

            int targetAwal = ascendingBase[0];
            int targetTengah = ascendingBase[ascendingBase.length / 2];
            int targetAkhir = ascendingBase[ascendingBase.length - 1];
            int targetNotFound = generator.getCaseStudy().getMaxValue() + 1;

            for (SearchAlgorithm searcher : searchers) {
                searchRows.add(benchmarkSearch(searcher, "Awal", ascendingBase, targetAwal));
                searchRows.add(benchmarkSearch(searcher, "Tengah", ascendingBase, targetTengah));
                searchRows.add(benchmarkSearch(searcher, "Akhir", ascendingBase, targetAkhir));
                searchRows.add(benchmarkSearch(searcher, "Tidak Ditemukan", ascendingBase, targetNotFound));
            }
        }

        writeCsv(csvPath, generator.getCaseStudy(), sortRows, searchRows);
        printSampleComparison(generator.getCaseStudy(), sorters, searchers);
    }

    private SortResult benchmarkSort(SortAlgorithm sorter, String condition, int[] source) {
        long totalTime = 0L;
        long totalComp = 0L;
        long totalSwaps = 0L;
        boolean valid = true;

        for (int t = 0; t < trials; t++) {
            int[] copy = Arrays.copyOf(source, source.length);
            SortAlgorithm.SortMetrics m = sorter.sortWithMetrics(copy);
            totalTime += m.elapsedNanos();
            totalComp += m.comparisons();
            totalSwaps += m.swaps();
            valid = valid && isSortedAscending(copy);
        }

        return new SortResult(
            sorter.name(),
            condition,
            source.length,
            totalTime / trials,
            totalComp / trials,
            totalSwaps / trials,
            valid
        );
    }

    private SearchResult benchmarkSearch(
        SearchAlgorithm searcher,
        String position,
        int[] sortedData,
        int target
    ) {
        long totalTime = 0L;
        long totalComp = 0L;
        int lastIndex = -1;

        for (int t = 0; t < trials; t++) {
            SearchAlgorithm.SearchMetrics m = searcher.searchWithMetrics(sortedData, target);
            totalTime += m.elapsedNanos();
            totalComp += m.comparisons();
            lastIndex = m.foundIndex();
        }

        return new SearchResult(
            searcher.name(),
            position,
            sortedData.length,
            target,
            lastIndex,
            totalTime / trials,
            totalComp / trials
        );
    }

    private void writeCsv(
        Path csvPath,
        CaseStudy study,
        List<SortResult> sortRows,
        List<SearchResult> searchRows
    ) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(csvPath)) {
            out.write("category,case_study,algorithm,condition_or_pos,size,avg_time_ns,avg_comparisons,avg_swaps,target,found_index,sorted_valid\n");
            for (SortResult r : sortRows) {
                out.write(String.format(
                    "sort,%s,%s,%s,%d,%d,%d,%d,,,%s%n",
                    csv(study.getCaseName()), csv(r.algorithm()), csv(r.condition()),
                    r.size(), r.avgElapsedNanos(), r.avgComparisons(), r.avgSwaps(), r.sortedValid()
                ));
            }
            for (SearchResult r : searchRows) {
                out.write(String.format(
                    "search,%s,%s,%s,%d,%d,%d,,%d,%d,%n",
                    csv(study.getCaseName()), csv(r.algorithm()), csv(r.targetPosition()),
                    r.size(), r.avgElapsedNanos(), r.avgComparisons(), r.target(), r.foundIndex()
                ));
            }
        }
    }

    private void printSampleComparison(
        CaseStudy study,
        List<SortAlgorithm> sorters,
        List<SearchAlgorithm> searchers
    ) {
        int[] sample = {35, 12, 48, 7, 26, 19, 41};
        System.out.println("=== Studi Kasus: " + study.getCaseName() + " ===");
        System.out.println("Sample sebelum sort: " + Arrays.toString(sample));
        for (SortAlgorithm s : sorters) {
            int[] copy = Arrays.copyOf(sample, sample.length);
            SortAlgorithm.SortMetrics m = s.sortWithMetrics(copy);
            System.out.printf(
                "%s -> %s (comp=%d, swaps=%d, time=%d ns)%n",
                s.name(), Arrays.toString(copy), m.comparisons(), m.swaps(), m.elapsedNanos()
            );
        }
        int[] sortedSample = Arrays.copyOf(sample, sample.length);
        Arrays.sort(sortedSample);
        for (SearchAlgorithm q : searchers) {
            SearchAlgorithm.SearchMetrics m = q.searchWithMetrics(sortedSample, 26);
            System.out.printf(
                "%s (target=26) -> index=%d, comp=%d, time=%d ns%n",
                q.name(), m.foundIndex(), m.comparisons(), m.elapsedNanos()
            );
        }
    }

    private static boolean isSortedAscending(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] > arr[i]) {
                return false;
            }
        }
        return true;
    }

    private static int[] reverseCopy(int[] asc) {
        int[] rev = new int[asc.length];
        for (int i = 0; i < asc.length; i++) {
            rev[i] = asc[asc.length - 1 - i];
        }
        return rev;
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}