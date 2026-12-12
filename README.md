# File Processing Benchmark

A Java console application that compares sequential and multithreaded processing of a fixed dataset. It measures text statistics and SHA-256 hashing, validates that parallel results match sequential results, and reports execution times and speedups.

> **Dataset required:** [Download the benchmark dataset](https://drive.google.com/drive/folders/1CitGNiKONyHHqsAiahMkCNxHqmnRgFhu?usp=sharing). Place exactly **10 regular files directly inside `dataset/`** (or the directory you pass to the program). The application does not download the data automatically.

## Table of Contents

- [Overview](#overview)
- [Benchmark Experiments](#benchmark-experiments)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [Instructions to Run the Program](#instructions-to-run-the-program)
- [Screenshots of Program Execution](#screenshots-of-program-execution)
- [Sample Results](#sample-results)
- [Benchmark Methodology](#benchmark-methodology)

## Overview

The project demonstrates file I/O, Java concurrency, and repeatable performance measurement. It streams input files rather than loading them entirely into memory. Each experiment performs one warm-up run followed by five measured trials; the warm-up is excluded from reported statistics.

The program checks that results remain consistent across trials and verifies that sequential and multithreaded processing produce identical statistics or hashes. It is intended as a controlled benchmark, not a general-purpose file-processing library.

## Benchmark Experiments

| Part | Experiment | Description |
| --- | --- | --- |
| **A** | Sequential text statistics | Counts lines, words, and characters in each file using one thread. |
| **B** | Multithreaded text statistics | Processes files concurrently with one worker thread per file; validates totals against Part A. |
| **C** | SHA-256 comparison | Compares sequential hashing with one hashing thread per file and validates all hashes. |
| **D** | SHA-256 scalability | Measures fixed thread pools of 1, 2, 4, 8, and 16 threads. |

Part B runs Part A first when needed to establish its speedup baseline. The interactive menu also offers an option to run all experiments.

## Technologies

- **Java 25** (Maven compiler release: 25)
- **Apache Maven** for building and running
- Java I/O/NIO, `ExecutorService`, `Future`, `ConcurrentHashMap`, and `MessageDigest`
- No third-party runtime dependencies are declared in `pom.xml`

## Project Structure

```text
FileProcessingBenchmark/
├── pom.xml
├── Report.pdf
├── screenshot/                 # Execution screenshots and report charts
├── src/main/java/com/mycompany/fileprocessingbenchmark/
│   ├── FileProcessingBenchmark.java  # Console entry point and menu
│   ├── BenchmarkRunner.java          # Warm-up and measured trials
│   ├── BenchmarkSummary.java         # Timing statistics and reporting
│   ├── ProcessingResult.java         # Run results and speedup
│   ├── FileStatistics.java           # Per-file text statistics
│   ├── PartA_Sequential.java         # Sequential text processing
│   ├── PartB_Multithreaded.java      # One worker per file
│   ├── PartC_SHA256.java             # Sequential and parallel hashing
│   ├── PartD_Scalability.java        # Fixed-pool scalability experiment
│   └── SystemInfo.java               # System and JVM information
└── dataset/                    # Local input data; excluded from Git
```

## Instructions to Run the Program

### Requirements

- JDK 25
- Apache Maven
- Exactly 10 input files in the dataset directory
- A terminal that supports interactive input

### 1. Clone the repository

```bash
git clone https://github.com/baselshab/FileProcessingBenchmark.git
cd FileProcessingBenchmark
```

### 2. Prepare the dataset

Download the files from the [dataset folder](https://drive.google.com/drive/folders/1CitGNiKONyHHqsAiahMkCNxHqmnRgFhu?usp=sharing) and put exactly 10 regular files directly in the default `dataset/` directory:

```bash
mkdir -p dataset
# Copy or extract the 10 dataset files directly into dataset/
```

The `/dataset/` directory is ignored by Git, so the input files stay local and are not committed.

### 3. Build the project

```bash
mvn clean package
```

### 4. Start the program

Use the default `dataset/` folder:

```bash
mvn exec:java
```

Or provide a different dataset directory:

```bash
mvn exec:java -Dexec.args="/path/to/dataset"
```

On Windows, for example:

```powershell
mvn exec:java "-Dexec.args=C:\\path\\to\\dataset"
```

When the menu appears, enter an option:

```text
1  Run Part A - Sequential Processing
2  Run Part B - Multithreaded Processing
3  Run Part C - SHA-256 Comparison
4  Run Part D - Scalability Experiment
5  Run All Experiments
0  Exit
```

The program reads the dataset path from the first command-line argument; if omitted, it uses `dataset`. Run it from the project root when using the default folder. The Maven JAR is not configured as an executable JAR, so launch the application with `mvn exec:java` as shown above.

## Screenshots of Program Execution

The following screenshots show measured output from the program. Select a section to expand it.

<details>
<summary>Part A — Sequential text processing</summary>

![Part A sequential benchmark output](screenshot/A.png)

</details>

<details>
<summary>Part B — Multithreaded text processing</summary>

![Part B multithreaded benchmark output and validation](screenshot/B.png)

</details>

<details>
<summary>Part C — Sequential and multithreaded SHA-256</summary>

![Part C sequential SHA-256 benchmark output](screenshot/C1-1.png)

![Part C multithreaded SHA-256 output and validation](screenshot/C2-1.png)

</details>

<details>
<summary>Part D — Thread-pool scalability</summary>

![Part D timing and speedup comparison for each thread-pool size](screenshot/D-1.png)

</details>

Additional result charts are available in [`screenshot/`](screenshot/), including [Part A vs. Part B](screenshot/fig1_partA_vs_partB.png), [Part C SHA-256](screenshot/fig2_partC_sha256.png), and Part D execution-time, speedup, and efficiency plots.

## Sample Results

The project report records the following averages for one run. Times are in milliseconds; the warm-up is excluded and each average uses five measured trials.

| Experiment | Average time | Speedup |
| --- | ---: | ---: |
| Part A — sequential text statistics | 1,446.202 ms | 1.00x (baseline) |
| Part B — multithreaded text statistics (10 threads) | 241.855 ms | 5.98x vs. Part A |
| Part C — sequential SHA-256 | 1,711.446 ms | 1.00x (baseline) |
| Part C — multithreaded SHA-256 (10 threads) | 291.889 ms | 5.86x vs. sequential |

Part D scalability results from the same report:

| Pool size | Average time | Speedup vs. 1 thread |
| ---: | ---: | ---: |
| 1 | 1,714.896 ms | 1.00x |
| 2 | 863.896 ms | 1.99x |
| 4 | 514.640 ms | 3.33x |
| 8 | 400.544 ms | 4.28x |
| 16 | 301.304 ms | 5.69x |

These are example results from the recorded environment, not guaranteed performance. Results vary with CPU, storage, operating system, JVM, file sizes, and system load. Since the benchmark processes 10 files, a pool larger than 10 workers cannot run more than 10 hashing tasks simultaneously.

## Benchmark Methodology

- One warm-up run is performed for each configuration and excluded from the statistics.
- Five measured trials are used to calculate average, median, minimum, and maximum execution times.
- Elapsed time is measured with `System.nanoTime()`; readable timestamps are reported separately.
- Speedup is calculated as `baseline average time / experiment average time`.
- The operating system may cache files after the first read, so later trials can be faster and may be memory-cache-bound rather than cold-disk measurements.
- Part A and Part B compare line, word, and character totals. Part C and Part D verify hashes across configurations.

See [`Report.pdf`](Report.pdf) for the full project report and [`screenshot/`](screenshot/) for execution captures and plots.
