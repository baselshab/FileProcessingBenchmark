package com.mycompany.fileprocessingbenchmark;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Part D - Scalability experiment.
 *
 * Runs the SHA-256 workload of Part C with fixed thread pools of 1, 2, 4, 8 and 16
 * threads. One task = hash one file. All 10 tasks are submitted to the pool and the
 * timer is stopped only after every Future has completed and the pool has shut down.
 *
 * Baseline for speedup = average time of the 1-thread configuration of THIS experiment.
 */
public class PartD_Scalability {

    public static final int[] THREAD_COUNTS = {1, 2, 4, 8, 16};

    private final List<Path> files;

    public PartD_Scalability(List<Path> files) {
        this.files = files;
    }

    /** One complete run with a fixed thread pool of the given size. */
    public ProcessingResult runOnce(int threadCount) throws IOException, InterruptedException {
        Map<String, String> hashes = new LinkedHashMap<>();

        Instant startTime = Instant.now();
        long startNanos = System.nanoTime();

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        try {
            // Distribute the tasks: the pool hands each file to the next free thread.
            List<Future<String>> futures = new ArrayList<>();
            for (Path file : files) {
                Callable<String> task = () -> PartC_SHA256.computeSha256(file);
                futures.add(pool.submit(task));
            }
            // get() blocks until the task is finished => all tasks done before we continue.
            for (int i = 0; i < files.size(); i++) {
                hashes.put(files.get(i).getFileName().toString(), futures.get(i).get());
            }
        } catch (ExecutionException e) {
            pool.shutdownNow();
            throw new IOException("A hashing task failed: " + e.getCause(), e.getCause());
        } finally {
            pool.shutdown();
            pool.awaitTermination(1, TimeUnit.MINUTES);
        }

        long endNanos = System.nanoTime();
        Instant endTime = Instant.now();
        return new ProcessingResult("Part D - " + threadCount + " thread(s)", startNanos, endNanos,
                startTime, endTime, hashes);
    }

    public void run() throws IOException, InterruptedException {
        System.out.println();
        System.out.println("=== PART D: SCALABILITY EXPERIMENT (ExecutorService, fixed thread pool) ===");

        // Untimed reference hashes: every configuration must reproduce them for all files.
        Map<String, String> reference = PartC_SHA256.computeSequentialHashes(files);

        List<BenchmarkSummary> summaries = new ArrayList<>();
        for (int threads : THREAD_COUNTS) {
            System.out.println();
            System.out.println("--- Configuration: " + threads + " thread(s) ---");

            BenchmarkSummary summary = BenchmarkRunner.run("Part D - " + threads + " thread(s)", () -> {
                ProcessingResult result = runOnce(threads);
                if (result.getFileHashes().size() != files.size() || !reference.equals(result.getFileHashes())) {
                    throw new IllegalStateException("Part D (" + threads + " threads): not all files were hashed correctly!");
                }
                return result;
            });
            summaries.add(summary);
            summary.printReport();
        }

        // Single-thread baseline = first configuration (1 thread). Same baseline for ALL rows.
        double baselineAverage = summaries.get(0).getAverageMillis();
        for (BenchmarkSummary s : summaries) {
            s.calculateSpeedup(baselineAverage);
        }

        System.out.println();
        System.out.println("  COMPARISON TABLE (" + files.size() + " files processed in every configuration; "
                + "warm-up excluded; times in ms over " + BenchmarkRunner.MEASURED_TRIALS + " trials)");
        System.out.printf(Locale.US, "  %-18s %12s %12s %12s %12s %10s%n",
                "Number of Threads", "Avg Time", "Median", "Min", "Max", "Speedup");
        System.out.println("  " + "-".repeat(82));
        for (int i = 0; i < THREAD_COUNTS.length; i++) {
            BenchmarkSummary s = summaries.get(i);
            System.out.printf(Locale.US, "  %-18d %12.3f %12.3f %12.3f %12.3f %10.2f%n",
                    THREAD_COUNTS[i], s.getAverageMillis(), s.getMedianMillis(),
                    s.getMinMillis(), s.getMaxMillis(), s.getSpeedup());
        }
        System.out.println();
        System.out.printf(Locale.US, "  Speedup = (1-thread average %.3f ms) / (average of that configuration).%n", baselineAverage);
        System.out.println("  Note: with " + files.size() + " files, a pool larger than " + files.size()
                + " threads cannot use the extra threads (only " + files.size() + " tasks exist).");
    }
}
