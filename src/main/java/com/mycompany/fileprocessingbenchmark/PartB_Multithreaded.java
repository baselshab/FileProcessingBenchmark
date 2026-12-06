package com.mycompany.fileprocessingbenchmark;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * Part B - Multithreaded file processing: exactly ONE worker thread per file.
 *
 * Thread safety:
 *  - Each worker only writes its own entry into a ConcurrentHashMap (no shared counters).
 *  - The main thread calls join() on every worker before reading the map,
 *    so all results are complete and visible when the totals are calculated.
 *  - The totals are computed by the main thread only, after all workers finished.
 */
public class PartB_Multithreaded {

    private final List<Path> files;
    private final BenchmarkSummary baselineA; // Part A summary, used for speedup + validation

    public PartB_Multithreaded(List<Path> files, BenchmarkSummary baselineA) {
        this.files = files;
        this.baselineA = baselineA;
    }

    /** Runnable executed by each worker thread: processes exactly one file. */
    private static class FileWorker implements Runnable {
        private final Path file;
        private final Map<Path, FileStatistics> results;
        private final Map<Path, IOException> failures;

        FileWorker(Path file, Map<Path, FileStatistics> results, Map<Path, IOException> failures) {
            this.file = file;
            this.results = results;
            this.failures = failures;
        }

        @Override
        public void run() {
            try {
                results.put(file, FileStatistics.fromFile(file));
            } catch (IOException e) {
                failures.put(file, e); // reported by the main thread after join()
            }
        }
    }

    /** One complete multithreaded run (thread creation, execution and join are all timed). */
    public ProcessingResult processOnce() throws IOException, InterruptedException {
        Map<Path, FileStatistics> results = new ConcurrentHashMap<>();
        Map<Path, IOException> failures = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();

        Instant startTime = Instant.now();
        long startNanos = System.nanoTime();

        // Exactly one thread per file.
        for (Path file : files) {
            Thread worker = new Thread(new FileWorker(file, results, failures),
                    "Worker-" + file.getFileName());
            threads.add(worker);
            worker.start();
        }
        // Wait for ALL workers before taking the end time.
        for (Thread worker : threads) {
            worker.join();
        }

        long endNanos = System.nanoTime();
        Instant endTime = Instant.now();

        if (!failures.isEmpty()) {
            Map.Entry<Path, IOException> first = failures.entrySet().iterator().next();
            throw new IOException("Could not process " + first.getKey().getFileName()
                    + ": " + first.getValue().getMessage(), first.getValue());
        }

        // Re-assemble in the fixed dataset order so output is identical to Part A.
        List<FileStatistics> ordered = new ArrayList<>();
        for (Path file : files) {
            ordered.add(results.get(file));
        }
        return new ProcessingResult("Part B - Multithreaded", startNanos, endNanos, startTime, endTime, ordered);
    }

    public BenchmarkSummary run() throws IOException, InterruptedException {
        System.out.println();
        System.out.println("=== PART B: MULTITHREADED FILE PROCESSING (" + files.size() + " threads, 1 per file) ===");

        // Reference data from Part A: every Part B run must match it exactly.
        ProcessingResult reference = baselineA.getTrials().get(0);

        BenchmarkSummary summary = BenchmarkRunner.run("Part B - Multithreaded", () -> {
            ProcessingResult result = processOnce();
            if (!reference.hasSameContentAs(result)) {
                throw new IllegalStateException("Part B statistics differ from Part A!");
            }
            return result;
        });
        summary.calculateSpeedup(baselineA.getAverageMillis());

        ProcessingResult last = summary.getTrials().get(summary.getTrials().size() - 1);
        System.out.println();
        System.out.println("  Per-file statistics and totals:");
        last.printFileStatistics();

        summary.printReport();
        System.out.println();
        System.out.println("  Validation: Part A and Part B totals are IDENTICAL.");
        System.out.printf(Locale.US, "  Speedup = Part A avg / Part B avg = %.3f / %.3f = %.2f%n",
                baselineA.getAverageMillis(), summary.getAverageMillis(), summary.getSpeedup());
        return summary;
    }
}
