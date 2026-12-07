package com.mycompany.fileprocessingbenchmark;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Entry point: validates the dataset once, then shows the menu.
 *
 * Usage: java Main [datasetDirectory] Default directory: "dataset"
 */
public class FileProcessingBenchmark {

    private static final int EXPECTED_FILE_COUNT = 10;
    private static final String DEFAULT_DATASET_DIR = "dataset";

    /**
     * Small functional interface so every menu action shares one error handler.
     */
    private interface Action {

        void run() throws IOException, InterruptedException;
    }

    private final List<Path> files;
    private BenchmarkSummary partABaseline;
    private boolean interrupted = false;

    private FileProcessingBenchmark(List<Path> files) {
        this.files = files;
    }

    public static void main(String[] args) {
        System.out.println("Program Started!");
        Path datasetDir = Paths.get(
                args.length > 0 ? args[0] : DEFAULT_DATASET_DIR
        );

        List<Path> files;

        // Load dataset files directly
        try (Stream<Path> stream = Files.list(datasetDir)) {

            files = stream
                    .filter(Files::isRegularFile)
                    .sorted()
                    .collect(Collectors.toList());

        } catch (IOException e) {
            System.err.println("Dataset error: " + e.getMessage());
            return;
        }

        // Validate dataset file count
        if (files.size() != EXPECTED_FILE_COUNT) {
            System.err.println(
                    "Expected " + EXPECTED_FILE_COUNT
                    + " files, but found " + files.size()
            );
            return;
        }

        // Create application and show menu
        FileProcessingBenchmark app
                = new FileProcessingBenchmark(files);
        app.showMenu(datasetDir);
    }

    private void showMenu(Path datasetDir) {

        System.out.println(
                "Performance Analysis of Multithreaded File Processing"
        );

        System.out.println(
                "Dataset: " + datasetDir.toAbsolutePath()
                + " (" + files.size() + " files)"
        );

        System.out.println(
                "Procedure per experiment: 1 warm-up run (excluded) + "
                + BenchmarkRunner.MEASURED_TRIALS
                + " measured trials."
        );

        System.out.println(
                "Note: the operating system caches recently read files in memory, so disk reads"
        );

        System.out.println(
                "      after the first pass are faster. The warm-up run fills this cache, which"
        );

        System.out.println(
                "      keeps the measured trials comparable (but I/O is then mostly memory-bound)."
        );

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running && !interrupted) {

            System.out.println();
            System.out.println("==================== MENU ====================");
            System.out.println("1. Run Part A - Sequential Processing");
            System.out.println("2. Run Part B - Multithreaded Processing");
            System.out.println("3. Run Part C - SHA-256 Comparison");
            System.out.println("4. Run Part D - Scalability Experiment");
            System.out.println("5. Run All Experiments");
            System.out.println("0. Exit");

            System.out.print("Select an option: ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    execute(this::runPartA);
                    break;

                case "2":
                    execute(this::runPartB);
                    break;

                case "3":
                    execute(() -> new PartC_SHA256(files).run());
                    break;

                case "4":
                    execute(() -> new PartD_Scalability(files).run());
                    break;

                case "5":
                    execute(this::runAll);
                    break;

                case "0":
                    running = false;
                    System.out.println("Goodbye.");
                    break;

                default:
                    System.out.println(
                            "Invalid option. Please enter 0-5."
                    );
            }
        }
    }

    private void runPartA()
            throws IOException, InterruptedException {

        partABaseline = new PartA_Sequential(files).run();

    }

    private void runPartB()
            throws IOException, InterruptedException {

        if (partABaseline == null) {

            System.out.println(
                    "Part B needs the Part A baseline for its speedup - running Part A first."
            );

            runPartA();
        }

        new PartB_Multithreaded(files, partABaseline).run();
    }

    private void runAll()
            throws IOException, InterruptedException {

        runPartA();
        runPartB();

        new PartC_SHA256(files).run();

        new PartD_Scalability(files).run();
    }

    /**
     * Central exception handling: file problems, interruption and validation
     * failures.
     */
    private void execute(Action action) {

        try {

            action.run();

        } catch (IOException e) {

            System.err.println("File error: " + e.getMessage());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            interrupted = true;

            System.err.println("Experiment interrupted.");

        } catch (IllegalStateException e) {

            System.err.println(
                    "Validation failed: " + e.getMessage()
            );
        }
    }
}
