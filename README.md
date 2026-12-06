# FileProcessingBenchmark

> **Dataset download:** [Download the benchmark dataset from Google Drive](https://drive.google.com/drive/folders/1CitGNiKONyHHqsAiahMkCNxHqmnRgFhu?usp=sharing). Download the files and place exactly 10 regular files directly inside the `dataset/` directory before running the application. The program does not download the dataset automatically.

A Java console application that benchmarks sequential and multithreaded file processing. The project processes exactly ten files in a dataset directory, compares line/word/character statistics, computes SHA-256 hashes, and measures execution time and speedup across several thread configurations.

## Project Overview

`FileProcessingBenchmark` is a Maven-based Java application built for performance analysis. It reads regular files from a dataset directory and provides four benchmark experiments:

- sequential line, word, and character counting;
- multithreaded file statistics, with one worker thread per file;
- sequential and multithreaded SHA-256 hashing; and
- SHA-256 scalability testing with fixed thread pools of 1, 2, 4, 8, and 16 threads.

The application validates every benchmarked result by comparing the warm-up and measured runs, as well as comparing the final sequential and multithreaded output. It is not a general-purpose file-processing library; it is designed for controlled benchmarks using exactly ten input files.

## Project Objectives

- Compare sequential and concurrent file-processing performance.
- Demonstrate thread creation, joining, `ExecutorService`, and concurrent result collection.
- Measure execution time using `System.nanoTime()` for monotonic timing.
- Use one warm-up run followed by five measured trials for each experiment.
- Calculate average, median, minimum, maximum, and speedup values.
- Verify that parallel processing produces the same statistics and hashes as sequential processing.
- Compare SHA-256 scalability for fixed pool sizes from one through sixteen threads.

## Technologies and Tools Used

- **Java 25** — configured through Maven's `maven.compiler.release` property.
- **Apache Maven** — project building and dependency-free JAR packaging.
- **Java I/O and NIO** — `Files`, `Paths`, `BufferedReader`, and `BufferedInputStream`.
- **Java Concurrency** — `Thread`, `join()`, `ConcurrentHashMap`, `ExecutorService`, and `Future`.
- **Java Cryptography** — `MessageDigest` with the `SHA-256` algorithm.
- **Java Time API** — `System.nanoTime()` and `Instant`.
- **Console I/O** — `Scanner` and formatted `System.out` output.

No third-party runtime dependencies are declared in `pom.xml`.

## Project Structure

```text
FileProcessingBenchmark/
├── pom.xml
├── .gitignore
├── src/
│   └── main/
│       └── java/
│           └── com/mycompany/fileprocessingbenchmark/
│               ├── FileProcessingBenchmark.java  # Console entry point and menu
│               ├── BenchmarkRunner.java           # Warm-up and five-trial runner
│               ├── BenchmarkSummary.java          # Trial statistics and reporting
│               ├── ProcessingResult.java          # Run data, timing, totals, and speedup
│               ├── FileStatistics.java            # Per-file text statistics
│               ├── PartA_Sequential.java          # Sequential statistics benchmark
│               ├── PartB_Multithreaded.java       # One-thread-per-file benchmark
│               ├── PartC_SHA256.java              # Sequential vs. parallel SHA-256
│               ├── PartD_Scalability.java         # Fixed-size thread pool experiment
│               └── SystemInfo.java                # Windows system and JVM information
└── target/
    ├── FileProcessingBenchmark-1.0-SNAPSHOT.jar
    └── classes/
```

The `dataset/` directory is excluded through `.gitignore` and must be supplied by the user or created locally.

## Main Features and Functionality

### Interactive Console Menu

The main class loads a dataset directory from the first command-line argument or uses `dataset` by default. It lists regular files, sorts them by path, and requires exactly ten files.

The menu provides:

1. Part A — sequential text processing.
2. Part B — multithreaded text processing.
3. Part C — sequential and multithreaded SHA-256 hashing.
4. Part D — SHA-256 scalability at 1, 2, 4, 8, and 16 threads.
5. Run all experiments.
6. Exit.

Running Part B on its own automatically runs Part A first because Part B uses the Part A average as its speedup baseline.

### Text Statistics

`FileStatistics.fromFile()` processes files through a UTF-8 `BufferedReader` and a 64 KB character buffer. In one pass, it counts:

- lines, with a final line counted when it has no trailing newline;
- words, defined as maximal sequences of non-whitespace characters; and
- characters, including line-break characters.

The implementation streams input instead of loading the complete file into memory.

### Sequential and Multithreaded Processing

**Part A** processes all ten files in the caller thread and establishes the baseline.

**Part B** creates exactly one `Thread` for each file. It uses separate `ConcurrentHashMap` entries for results and I/O failures, joins every worker, and reassembles results in sorted dataset order. It verifies identical totals and per-file statistics against Part A.

### SHA-256 Processing

`PartC_SHA256.computeSha256()` streams each file through a 64 KB `BufferedInputStream`, creates a separate `MessageDigest` instance for each call, and returns lowercase hexadecimal output.

Part C runs:

- a sequential SHA-256 implementation; and
- a multithreaded implementation with one hash thread per file.

The hashes are compared for every run and printed file by file.

### Scalability Experiment

Part D reuses `computeSha256()` and submits one hashing task per file to fixed thread pools. It measures 1, 2, 4, 8, and 16 threads, verifies identical hashes, and compares all averages against the 1-thread Part D configuration.

### Benchmark Measurement

`BenchmarkRunner` applies the same procedure to every experiment:

1. one warm-up run, excluded from statistics; and
2. five measured trials.

`BenchmarkSummary` calculates the average, median, minimum, and maximum from trial execution times and reports the warm-up separately. It also rejects inconsistent output between runs.

## How the Project Works

```text
main()
  -> load and validate dataset directory
  -> collect exactly 10 regular files
  -> display menu
  -> execute selected benchmark
       -> one warm-up run
       -> five measured trials
       -> verify consistency
       -> calculate statistics and speedup
       -> print console report
```

Timing is based on `System.nanoTime()` differences and converted to milliseconds. Wall-clock `Instant` values are stored separately and used only for readable timestamps.

Speedup is calculated as:

```text
speedup = baseline average time / experiment average time
```

A value above `1.00` means the compared experiment averaged faster than its selected baseline.

## How to Install and Run the Project

### Requirements

- JDK 25
- Apache Maven
- Exactly ten regular files inside the selected dataset directory
- A terminal with interactive input

On Windows, `SystemInfo` additionally uses `wmic` commands for hardware details. The benchmark itself is console-based and is not currently Windows-specific in its file-processing logic.

### 1. Clone the Repository

```bash
git clone https://github.com/baselshab/FileProcessingBenchmark.git
cd FileProcessingBenchmark
```

### 2. Download and Prepare the Dataset

Download the dataset from [the Google Drive folder](https://drive.google.com/drive/folders/1CitGNiKONyHHqsAiahMkCNxHqmnRgFhu?usp=sharing). Create the default `dataset/` directory if needed, then extract or copy exactly ten regular files directly into it:

```bash
mkdir -p dataset
```

The application does not fetch files from Google Drive itself. The `.gitignore` file ignores `/dataset/`, so the data remains local and is not committed to the repository.

### 3. Build the Project

```bash
mvn clean package
```

This generates:

```text
target/FileProcessingBenchmark-1.0-SNAPSHOT.jar
```

### 4. Run the Application

Use the default `dataset` directory:

```bash
mvn exec:java
```

Or run with an explicit dataset path:

```bash
mvn exec:java -Dexec.args="/path/to/dataset"
```

The executable JAR can also be run directly if the Java 25 runtime is available:

```bash
java -jar target/FileProcessingBenchmark-1.0-SNAPSHOT.jar

java -jar target/FileProcessingBenchmark-1.0-SNAPSHOT.jar /path/to/dataset
```

After startup, enter a menu option from `0` to `5`.

### Optional System Information

The `SystemInfo` class has a separate `main` method and can print operating system, JVM, memory, processor, and storage information:

```bash
java -cp target/classes com.mycompany.fileprocessingbenchmark.SystemInfo
```

## Performance Results

The repository does not include a committed dataset or a recorded benchmark-results table. Consequently, no stable numerical performance results are available for this README. Runtime results depend on:

- CPU core count and processor availability;
- available JVM memory;
- file size and content;
- operating-system and JVM caching;
- storage speed; and
- concurrent workload scheduling.

The program prints average, median, minimum, maximum, and speedup values at runtime. It explicitly excludes the warm-up run and performs five measured trials per benchmark configuration.

The code also explains that the warm-up run fills the operating-system cache and that subsequent measured file reads may be more memory-cache-bound than cold disk reads.

## Future Improvements

The current source does not implement these features, but suitable improvements could include:

- support a configurable number of files instead of the fixed ten-file requirement;
- add command-line options for trial count, warm-up count, and thread counts;
- export benchmark reports to CSV or JSON;
- support additional hash algorithms;
- improve cross-platform system information instead of relying on Windows `wmic`;
- add automated unit and integration tests;
- add JUnit dependencies and Maven test configuration;
- provide batch/non-interactive benchmark execution;
- add a configurable pool for Part B rather than creating one thread per file;
- include an optional dataset generator; and
- add result visualization or repeatable result comparison across machines.
