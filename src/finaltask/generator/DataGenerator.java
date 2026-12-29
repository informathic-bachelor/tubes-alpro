package finaltask.generator;

import java.util.Arrays;
import java.util.Random;

public class DataGenerator {
    public static final int DEFAULT_DATASET_SIZE = 10_000;
    public static final long DEFAULT_SEED = 42L;
    public static final int[] EXPERIMENT_SIZES = {100, 1_000, 5_000, 10_000};

    private final CaseStudy caseStudy;
    private final long seed;
    private final int totalSize;
    private final int[] generatedData;

    public DataGenerator(CaseStudy caseStudy) {
        this(caseStudy, DEFAULT_SEED, DEFAULT_DATASET_SIZE);
    }

    public DataGenerator(CaseStudy caseStudy, long seed, int totalSize) {
        this.caseStudy = caseStudy;
        this.seed = seed;
        this.totalSize = totalSize;
        this.generatedData = generateBaseData();
    }

    public CaseStudy getCaseStudy() {
        return caseStudy;
    }

    public int[] slicePrefix(int size) {
        if (size <= 0 || size > generatedData.length) {
            throw new IllegalArgumentException(
                "Slice size must be between 1 and " + generatedData.length + ", got: " + size
            );
        }
        return Arrays.copyOf(generatedData, size);
    }

    private int[] generateBaseData() {
        Random random = new Random(seed);
        int[] data = new int[totalSize];
        int min = caseStudy.getMinValue();
        int bound = caseStudy.getMaxValue() - min + 1;

        for (int i = 0; i < totalSize; i++) {
            data[i] = random.nextInt(bound) + min;
        }

        return data;
    }

    public void printSummary() {
        System.out.println("Case Study: " + caseStudy.getCaseName());
        System.out.println("Attribute: " + caseStudy.getAttributeName());
        System.out.println("Min Value: " + caseStudy.getMinValue());
        System.out.println("Max Value: " + caseStudy.getMaxValue());
        System.out.println("Total Size: " + totalSize);

        int previewCount = Math.min(20, generatedData.length);
        System.out.print("\n20 Data Pertama: ");
        for (int i = 0; i < previewCount; i++) {
            System.out.print(generatedData[i] + (i < previewCount - 1 ? " " : ""));
        }
        System.out.println();
    }
}