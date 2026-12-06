package com.mycompany.fileprocessingbenchmark;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Part A - Sequential file processing.
 *
 * A single thread (the caller) processes the files one after another:
 * file 1 is completely finished before file 2 is started, and so on.
 * The result is the BASELINE used to compute the speedup of Part B.
 */
public class PartA_Sequential {

    private final List<Path> files;

    public PartA_Sequential(List<Path> files) {
        this.files = files;
    }

    /** One complete sequential run over all files (this is what gets timed). */
    public ProcessingResult processOnce() throws IOException {
        List<FileStatistics> statistics = new ArrayList<>();

        Instant startTime = Instant.now();
        long startNanos = System.nanoTime();

        for (Path file : files) {
            statistics.add(FileStatistics.fromFile(file)); // finish this file before the next
        }

        long endNanos = System.nanoTime();
        Instant endTime = Instant.now();

        return new ProcessingResult("Part A - Sequential", startNanos, endNanos, startTime, endTime, statistics);
    }

    /** Runs warm-up + 5 trials, prints the report and returns the summary (used as baseline). */
    public BenchmarkSummary run() throws IOException, InterruptedException {
        System.out.println();
        System.out.println("=== PART A: SEQUENTIAL FILE PROCESSING (1 thread) ===");

        BenchmarkSummary summary = BenchmarkRunner.run("Part A - Sequential", this::processOnce);
        summary.calculateSpeedup(summary.getAverageMillis()); // baseline vs itself = 1.00

        // All runs produced identical data (verified), so the last trial is representative.
        ProcessingResult last = summary.getTrials().get(summary.getTrials().size() - 1);
        System.out.println();
        System.out.println("  Per-file statistics and totals:");
        last.printFileStatistics();

        summary.printReport();
        System.out.println();
        System.out.println("  Speedup (baseline) : 1.00");
        System.out.println("Available Processors: " +Runtime.getRuntime().availableProcessors());
      
        return summary;
        
    }
}
