package com.mycompany.fileprocessingbenchmark;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Part C - CPU-bound processing with SHA-256.
 *
 * Compares a sequential and a multithreaded (one thread per file) implementation
 * and verifies that both produce identical hashes.
 *
 * The static method {@link #computeSha256(Path)} is reused by Part D.
 */
public class PartC_SHA256 {

    private static final int BUFFER_SIZE = 64 * 1024; // files are processed in 64 KB chunks

    private final List<Path> files;

    public PartC_SHA256(List<Path> files) {
        this.files = files;
    }

    // ------------------------------------------------------------ core hashing

    /**
     * Computes the SHA-256 of one file as a lowercase hex string.
     * The file is streamed through a BufferedInputStream in fixed-size chunks,
     * so memory use is constant regardless of file size.
     * A new MessageDigest is created per call because MessageDigest is NOT thread-safe.
     */
    public static String computeSha256(Path file) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available in this JVM", e);
        }

        byte[] chunk = new byte[BUFFER_SIZE];
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file), BUFFER_SIZE)) {
            int read;
            while ((read = in.read(chunk)) != -1) {
                digest.update(chunk, 0, read);
            }
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    /** Untimed helper: hashes all files sequentially (used as reference by Part D). */
    public static Map<String, String> computeSequentialHashes(List<Path> files) throws IOException {
        Map<String, String> hashes = new LinkedHashMap<>();
        for (Path file : files) {
            hashes.put(file.getFileName().toString(), computeSha256(file));
        }
        return hashes;
    }

    // ------------------------------------------------------------- sequential

    public ProcessingResult runSequentialOnce() throws IOException {
        Map<String, String> hashes = new LinkedHashMap<>();

        Instant startTime = Instant.now();
        long startNanos = System.nanoTime();

        for (Path file : files) {
            hashes.put(file.getFileName().toString(), computeSha256(file));
        }

        long endNanos = System.nanoTime();
        Instant endTime = Instant.now();
        return new ProcessingResult("Part C - SHA-256 Sequential", startNanos, endNanos, startTime, endTime, hashes);
    }

    // ----------------------------------------------------------- multithreaded

    /** Runnable executed by each worker: hashes exactly one file independently. */
    private static class HashWorker implements Runnable {
        private final Path file;
        private final Map<Path, String> results;
        private final Map<Path, IOException> failures;

        HashWorker(Path file, Map<Path, String> results, Map<Path, IOException> failures) {
            this.file = file;
            this.results = results;
            this.failures = failures;
        }

        @Override
        public void run() {
            try {
                results.put(file, computeSha256(file));
            } catch (IOException e) {
                failures.put(file, e);
            }
        }
    }

    public ProcessingResult runMultithreadedOnce() throws IOException, InterruptedException {
        Map<Path, String> results = new ConcurrentHashMap<>();
        Map<Path, IOException> failures = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();

        Instant startTime = Instant.now();
        long startNanos = System.nanoTime();

        for (Path file : files) {
            Thread worker = new Thread(new HashWorker(file, results, failures), "Hash-" + file.getFileName());
            threads.add(worker);
            worker.start();
        }
        for (Thread worker : threads) {
            worker.join();
        }

        long endNanos = System.nanoTime();
        Instant endTime = Instant.now();

        if (!failures.isEmpty()) {
            Map.Entry<Path, IOException> first = failures.entrySet().iterator().next();
            throw new IOException("Could not hash " + first.getKey().getFileName()
                    + ": " + first.getValue().getMessage(), first.getValue());
        }

        Map<String, String> ordered = new LinkedHashMap<>();
        for (Path file : files) {
            ordered.put(file.getFileName().toString(), results.get(file));
        }
        return new ProcessingResult("Part C - SHA-256 Multithreaded", startNanos, endNanos, startTime, endTime, ordered);
    }

    // -------------------------------------------------------------------- run

    public void run() throws IOException, InterruptedException {
        System.out.println();
        System.out.println("=== PART C: CPU-BOUND PROCESSING (SHA-256) ===");

        // A. Sequential
        BenchmarkSummary sequential = BenchmarkRunner.run("Part C(A) - SHA-256 Sequential", this::runSequentialOnce);
        Map<String, String> reference = sequential.getWarmUp().getFileHashes();

        // B. Multithreaded - every run (warm-up included) is checked against the sequential hashes.
        BenchmarkSummary multithreaded = BenchmarkRunner.run("Part C(B) - SHA-256 Multithreaded (1 thread per file)", () -> {
            ProcessingResult result = runMultithreadedOnce();
            if (!reference.equals(result.getFileHashes())) {
                throw new IllegalStateException("Multithreaded SHA-256 hashes differ from sequential hashes!");
            }
            return result;
        });

        sequential.calculateSpeedup(sequential.getAverageMillis());
        multithreaded.calculateSpeedup(sequential.getAverageMillis());

        // Hash comparison (taken from the last measured trial of each approach).
        Map<String, String> seqHashes = sequential.getTrials().get(BenchmarkRunner.MEASURED_TRIALS - 1).getFileHashes();
        Map<String, String> mtHashes = multithreaded.getTrials().get(BenchmarkRunner.MEASURED_TRIALS - 1).getFileHashes();

        System.out.println();
        System.out.println("  SHA-256 hashes per file:");
        for (Map.Entry<String, String> entry : seqHashes.entrySet()) {
            String mtHash = mtHashes.get(entry.getKey());
            System.out.println("  File: " + entry.getKey());
            System.out.println("    Sequential    : " + entry.getValue());
            System.out.println("    Multithreaded : " + mtHash);
            System.out.println("    Match         : " + (entry.getValue().equals(mtHash) ? "YES" : "NO"));
        }

        sequential.printReport();
        multithreaded.printReport();

        System.out.println();
        System.out.println("  Validation: all " + seqHashes.size()
                + " hashes are IDENTICAL in sequential and multithreaded runs (checked in every run).");
        System.out.printf(Locale.US, "  Speedup = Sequential avg / Multithreaded avg = %.3f / %.3f = %.2f%n",
                sequential.getAverageMillis(), multithreaded.getAverageMillis(), multithreaded.getSpeedup());
    }
}
