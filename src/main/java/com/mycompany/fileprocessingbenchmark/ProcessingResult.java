package com.mycompany.fileprocessingbenchmark;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Stores the result of ONE run (warm-up or measured trial) of an experiment:
 * start time, end time, execution time, totals and (optionally) speedup.
 *
 * Two kinds of experiments use it:
 *  - Parts A / B : per-file {@link FileStatistics} + total lines/words/characters
 *  - Parts C / D : per-file SHA-256 hashes (totals stay 0)
 *
 * Two clocks are stored:
 *  - System.nanoTime() values  -> used ONLY to compute the execution time (accurate,
 *                                 monotonic, not affected by clock adjustments)
 *  - Instant wall-clock values -> used ONLY to display a human-readable start/end time
 */
public class ProcessingResult {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS").withZone(ZoneId.systemDefault());

    private final String label;
    private final long startNanos;
    private final long endNanos;
    private final Instant startTime;
    private final Instant endTime;
    private final long executionTimeNanos;

    private final long totalLines;
    private final long totalWords;
    private final long totalCharacters;

    private final List<FileStatistics> fileStatistics;
    private final Map<String, String> fileHashes;

    /** Speedup versus a baseline; 0 means "not calculated yet". */
    private double speedup;

    /** Constructor for Parts A and B (line/word/character statistics). Totals are derived. */
    public ProcessingResult(String label, long startNanos, long endNanos,
                            Instant startTime, Instant endTime,
                            List<FileStatistics> fileStatistics) {
        this(label, startNanos, endNanos, startTime, endTime, fileStatistics,
                Collections.<String, String>emptyMap());
    }

    /** Constructor for Parts C and D (SHA-256 hashes: file name -> hex digest). */
    public ProcessingResult(String label, long startNanos, long endNanos,
                            Instant startTime, Instant endTime,
                            Map<String, String> fileHashes) {
        this(label, startNanos, endNanos, startTime, endTime,
                Collections.<FileStatistics>emptyList(), fileHashes);
    }

    private ProcessingResult(String label, long startNanos, long endNanos,
                             Instant startTime, Instant endTime,
                             List<FileStatistics> fileStatistics, Map<String, String> fileHashes) {
        this.label = label;
        this.startNanos = startNanos;
        this.endNanos = endNanos;
        this.startTime = startTime;
        this.endTime = endTime;
        this.executionTimeNanos = calculateExecutionTime();
        this.fileStatistics = Collections.unmodifiableList(new ArrayList<>(fileStatistics));
        this.fileHashes = Collections.unmodifiableMap(new LinkedHashMap<>(fileHashes));

        long lines = 0, words = 0, characters = 0;
        for (FileStatistics stats : fileStatistics) {
            lines += stats.getLineCount();
            words += stats.getWordCount();
            characters += stats.getCharacterCount();
        }
        this.totalLines = lines;
        this.totalWords = words;
        this.totalCharacters = characters;
    }

    /** Execution time = end - start, both taken from System.nanoTime(). */
    public final long calculateExecutionTime() {
        return endNanos - startNanos;
    }

    /**
     * Speedup = baseline average time / this experiment's average time.
     * Both values must be in the same unit (milliseconds here).
     */
    public static double calculateSpeedup(double baselineAverageMillis, double experimentAverageMillis) {
        if (experimentAverageMillis <= 0) {
            return 0;
        }
        return baselineAverageMillis / experimentAverageMillis;
    }

    /**
     * True when both results contain exactly the same data
     * (same per-file statistics, totals and hashes). Timing is ignored.
     */
    public boolean hasSameContentAs(ProcessingResult other) {
        return totalLines == other.totalLines
                && totalWords == other.totalWords
                && totalCharacters == other.totalCharacters
                && fileStatistics.equals(other.fileStatistics)
                && fileHashes.equals(other.fileHashes);
    }

    /** Prints the per-file table and the totals (Parts A and B). */
    public void printFileStatistics() {
        System.out.printf(Locale.US, "  %-24s %14s %14s %16s%n", "File Name", "Lines", "Words", "Characters");
        System.out.println("  " + "-".repeat(71));
        for (FileStatistics s : fileStatistics) {
            System.out.printf(Locale.US, "  %-24s %,14d %,14d %,16d%n",
                    s.getFileName(), s.getLineCount(), s.getWordCount(), s.getCharacterCount());
        }
        System.out.println("  " + "-".repeat(71));
        System.out.printf(Locale.US, "  %-24s %,14d %,14d %,16d%n",
                "TOTAL", totalLines, totalWords, totalCharacters);
    }

    // ---------------------------------------------------------------- getters

    public String getLabel()                       { return label; }
    public long getStartNanos()                    { return startNanos; }
    public long getEndNanos()                      { return endNanos; }
    public Instant getStartTime()                  { return startTime; }
    public Instant getEndTime()                    { return endTime; }
    public String getFormattedStartTime()          { return TIME_FORMAT.format(startTime); }
    public String getFormattedEndTime()            { return TIME_FORMAT.format(endTime); }
    public long getExecutionTimeNanos()            { return executionTimeNanos; }
    public double getExecutionTimeMillis()         { return executionTimeNanos / 1_000_000.0; }
    public long getTotalLines()                    { return totalLines; }
    public long getTotalWords()                    { return totalWords; }
    public long getTotalCharacters()               { return totalCharacters; }
    public List<FileStatistics> getFileStatistics(){ return fileStatistics; }
    public Map<String, String> getFileHashes()     { return fileHashes; }
    public double getSpeedup()                     { return speedup; }
    public void setSpeedup(double speedup)         { this.speedup = speedup; }

    @Override
    public String toString() {
        return String.format(Locale.US,
                "ProcessingResult{%s, start=%s, end=%s, time=%.3f ms, lines=%d, words=%d, chars=%d, speedup=%.2f}",
                label, getFormattedStartTime(), getFormattedEndTime(), getExecutionTimeMillis(),
                totalLines, totalWords, totalCharacters, speedup);
    }
}
