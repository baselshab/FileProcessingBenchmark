package com.mycompany.fileprocessingbenchmark;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Holds everything about one benchmarked experiment:
 *  - 1 warm-up run  (reported separately, EXCLUDED from all statistics)
 *  - 5 measured trials
 *  - average, median, minimum, maximum execution time (computed from the trials only)
 *  - speedup (computed from average times only)
 */
public class BenchmarkSummary {

    private final String title;
    private final ProcessingResult warmUp;
    private final List<ProcessingResult> trials;
    private double speedup; // 0 = not calculated

    public BenchmarkSummary(String title, ProcessingResult warmUp, List<ProcessingResult> trials) {
        this.title = title;
        this.warmUp = warmUp;
        this.trials = Collections.unmodifiableList(new ArrayList<>(trials));
    }

    public String getTitle()                  { return title; }
    public ProcessingResult getWarmUp()       { return warmUp; }
    public List<ProcessingResult> getTrials() { return trials; }
    public double getSpeedup()                { return speedup; }

    // ------------------------------------------------ statistics (trials only)

    public double getAverageMillis() {
        return trials.stream().mapToDouble(ProcessingResult::getExecutionTimeMillis).average().orElse(0);
    }

    public double getMedianMillis() {
        double[] times = trials.stream().mapToDouble(ProcessingResult::getExecutionTimeMillis).sorted().toArray();
        if (times.length == 0) return 0;
        int mid = times.length / 2;
        return (times.length % 2 == 1) ? times[mid] : (times[mid - 1] + times[mid]) / 2.0;
    }

    public double getMinMillis() {
        return trials.stream().mapToDouble(ProcessingResult::getExecutionTimeMillis).min().orElse(0);
    }

    public double getMaxMillis() {
        return trials.stream().mapToDouble(ProcessingResult::getExecutionTimeMillis).max().orElse(0);
    }

    /**
     * Speedup = baseline AVERAGE time / this experiment's AVERAGE time.
     * The value is stored in the summary and in every measured trial result.
     */
    public void calculateSpeedup(double baselineAverageMillis) {
        speedup = ProcessingResult.calculateSpeedup(baselineAverageMillis, getAverageMillis());
        for (ProcessingResult trial : trials) {
            trial.setSpeedup(speedup);
        }
    }

    /** Every run (warm-up + trials) must produce exactly the same data. */
    public void verifyConsistency() {
        for (ProcessingResult trial : trials) {
            if (!warmUp.hasSameContentAs(trial)) {
                throw new IllegalStateException(title + ": a trial produced different results than the warm-up run.");
            }
        }
    }

    // ---------------------------------------------------------------- output

    /** Prints warm-up (clearly separated), the 5 trials and the statistics. */
    public void printReport() {
        System.out.println();
        System.out.println("  >> " + title);
        System.out.println();
        System.out.println("  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]");
        System.out.printf(Locale.US, "    Start: %s | End: %s | Execution time: %.3f ms%n",
                warmUp.getFormattedStartTime(), warmUp.getFormattedEndTime(), warmUp.getExecutionTimeMillis());
        System.out.println();
        System.out.println("  [MEASURED TRIALS]");
        System.out.printf(Locale.US, "    %-8s %-14s %-14s %18s%n", "Trial", "Start time", "End time", "Execution (ms)");
        System.out.println("    " + "-".repeat(58));
        int index = 1;
        for (ProcessingResult t : trials) {
            System.out.printf(Locale.US, "    %-8d %-14s %-14s %18.3f%n",
                    index++, t.getFormattedStartTime(), t.getFormattedEndTime(), t.getExecutionTimeMillis());
        }
        System.out.println();
        System.out.println("  [STATISTICS - 5 measured trials, warm-up excluded]");
        System.out.printf(Locale.US, "    Average Execution Time : %10.3f ms%n", getAverageMillis());
        System.out.printf(Locale.US, "    Median  Execution Time : %10.3f ms%n", getMedianMillis());
        System.out.printf(Locale.US, "    Minimum Execution Time : %10.3f ms%n", getMinMillis());
        System.out.printf(Locale.US, "    Maximum Execution Time : %10.3f ms%n", getMaxMillis());
    }
}
