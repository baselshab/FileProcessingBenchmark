package com.mycompany.fileprocessingbenchmark;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Applies the SAME measurement procedure to every experiment of Parts A, B, C and D:
 *   1. one warm-up run (not measured),
 *   2. exactly 5 measured trials of the identical experiment.
 *
 * The warm-up lets the JVM JIT-compile the code and fills the operating-system
 * file cache, so the measured trials are more stable and comparable.
 */
public final class BenchmarkRunner {

    public static final int MEASURED_TRIALS = 5;

    private BenchmarkRunner() { }

    /** One complete run of an experiment (the code that is being timed). */
    @FunctionalInterface
    public interface Experiment {
        ProcessingResult run() throws IOException, InterruptedException;
    }

    public static BenchmarkSummary run(String title, Experiment experiment)
            throws IOException, InterruptedException {

        System.out.println("  Running warm-up run (excluded from measurements)...");
        ProcessingResult warmUp = experiment.run();

        List<ProcessingResult> trials = new ArrayList<>();
        for (int i = 1; i <= MEASURED_TRIALS; i++) {
            System.out.printf("  Running measured trial %d/%d...%n", i, MEASURED_TRIALS);
            trials.add(experiment.run());
        }

        BenchmarkSummary summary = new BenchmarkSummary(title, warmUp, trials);
        summary.verifyConsistency();
        return summary;
    }
}
