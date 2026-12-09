**Performance Analysis of Multithreaded File Processing**

&#91;Student name – Student ID – Course name – Date\]

# 1. Abstract

Multithreading is widely used to speed up data-intensive applications, but the gain depends on the type of workload and on the hardware that runs it. This study measures how much a multithreaded design improves the processing of ten log files (about 700 MB of HDFS log data) on a laptop processor with six physical cores and twelve logical processors. Four experiments were implemented in Java. First, a sequential program counted lines, words and characters and served as the baseline. Second, a multithreaded version with one thread per file performed the same work. Third, a CPU-intensive SHA-256 hashing task was executed sequentially and with one thread per file. Fourth, the hashing task was repeated with fixed thread pools of 1, 2, 4, 8 and 16 threads to study scalability. Every experiment was run once as a warm-up and five times for measurement, and the results of each multithreaded version were checked against the sequential results. Multithreading reduced the average time from 1437.2 ms to 242.4 ms for counting and from 1723.9 ms to 290.6 ms for hashing, a speedup of 5.93 in both cases. In the scalability test the speedup grew from 1.99 with two threads to 5.77 with sixteen, while the efficiency fell from 0.99 to 0.36. The speedup stayed close to the number of physical cores and far below the number of threads, which shows that adding threads beyond the available hardware gives rapidly diminishing returns.

# 2. Introduction

A thread is the smallest unit of execution that the operating system can schedule. A program can contain several threads that share the same memory and run at the same time, and this is what is usually meant by multithreading \[2\], \[3\]. For many years software became faster mainly because processor clock speeds increased. That trend has largely stopped, and processor makers now add more cores instead, so programs only get faster on new hardware if they are written to use several cores at once \[1\]. This is the reason why parallel processing has become important in web servers, databases, cloud platforms and data analysis tools, where large amounts of independent work have to be completed quickly.

In sequential execution one thread performs the tasks one after another, and the total time is the sum of the time of all tasks. In multithreaded execution the tasks are divided between several threads, so independent tasks can overlap in time and the total time can approach the time of the longest task. In practice the gain is limited. The part of a program that cannot be parallelised, the cost of creating and coordinating threads, and the number of cores and the memory system of the machine all reduce the benefit. This limit is described by Amdahl's Law \[4\], and the efficiency of a parallel program is usually lower than the number of threads suggests \[5\].

The nature of the workload also matters. A CPU-bound task spends most of its time performing computation, so its speed is controlled by the processor. An I/O-bound task spends most of its time waiting for data from a disk or a network, so its speed is controlled by the storage device. Multithreading helps these two kinds of tasks in different ways \[2\].

The aim of this experiment is to investigate whether multithreading improves the performance of file processing and how this improvement changes with the workload and with the number of threads. A dataset of ten log files taken from the HDFS collection of Loghub \[8\] was processed with four implementations written in Java using the standard thread and executor classes \[7\]:

- a sequential baseline that counts lines, words and characters;
- a multithreaded version of the same task with one thread per file;
- a CPU-intensive task that computes the SHA-256 hash \[6\] of every file, in a sequential and in a multithreaded version;
- a scalability experiment that runs the hashing task with 1, 2, 4, 8 and 16 threads.

The rest of the report is organised as follows. Section 3 describes the experimental environment, Section 4 explains the implementation of each part, Section 5 presents the measured results, Section 6 analyses them, and Section 7 gives the conclusions.

# 3. Experimental Environment

This section describes the hardware and software environment used to conduct the experiments, along with the dataset used to evaluate and compare sequential and multithreaded file processing.

## 3.1 Hardware Specifications

All experiments were performed on a personal computer with the following hardware specifications:

| Component | Specification |
| --- | --- |
| CPU Model | Intel Core i5-10500H @ 2.50 GHz |
| Physical Cores | 6 |
| Logical Processors | 12 |
| Total RAM | 15.83 GB |
| Storage Type | SSD |
| Storage Model | KINGSTON SNVS500G |
| Storage Capacity | 500 GB |

The dataset files were stored on the SSD during the experiments. The system provides 12 logical processors, allowing multiple threads to execute concurrently.

## 3.2 Software Environment

The experiments were implemented and executed using the following software environment:

| Component | Specification |
| --- | --- |
| Operating System | Windows 11 (64-bit) |
| Java Version | 25.0.1 |
| Java Runtime | OpenJDK Runtime Environment 25.0.1+8-LTS |
| Java Virtual Machine | OpenJDK 64-Bit Server VM |
| IDE | Apache NetBeans IDE 28 |
| Programming Language | Java |

The Java programming language was used to implement both sequential and multithreaded file processing approaches. Apache NetBeans IDE 28 was used as the development environment.

## 3.3 Dataset Description

The experiments used the HDFS Log Dataset obtained from LogHub, specifically the HDFS\_v1 dataset.

Dataset Source: https://github.com/logpai/loghub/tree/master/HDFS

To prepare the dataset, the first 700 MB of the original HDFS\_v1 dataset were selected and divided into 10 separate text files. Each file contains approximately 73.4 million characters. All files were stored on the SSD and used as input for both sequential and multithreaded processing.

The dataset consists of HDFS system log records representing activities within the Hadoop Distributed File System.

**Dataset Statistics**

The following table presents the overall statistics of the prepared dataset:

| Metric | Value |
| --- | --- |
| Number of Files | 10 |
| Total Lines | 5,239,322 |
| Total Words | 64,606,382 |
| Total Characters | 734,003,196 |
| Average Characters per File | 73,400,320 |
| Total Dataset Size | Approximately 700 MB |

**Per-File Statistics**

| File Name | Lines | Words | Characters |
| --- | --- | --- | --- |
| file.txt | 521,072 | 6,540,802 | 73,400,415 |
| file2.txt | 521,694 | 6,493,888 | 73,400,323 |
| file3.txt | 519,512 | 6,527,765 | 73,400,330 |
| file4.txt | 556,748 | 6,735,461 | 73,400,289 |
| file5.txt | 516,384 | 5,908,161 | 73,400,367 |
| file6.txt | 516,208 | 6,537,417 | 73,400,239 |
| file7.txt | 521,054 | 6,438,911 | 73,400,404 |
| file8.txt | 527,977 | 6,477,432 | 73,400,214 |
| file9.txt | 520,576 | 6,322,334 | 73,400,361 |
| file10.txt | 518,097 | 6,624,211 | 73,400,254 |
| Total | 5,239,322 | 64,606,382 | 734,003,196 |

The same dataset was used in both sequential and multithreaded experiments to ensure consistency and fairness in the performance comparison.

# 4. Methodology and Implementation

This section describes how each part of the assignment was implemented and how the measurements were taken. The program is written in Java and is organised so that every experiment goes through the same measurement procedure. This keeps the comparison between the four parts fair.

All experiments use the same dataset of 10 files. At start-up the program lists the dataset directory, keeps only regular files, sorts them by name, and refuses to run if the number of files is not exactly 10. Because the list is sorted once and shared by all parts, every experiment sees the files in the same order.

**Measurement procedure.** Each experiment is run through a common class, `BenchmarkRunner`, which performs one warm-up run followed by five measured trials. The warm-up run is reported separately and is excluded from every statistic. Its purpose is to let the JVM compile the hot code paths and to load the files into the operating system's file cache, so that the five measured trials start from comparable conditions. From the five trials the program computes the average, median, minimum and maximum execution time. Speedup is always calculated from average times, not from single trials.

Two clocks are recorded for each run. `System.nanoTime()` is used only to calculate the execution time, because it is monotonic and is not affected by changes to the system clock. A wall-clock `Instant` is stored only so that a readable start and end time can be printed. After the runs finish, the program also checks that every trial produced exactly the same data as the warm-up run, and it stops with an error if they differ. This means a faster result can never come from a run that silently processed the files incorrectly.

Speedup is defined as

**Speedup = T\_baseline / T\_experiment**

where both values are average execution times in milliseconds. In Parts A to C the baseline is the average sequential time of the relevant workload, and in Part D it is the average time of the one-thread configuration.

## 4.1 Part A – Sequential File Processing

In Part A a single thread, the one that calls the method, processes the files one after another. The loop in `PartA_Sequential` finishes one file completely before it opens the next, and no other thread is created. The timer starts just before the loop and stops just after it, so the measured time covers reading and counting for all 10 files and nothing else.

The counting itself is done by a static method, `FileStatistics.fromFile`. It reads the file in 64 KB chunks through a `BufferedReader` with UTF-8 decoding and goes through the characters in a single pass, so a whole file is never held in memory. The counting rules are:

- **Characters:** every UTF-16 character in the file is counted, including line breaks.
- **Lines:** each `\n` ends a line. If the file is non-empty and its last character is not `\n`, that final line is counted as well.
- **Words:** a word is a maximal run of characters for which `Character.isWhitespace` is false. A counter is incremented each time such a run begins.

The result for each file is stored in an immutable `FileStatistics` object (file name, lines, words, characters), and a `ProcessingResult` object adds the totals over all files together with the start time, end time and execution time of that run.

Part A was executed as one warm-up run and five measured trials. Its average time is the baseline for Part B, so its own speedup is 1.00 by definition. The program also prints the number of available processors, which is useful for interpreting the later results.

&#91;Screenshot: source code of PartA\_Sequential.processOnce and FileStatistics.fromFile\]

&#91;Screenshot: Part A console output showing the per-file table, the five trials and the statistics\]

## 4.2 Part B – Multithreaded File Processing

Part B processes the same files with exactly one worker thread per file, so 10 threads are created in each run. Every worker is a `FileWorker` that calls the same `FileStatistics.fromFile` method used in Part A. Using one shared counting routine means that any difference between Part A and Part B comes from how the work is scheduled and not from different processing logic.

The main thread starts all workers in a loop and then calls `join()` on each of them. The end time is taken only after every `join()` has returned, which guarantees that the measured interval includes the slowest worker. Thread creation and start-up are inside the timed region, because they are a real cost of this approach.

Thread safety was handled by avoiding shared mutable counters altogether. Each worker writes a single entry, keyed by its own file, into a `ConcurrentHashMap`, and an I/O error in a worker is stored in a second concurrent map instead of being thrown inside the thread. After the joins, the main thread checks that map and throws an exception if any file failed. Since the join happens before the map is read, all results are complete and visible, and the totals are computed by the main thread alone.

The results are then put back into the original dataset order so the output has the same layout as Part A. Every run of Part B, including the warm-up, is compared with the reference data from Part A, and an exception is thrown if any line, word or character count is different. The speedup of Part B is the Part A average divided by the Part B average.

&#91;Screenshot: source code of PartB\_Multithreaded (FileWorker and processOnce)\]

&#91;Screenshot: Part B console output with the statistics, validation message and speedup\]

## 4.3 Part C – CPU-Bound Processing Using SHA-256

Part C uses a heavier computation on the same files. SHA-256 is a cryptographic hash function from the SHA-2 family that maps input of any length to a fixed 256-bit digest, normally written as 64 hexadecimal characters. It is deterministic, so the same file always gives the same digest, and a change of even one byte produces a completely different one. This makes it convenient for checking correctness here: if the sequential and multithreaded versions return identical digests for every file, both must have processed the full content of each file.

The hash of one file is computed by `PartC_SHA256.computeSha256`. The file is streamed through a `BufferedInputStream` in 64 KB chunks and each chunk is passed to `MessageDigest.update`, so memory use stays constant regardless of file size. A new `MessageDigest` object is created for every call, since this class is not thread-safe and sharing one instance between workers would corrupt the results.

Two versions were implemented and measured with the same warm-up and five-trial procedure:

- **Sequential:** one thread hashes the 10 files in order.
- **Multithreaded:** one thread per file, started and joined in the same way as in Part B, with results stored in a `ConcurrentHashMap` and re-ordered afterwards.

To compare the two, the hashes from the sequential warm-up run are used as a reference. Every multithreaded run, warm-up included, is checked against it, and the program aborts if any hash differs. At the end, the per-file digests from both versions are printed side by side with a match indicator. Speedup is the sequential average divided by the multithreaded average.

&#91;Screenshot: source code of computeSha256 and the multithreaded hashing method\]

&#91;Screenshot: Part C output showing the hash comparison, statistics and speedup\]

## 4.4 Part D – Scalability Experiment

Part D studies how the SHA-256 workload behaves as the number of threads grows. The same hashing task is run with fixed thread pools of 1, 2, 4, 8 and 16 threads created with `Executors.newFixedThreadPool`. Each file is one task, so there are always 10 tasks, and the pool gives each task to the next free thread. In this part the number of threads is controlled by the pool size, not by the number of files.

In each run the tasks are submitted as `Callable` objects and the program then calls `get()` on every `Future`, which blocks until that task has finished. The pool is then shut down and `awaitTermination` is called. The end time is taken only after this, so the measurement covers pool creation, task execution and shutdown. If a task fails, the pool is stopped immediately and the error is reported.

Before the timed runs, the reference hashes are computed once, sequentially and outside the timer. Every run of every configuration is compared with this reference, and the experiment stops if any file is missing or any hash is different. This ensures that all five configurations did the same work.

Each configuration was measured with one warm-up run and five trials, and the average, median, minimum and maximum were recorded. The speedup of each configuration is the average time of the 1-thread configuration divided by its own average time, using the same baseline in every row, so the 1-thread row has a speedup of 1.00. It should be noted that with only 10 files, the 16-thread pool has more threads than tasks, so at most 10 of them can ever be busy at once.

&#91;Screenshot: source code of PartD\_Scalability.runOnce\]

&#91;Screenshot: Part D comparison table (threads, average, median, min, max, speedup)\]

# 5. Experimental Results

All times below are in milliseconds and come from the five measured trials of each experiment. The warm-up run is excluded. Every multithreaded run produced exactly the same line, word and character counts (Part B) and the same SHA-256 hashes (Parts C and D) as the sequential reference, so the timings compare identical work. The machine reported 12 available processors.

## 5.1 Part A vs Part B

The ten files contain 5,239,322 lines, 64,606,382 words and 734,003,196 characters in total.

| Metric | Sequential (Part A) | Multithreaded (Part B) |
| --- | --- | --- |
| Average Execution Time | 1437.218 ms | 242.353 ms |
| Median Execution Time | 1433.422 ms | 244.113 ms |
| Minimum Execution Time | 1423.157 ms | 233.860 ms |
| Maximum Execution Time | 1454.136 ms | 252.000 ms |
| Speedup | 1.00x | 5.93x |

Speedup was calculated as 1437.218 / 242.353 = 5.93.

&#91;Graph: execution time of the five trials, Part A vs Part B\]

## 5.2 Part C – SHA-256 Results

All ten hashes were identical in the sequential and multithreaded versions, and this was checked in every run, not only in the one printed.

| Metric | Sequential | Multithreaded |
| --- | --- | --- |
| Average Execution Time | 1723.944 ms | 290.608 ms |
| Median Execution Time | 1726.121 ms | 291.468 ms |
| Minimum Execution Time | 1713.003 ms | 285.827 ms |
| Maximum Execution Time | 1733.292 ms | 297.156 ms |
| Speedup | 1.00x | 5.93x |

Speedup was calculated as 1723.944 / 290.608 = 5.93.

&#91;Graph: execution time of the five trials, sequential vs multithreaded SHA-256\]

## 5.3 Part D – Scalability Results

The speedup of every row uses the 1-thread average (1718.749 ms) as its baseline. Efficiency is speedup divided by the number of threads.

| Threads | Avg Time (ms) | Median (ms) | Min (ms) | Max (ms) | Speedup | Efficiency |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 1718.749 | 1718.288 | 1715.443 | 1722.757 | 1.00x | 1.00 |
| 2 | 865.464 | 863.198 | 849.678 | 885.175 | 1.99x | 0.99 |
| 4 | 528.261 | 529.628 | 518.912 | 537.267 | 3.25x | 0.81 |
| 8 | 390.249 | 403.133 | 350.461 | 424.285 | 4.40x | 0.55 |
| 16 | 298.102 | 297.751 | 289.797 | 306.682 | 5.77x | 0.36 |

&#91;Graph: average execution time vs number of threads\]

&#91;Graph: measured speedup vs ideal (linear) speedup for 1, 2, 4, 8 and 16 threads\]

&#91;Table summarising speedup of all experiments: Part B 5.93x, Part C 5.93x, Part D best 5.77x\]

# 6. Performance Analysis and Discussion

This section interprets the results of Section 5. The explanations given for the gaps between measured and ideal speedup are the most likely causes based on the behaviour of the program and the hardware, but they were not isolated with separate experiments (for example with a profiler), so they should be read as informed interpretation rather than proven facts.

## 6.1 Part A and B Discussion

**Did execution time improve?** Yes. The average time dropped from 1437.218 ms in the sequential version to 242.353 ms in the multithreaded version. The trials do not overlap at all: the slowest multithreaded trial (252.000 ms) is far below the fastest sequential one (1423.157 ms), so the gain is not a measurement accident. The validation step also confirmed that both versions counted exactly 5,239,322 lines, 64,606,382 words and 734,003,196 characters.

**By how much?** The speedup is 1437.218 / 242.353 = 5.93, which means the multithreaded version finished the same work in roughly one sixth of the time.

**Is the improvement proportional to the number of threads?** No. Ten threads were used, so a proportional improvement would be a speedup of 10, while the measured value is 5.93. This corresponds to an efficiency of about 59 percent.

**Why or why not?** The ten files are almost the same size (about 73.4 million characters each), so the work is well balanced and load imbalance is unlikely to be the main cause. The more probable reasons are the following:

- The processor has only 6 physical cores, which appear as 12 logical processors through hyper-threading. Two logical processors on the same core share its execution units and do not give the performance of two independent cores, so 10 busy threads cannot behave like 10 separate cores. The measured speedup of 5.93 is very close to the number of physical cores (6), which strongly suggests that the physical cores were the main limit.
- All threads read from the same storage and memory system. After the warm-up the files are probably served from the operating system cache, but copying 734 MB through memory still competes for memory bandwidth.
- Processors usually lower their clock speed when many cores are active, so each thread runs a little slower than the single thread in Part A.
- Part of the multithreaded time is overhead that does not shrink with more threads: creating and starting ten threads, waiting for the slowest one, and reassembling the results. This is the idea behind Amdahl's Law, which says that the part of a program that cannot be parallelised limits the achievable speedup.

The warm-up runs also show how much the first execution differs from later ones: Part A needed 2116.599 ms in the warm-up compared with an average of 1437.218 ms in the trials. This is consistent with JIT compilation and file caching, and it supports the decision to exclude the warm-up from the statistics.

## 6.2 Part C Discussion

**Was the speedup similar to Part A and B?** Yes, it was almost identical. Part C reached 1723.944 / 290.608 = 5.93, the same value as in Part B (5.930 and 5.932 before rounding).

**Did multithreading provide greater benefit?** Not in terms of speedup. Both workloads gained about the same factor. The absolute times differ: SHA-256 is slower in both versions (1723.944 ms sequentially against 1437.218 ms for counting), because computing a hash costs more per byte than counting characters. Multithreading therefore saved more absolute time in Part C (about 1433 ms against about 1195 ms), but the relative gain is the same.

**Why do CPU-bound workloads behave differently from I/O-bound workloads?** In a CPU-bound task the processor is busy almost all the time, so additional cores can work on different files at the same time and the speedup is limited by the number of cores. In an I/O-bound task the processor spends much of its time waiting for the disk. Threads can then overlap that waiting, which helps a lot while the device has spare capacity, but once the disk is saturated extra threads gain little. On a mechanical or even a fast SSD the I/O-bound case can therefore be limited by the device rather than by the cores.

The interesting point of this experiment is that Part A did not show the behaviour expected from an I/O-bound task. Our experimental procedure included a warm-up run that loads the files into the operating system cache, so the measured trials read mostly from memory and not from disk. Counting lines, words and characters also requires decoding UTF-8 and examining every character, which is real CPU work. In this setup, Part A is therefore better described as a mixed workload that is close to CPU-bound, and this explains why its speedup matches that of the SHA-256 task. A cold-cache experiment, in which the files are not cached, would be needed to observe the typical I/O-bound pattern.

**Which workload achieved the highest speedup?** Part B and Part C are effectively tied at 5.93. The difference between them (about 0.002) is far smaller than the trial-to-trial variation, so no workload can be said to be better.

## 6.3 Part D Discussion

**How did performance change as threads were added?** The average time fell from 1718.749 ms with one thread to 865.464, 528.261, 390.249 and 298.102 ms with 2, 4, 8 and 16 threads. The speedup rose from 1.00 to 1.99, 3.25, 4.40 and 5.77, but the gain per added thread became smaller each time, and the efficiency dropped from 0.99 to 0.81, 0.55 and 0.36.

**Did more threads always improve performance?** In this experiment the time kept decreasing, but the improvement was not proportional and its value shrank. Going from 1 to 2 threads saved about 853 ms, while going from 8 to 16 threads saved only about 92 ms, even though the number of threads doubled in both cases.

**Which number of threads gave the best performance?** The lowest absolute time was obtained with 16 threads (298.102 ms). However, there are only 10 files and therefore 10 tasks, so at most 10 of the 16 threads can ever be busy. Two points support the view that about 10 threads is the practical optimum. First, the 16-thread pool is not faster than the 10 threads used in Part C (290.608 ms), although the two experiments use different mechanisms and were run separately, so the small difference of about 7 ms should not be over-interpreted. Second, the best efficiency was clearly obtained with 2 threads (0.99), which shows the trade-off between using resources well and finishing as early as possible.

**Why did the improvement not continue as threads increased?** The results follow the number of tasks per thread. With 10 equal tasks, a pool of p threads needs about ceil(10 / p) rounds of work, which gives an ideal speedup of 2.0 for 2 threads, 3.33 for 4 threads (three rounds), 5.0 for 8 threads (two rounds) and 10 for 16 threads (one round). The measured values of 1.99, 3.25 and 4.40 are close to these limits for 2, 4 and 8 threads. The 16-thread case is different: the ideal value is 10, yet only 5.77 was measured, so the limit in this case comes from the hardware (the 6 physical cores (12 logical processors) and the shared memory system) and not from the task distribution. In addition, the 8-thread configuration was the least stable, with trial times from 350.461 to 424.285 ms, whereas the single-thread trials varied by only 7 ms. This suggests that scheduling and resource contention become more noticeable as more threads compete.

## 6.4 CPU-bound vs I/O-bound

A CPU-bound workload is limited by how fast the processor can execute instructions, so its performance scales with the number of available cores until the cores run out. SHA-256 is a clear example, because each byte must go through the same fixed sequence of arithmetic operations. An I/O-bound workload is limited by how fast data can be fetched from storage, so extra threads help mainly by overlapping waiting time, and the benefit ends when the storage device is saturated.

In our experiments the two workloads gave the same speedup of 5.93, but for a reason that depends on the test conditions: the file cache removed most of the waiting time from Part A and turned it into mostly processor work. The conclusion is therefore not that I/O-bound and CPU-bound tasks behave the same in general, but that a cached dataset behaves like a CPU-bound one. Multithreading was useful in both cases because the work could be split cleanly into independent files, with no shared data between threads except the final result collection.

# 7. Conclusion

The experiments show that multithreading clearly improved the performance of file processing on the test machine. When one thread per file was used, the average time for counting lines, words and characters fell from 1437.218 ms to 242.353 ms, and the average time for computing SHA-256 hashes fell from 1723.944 ms to 290.608 ms. Both cases give a speedup of 5.93. The multithreaded programs produced exactly the same counts and the same hashes as the sequential ones in every run, so the improvement did not come at the cost of correctness.

The speedup was well below the ten threads that were used, with an efficiency of about 59 percent. It was, however, very close to the six physical cores of the processor. This suggests that the number of physical cores, together with the shared memory system, set the practical limit, and not the number of threads that were created.

The scalability experiment supports this. Moving from 1 to 2 threads almost doubled the speed (1.99), but each further increase gave a smaller gain: 3.25 with 4 threads, 4.40 with 8 threads and 5.77 with 16 threads. Efficiency dropped from 0.99 to 0.36 over the same range. Part of this is explained by the workload itself, because ten files are only ten tasks, and a pool larger than ten threads cannot keep the extra threads busy. According to the measurements, the lowest time was obtained with 16 threads (298.102 ms), but the result with one thread per file in Part C (290.608 ms) was just as good. Therefore, a number of threads between the number of physical cores (six) and the number of files (ten) is a reasonable choice for this machine and this dataset, while 2 threads gave the most efficient use of the processor.

Regarding the difference between CPU-bound and I/O-bound work, the two workloads gave the same speedup in this study. The reason is that the warm-up run loaded the files into the operating system cache, so the counting task was no longer limited by the disk and behaved much like the hashing task. This means that the result describes a cached dataset on an SSD and should not be generalised to a cold start or to a slower storage device, where an I/O-bound task would be expected to scale differently.

The main lessons from the work are practical ones. A fair comparison needs the same dataset and the same procedure for every experiment, a warm-up run before measuring, and several trials instead of a single measurement. Results from parallel code must be validated against a trusted sequential result. Finally, the number of threads should be chosen according to the number of cores and the amount of independent work available, since more threads do not automatically mean more speed. Several limitations should be kept in mind: all tests were carried out on one machine, the dataset contained only ten files of similar size, and the effect of a cold cache was not measured. Future work could test a cold cache, a larger number of smaller files, and the division of a single large file between several threads.

# 8. References

&#91;1\] H. Sutter, "The free lunch is over: A fundamental turn toward concurrency in software," *Dr. Dobb's Journal*, vol. 30, no. 3, pp. 202–210, Mar. 2005.

&#91;2\] A. Silberschatz, P. B. Galvin, and G. Gagne, *Operating System Concepts*, 10th ed. Hoboken, NJ, USA: Wiley, 2018.

&#91;3\] B. Goetz, T. Peierls, J. Bloch, J. Bowbeer, D. Holmes, and D. Lea, *Java Concurrency in Practice*. Upper Saddle River, NJ, USA: Addison-Wesley, 2006.

&#91;4\] G. M. Amdahl, "Validity of the single processor approach to achieving large scale computing capabilities," in *Proc. AFIPS Spring Joint Computer Conf.*, Atlantic City, NJ, USA, 1967, pp. 483–485.

&#91;5\] J. L. Hennessy and D. A. Patterson, *Computer Architecture: A Quantitative Approach*, 6th ed. Cambridge, MA, USA: Morgan Kaufmann, 2019.

&#91;6\] National Institute of Standards and Technology, "Secure Hash Standard (SHS)," FIPS PUB 180-4, Aug. 2015. doi: 10.6028/NIST.FIPS.180-4.

&#91;7\] Oracle, "Java Platform, Standard Edition API Specification: java.lang.Thread, java.util.concurrent.ExecutorService, java.security.MessageDigest." \[Online\]. Available: https://docs.oracle.com/en/java/javase/ (accessed Dec. 2026).

&#91;8\] S. He, J. Zhu, P. He, and M. R. Lyu, "Loghub: A large collection of system log datasets towards automated log analytics," arXiv:2008.06448, 2020.

# 9. Appendix

## A. Source Code

The complete source code is delivered with this report as a NetBeans project in the package `com.mycompany.fileprocessingbenchmark`. The classes are:

| File | Purpose |
| --- | --- |
| FileProcessingBenchmark.java | Entry point; checks the dataset (exactly 10 files) and shows the menu |
| PartA\_Sequential.java | Part A: sequential counting of lines, words and characters |
| PartB\_Multithreaded.java | Part B: one thread per file, join, validation against Part A |
| PartC\_SHA256.java | Part C: sequential and multithreaded SHA-256 hashing |
| PartD\_Scalability.java | Part D: fixed thread pools of 1, 2, 4, 8 and 16 threads |
| FileStatistics.java | Counting logic shared by Parts A and B |
| ProcessingResult.java | Stores times, totals, hashes and speedup of one run |
| BenchmarkRunner.java | One warm-up run followed by five measured trials |
| BenchmarkSummary.java | Average, median, minimum, maximum, speedup and report printing |

## B. README and Running Instructions

**Requirements.** JDK 17 or later (the program uses `HexFormat`, which was added in Java 17). The experiments in this report were run with OpenJDK 25.0.1.

**Dataset.** Place exactly 10 text files in a folder named `dataset` in the working directory, or pass another folder as the first program argument. The program stops with an error message if the folder does not contain exactly 10 regular files.

**Running in NetBeans.** Open the project, put the `dataset` folder in the project directory (or set the folder path under Project Properties, Run, Arguments), and run the main class `FileProcessingBenchmark`.

**Running from the command line.**

`javac -d out *.java`

`java -cp out com.mycompany.fileprocessingbenchmark.FileProcessingBenchmark dataset`

**Menu.** After the start the program prints a menu: 1 runs Part A, 2 runs Part B (Part A is run first if its baseline is not available), 3 runs Part C, 4 runs Part D, 5 runs all experiments and 0 exits. Each experiment performs one warm-up run and five measured trials. For comparable results, other heavy programs should be closed while the experiments run.

## C. Raw Measurements

All values are execution times in milliseconds. The warm-up run is not used in the statistics.

| Experiment | Warm-up | Trial 1 | Trial 2 | Trial 3 | Trial 4 | Trial 5 | Average |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Part A – Sequential | 2116.599 | 1454.136 | 1424.256 | 1423.157 | 1433.422 | 1451.122 | 1437.218 |
| Part B – Multithreaded (10 threads) | 250.614 | 234.306 | 252.000 | 233.860 | 244.113 | 247.485 | 242.353 |
| Part C – SHA-256 Sequential | 1881.915 | 1733.292 | 1727.530 | 1719.773 | 1726.121 | 1713.003 | 1723.944 |
| Part C – SHA-256 Multithreaded (10 threads) | 286.548 | 285.827 | 286.066 | 291.468 | 297.156 | 292.524 | 290.608 |
| Part D – 1 thread | 1717.292 | 1718.288 | 1721.234 | 1722.757 | 1715.443 | 1716.026 | 1718.749 |
| Part D – 2 threads | 870.064 | 863.198 | 874.122 | 855.149 | 885.175 | 849.678 | 865.464 |
| Part D – 4 threads | 523.246 | 537.267 | 518.912 | 520.705 | 529.628 | 534.792 | 528.261 |
| Part D – 8 threads | 343.997 | 366.171 | 407.194 | 403.133 | 424.285 | 350.461 | 390.249 |
| Part D – 16 threads | 288.742 | 289.797 | 297.751 | 297.034 | 299.245 | 306.682 | 298.102 |

## D. Additional Screenshots

&#91;Screenshot: full console output of Part C with the SHA-256 hashes of all ten files\]

&#91;Screenshot: dataset folder showing the ten files and their sizes\]

&#91;Screenshot: system information (CPU, cores, RAM)\]
