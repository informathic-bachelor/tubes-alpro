package finaltask;

import finaltask.generator.CaseStudy;
import finaltask.generator.DataGenerator;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import finaltask.benchmark.BenchmarkRunner;
import finaltask.searching.FibonacciSearch;
import finaltask.searching.InterpolationSearch;
import finaltask.searching.SearchAlgorithm;
import finaltask.sorting.BubbleSort;
import finaltask.sorting.SelectionSort;
import finaltask.sorting.SortAlgorithm;

public final class Main {
    public static void main(String[] args) throws IOException {
        int caseCode = args.length > 0 ? Integer.parseInt(args[0]) : CaseStudy.PATIENT_QUEUE.getCode();
        CaseStudy study = CaseStudy.fromCode(caseCode);

        DataGenerator generator = new DataGenerator(study);
        BenchmarkRunner runner = new BenchmarkRunner(5);

        List<SortAlgorithm> sorters = List.of(
            new BubbleSort(),
            new SelectionSort()
        );
        List<SearchAlgorithm> searchers = List.of(
            new InterpolationSearch(),
            new FibonacciSearch()
        );

        Path outCsv = Path.of("out", "benchmark_" + study.name().toLowerCase() + ".csv");
        runner.runAndExport(outCsv, generator, sorters, searchers);
        System.out.println("CSV generated at: " + outCsv.toAbsolutePath());
    }
}