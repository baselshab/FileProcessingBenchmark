cd C:\Users\basel\Documents\NetBeansProjects\FileProcessingBenchmark; "JAVA_HOME=C:\\Program Files\\Apache NetBeans\\jdk" cmd /c "\"C:\\Program Files\\Apache NetBeans\\java\\maven\\bin\\mvn.cmd\" -Dexec.vmArgs= \"-Dexec.args=${exec.vmArgs} -classpath %classpath ${exec.mainClass} ${exec.appArgs}\" \"-Dexec.executable=C:\\Program Files\\Apache NetBeans\\jdk\\bin\\java.exe\" -Dexec.mainClass=com.mycompany.fileprocessingbenchmark.FileProcessingBenchmark -Dexec.classpathScope=runtime -Dexec.appArgs= \"-Dmaven.ext.class.path=C:\\Program Files\\Apache NetBeans\\java\\maven-nblib\\netbeans-eventspy.jar\" --no-transfer-progress process-classes org.codehaus.mojo:exec-maven-plugin:3.5.1:exec"
WARNING: A terminally deprecated method in sun.misc.Unsafe has been called
WARNING: sun.misc.Unsafe::staticFieldBase has been called by com.google.inject.internal.aop.HiddenClassDefiner (file:/C:/Program%20Files/Apache%20NetBeans/java/maven/lib/guice-5.1.0-classes.jar)
WARNING: Please consider reporting this to the maintainers of class com.google.inject.internal.aop.HiddenClassDefiner
WARNING: sun.misc.Unsafe::staticFieldBase will be removed in a future release
Scanning for projects...

---------------< com.mycompany:FileProcessingBenchmark >----------------
Building FileProcessingBenchmark 1.0-SNAPSHOT
  from pom.xml
--------------------------------[ jar ]---------------------------------

--- resources:3.3.1:resources (default-resources) @ FileProcessingBenchmark ---
skip non existing resourceDirectory C:\Users\basel\Documents\NetBeansProjects\FileProcessingBenchmark\src\main\resources

--- compiler:3.13.0:compile (default-compile) @ FileProcessingBenchmark ---
Nothing to compile - all classes are up to date.

--- exec:3.5.1:exec (default-cli) @ FileProcessingBenchmark ---
Program Started!
Performance Analysis of Multithreaded File Processing
Dataset: C:\Users\basel\Documents\NetBeansProjects\FileProcessingBenchmark\dataset (10 files)
Procedure per experiment: 1 warm-up run (excluded) + 5 measured trials.
Note: the operating system caches recently read files in memory, so disk reads
      after the first pass are faster. The warm-up run fills this cache, which
      keeps the measured trials comparable (but I/O is then mostly memory-bound).

==================== MENU ====================
1. Run Part A - Sequential Processing
2. Run Part B - Multithreaded Processing
3. Run Part C - SHA-256 Comparison
4. Run Part D - Scalability Experiment
5. Run All Experiments
0. Exit
Select an option: 5

=== PART A: SEQUENTIAL FILE PROCESSING (1 thread) ===
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...

  Per-file statistics and totals:
  File Name                         Lines          Words       Characters
  -----------------------------------------------------------------------
  file.txt                        521,072      6,540,802       73,400,415
  file10.txt                      518,097      6,624,211       73,400,254
  file2.txt                       521,694      6,493,888       73,400,323
  file3.txt                       519,512      6,527,765       73,400,330
  file4.txt                       556,748      6,735,461       73,400,289
  file5.txt                       516,384      5,908,161       73,400,367
  file6.txt                       516,208      6,537,417       73,400,239
  file7.txt                       521,054      6,438,911       73,400,404
  file8.txt                       527,977      6,477,432       73,400,214
  file9.txt                       520,576      6,322,334       73,400,361
  -----------------------------------------------------------------------
  TOTAL                         5,239,322     64,606,382      734,003,196

  >> Part A - Sequential

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:08:35.556 | End: 12:08:37.997 | Execution time: 2441.657 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:08:38.017   12:08:39.580             1563.283
    2        12:08:39.581   12:08:40.990             1410.225
    3        12:08:40.991   12:08:42.395             1404.443
    4        12:08:42.395   12:08:43.823             1427.770
    5        12:08:43.824   12:08:45.248             1425.291

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :   1446.202 ms
    Median  Execution Time :   1425.291 ms
    Minimum Execution Time :   1404.443 ms
    Maximum Execution Time :   1563.283 ms

  Speedup (baseline) : 1.00
Available Processors: 12

=== PART B: MULTITHREADED FILE PROCESSING (10 threads, 1 per file) ===
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...

  Per-file statistics and totals:
  File Name                         Lines          Words       Characters
  -----------------------------------------------------------------------
  file.txt                        521,072      6,540,802       73,400,415
  file10.txt                      518,097      6,624,211       73,400,254
  file2.txt                       521,694      6,493,888       73,400,323
  file3.txt                       519,512      6,527,765       73,400,330
  file4.txt                       556,748      6,735,461       73,400,289
  file5.txt                       516,384      5,908,161       73,400,367
  file6.txt                       516,208      6,537,417       73,400,239
  file7.txt                       521,054      6,438,911       73,400,404
  file8.txt                       527,977      6,477,432       73,400,214
  file9.txt                       520,576      6,322,334       73,400,361
  -----------------------------------------------------------------------
  TOTAL                         5,239,322     64,606,382      734,003,196

  >> Part B - Multithreaded

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:08:45.276 | End: 12:08:45.535 | Execution time: 260.061 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:08:45.536   12:08:45.771              235.055
    2        12:08:45.771   12:08:46.021              250.219
    3        12:08:46.022   12:08:46.259              237.566
    4        12:08:46.259   12:08:46.501              242.061
    5        12:08:46.501   12:08:46.745              244.374

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :    241.855 ms
    Median  Execution Time :    242.061 ms
    Minimum Execution Time :    235.055 ms
    Maximum Execution Time :    250.219 ms

  Validation: Part A and Part B totals are IDENTICAL.
  Speedup = Part A avg / Part B avg = 1446.202 / 241.855 = 5.98

=== PART C: CPU-BOUND PROCESSING (SHA-256) ===
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...

  SHA-256 hashes per file:
  File: file.txt
    Sequential    : f9e58f5a18d4861369b93c315ff87998f798dcb0986b317b79ee738c1601c7c6
    Multithreaded : f9e58f5a18d4861369b93c315ff87998f798dcb0986b317b79ee738c1601c7c6
    Match         : YES
  File: file10.txt
    Sequential    : 012812497db594264a4a3ba5b65c93dcb0750c66a3ca74588eedf990cb4075db
    Multithreaded : 012812497db594264a4a3ba5b65c93dcb0750c66a3ca74588eedf990cb4075db
    Match         : YES
  File: file2.txt
    Sequential    : ae49318853ee89c1ad92d8db272fd3b24bb492831b9d1b09681c66ddcaaeb84e
    Multithreaded : ae49318853ee89c1ad92d8db272fd3b24bb492831b9d1b09681c66ddcaaeb84e
    Match         : YES
  File: file3.txt
    Sequential    : 183400ee29596e1a609a8fd6b83819f28b43a5007b027c2c16bd84c4af7cbf14
    Multithreaded : 183400ee29596e1a609a8fd6b83819f28b43a5007b027c2c16bd84c4af7cbf14
    Match         : YES
  File: file4.txt
    Sequential    : 83f08f99569ebca2e01ee13eb4094aabe7ac2ca9b04d9be011a2ff81d9f3dee7
    Multithreaded : 83f08f99569ebca2e01ee13eb4094aabe7ac2ca9b04d9be011a2ff81d9f3dee7
    Match         : YES
  File: file5.txt
    Sequential    : 330bcfcca80ceda49905347893ed13ab83922b07a28a02700ec02746cc214e1b
    Multithreaded : 330bcfcca80ceda49905347893ed13ab83922b07a28a02700ec02746cc214e1b
    Match         : YES
  File: file6.txt
    Sequential    : 54a6d79b6154f6f1dc3acddb97a5dfa206cd173b6a58a6355e1169c414f41178
    Multithreaded : 54a6d79b6154f6f1dc3acddb97a5dfa206cd173b6a58a6355e1169c414f41178
    Match         : YES
  File: file7.txt
    Sequential    : e8738d1328fb9d09118c58f9618fcfc907c6df25295e5726d7454ac501bc947c
    Multithreaded : e8738d1328fb9d09118c58f9618fcfc907c6df25295e5726d7454ac501bc947c
    Match         : YES
  File: file8.txt
    Sequential    : 5026bdf1ee7e9013f8a57617dbdaa6a18da34da216973dc80128b6bedb78bea3
    Multithreaded : 5026bdf1ee7e9013f8a57617dbdaa6a18da34da216973dc80128b6bedb78bea3
    Match         : YES
  File: file9.txt
    Sequential    : 82eabde4d3c3ba075828413ccdde7a7bf78e717a688d9fba7f904af6e655c58b
    Multithreaded : 82eabde4d3c3ba075828413ccdde7a7bf78e717a688d9fba7f904af6e655c58b
    Match         : YES

  >> Part C(A) - SHA-256 Sequential

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:08:46.750 | End: 12:08:48.591 | Execution time: 1841.224 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:08:48.592   12:08:50.298             1705.848
    2        12:08:50.298   12:08:52.007             1709.117
    3        12:08:52.007   12:08:53.728             1720.420
    4        12:08:53.728   12:08:55.432             1704.456
    5        12:08:55.432   12:08:57.149             1717.391

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :   1711.446 ms
    Median  Execution Time :   1709.117 ms
    Minimum Execution Time :   1704.456 ms
    Maximum Execution Time :   1720.420 ms

  >> Part C(B) - SHA-256 Multithreaded (1 thread per file)

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:08:57.150 | End: 12:08:57.436 | Execution time: 285.437 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:08:57.436   12:08:57.720              283.901
    2        12:08:57.720   12:08:58.002              282.006
    3        12:08:58.003   12:08:58.298              295.605
    4        12:08:58.298   12:08:58.597              298.235
    5        12:08:58.597   12:08:58.896              299.697

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :    291.889 ms
    Median  Execution Time :    295.605 ms
    Minimum Execution Time :    282.006 ms
    Maximum Execution Time :    299.697 ms

  Validation: all 10 hashes are IDENTICAL in sequential and multithreaded runs (checked in every run).
  Speedup = Sequential avg / Multithreaded avg = 1711.446 / 291.889 = 5.86

=== PART D: SCALABILITY EXPERIMENT (ExecutorService, fixed thread pool) ===

--- Configuration: 1 thread(s) ---
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...

  >> Part D - 1 thread(s)

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:09:00.603 | End: 12:09:02.321 | Execution time: 1716.971 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:09:02.321   12:09:04.063             1742.092
    2        12:09:04.063   12:09:05.773             1710.293
    3        12:09:05.773   12:09:07.484             1711.322
    4        12:09:07.484   12:09:09.191             1706.834
    5        12:09:09.191   12:09:10.895             1703.940

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :   1714.896 ms
    Median  Execution Time :   1710.293 ms
    Minimum Execution Time :   1703.940 ms
    Maximum Execution Time :   1742.092 ms

--- Configuration: 2 thread(s) ---
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...

  >> Part D - 2 thread(s)

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:09:10.897 | End: 12:09:11.740 | Execution time: 842.380 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:09:11.740   12:09:12.618              877.376
    2        12:09:12.618   12:09:13.474              856.742
    3        12:09:13.475   12:09:14.344              868.944
    4        12:09:14.344   12:09:15.209              865.348
    5        12:09:15.209   12:09:16.060              851.070

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :    863.896 ms
    Median  Execution Time :    865.348 ms
    Minimum Execution Time :    851.070 ms
    Maximum Execution Time :    877.376 ms

--- Configuration: 4 thread(s) ---
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...

  >> Part D - 4 thread(s)

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:09:16.062 | End: 12:09:16.592 | Execution time: 529.774 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:09:16.592   12:09:17.101              508.835
    2        12:09:17.101   12:09:17.609              507.962
    3        12:09:17.610   12:09:18.129              518.867
    4        12:09:18.129   12:09:18.653              525.255
    5        12:09:18.653   12:09:19.166              512.281

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :    514.640 ms
    Median  Execution Time :    512.281 ms
    Minimum Execution Time :    507.962 ms
    Maximum Execution Time :    525.255 ms

--- Configuration: 8 thread(s) ---
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...

  >> Part D - 8 thread(s)

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:09:19.168 | End: 12:09:19.538 | Execution time: 369.610 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:09:19.538   12:09:19.956              418.439
    2        12:09:19.957   12:09:20.367              410.586
    3        12:09:20.367   12:09:20.777              410.308
    4        12:09:20.778   12:09:21.169              391.260
    5        12:09:21.169   12:09:21.541              372.128

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :    400.544 ms
    Median  Execution Time :    410.308 ms
    Minimum Execution Time :    372.128 ms
    Maximum Execution Time :    418.439 ms

--- Configuration: 16 thread(s) ---
  Running warm-up run (excluded from measurements)...
  Running measured trial 1/5...
  Running measured trial 2/5...
  Running measured trial 3/5...
  Running measured trial 4/5...
  Running measured trial 5/5...

  >> Part D - 16 thread(s)

  [WARM-UP RUN - EXCLUDED FROM MEASUREMENTS]
    Start: 12:09:21.542 | End: 12:09:21.843 | Execution time: 299.948 ms

  [MEASURED TRIALS]
    Trial    Start time     End time           Execution (ms)
    ----------------------------------------------------------
    1        12:09:21.843   12:09:22.144              301.796
    2        12:09:22.144   12:09:22.454              309.210
    3        12:09:22.454   12:09:22.764              310.512
    4        12:09:22.764   12:09:23.066              301.037
    5        12:09:23.066   12:09:23.350              283.964

  [STATISTICS - 5 measured trials, warm-up excluded]
    Average Execution Time :    301.304 ms
    Median  Execution Time :    301.796 ms
    Minimum Execution Time :    283.964 ms
    Maximum Execution Time :    310.512 ms

  COMPARISON TABLE (10 files processed in every configuration; warm-up excluded; times in ms over 5 trials)
  Number of Threads      Avg Time       Median          Min          Max    Speedup
  ----------------------------------------------------------------------------------
  1                      1714.896     1710.293     1703.940     1742.092       1.00
  2                       863.896      865.348      851.070      877.376       1.99
  4                       514.640      512.281      507.962      525.255       3.33
  8                       400.544      410.308      372.128      418.439       4.28
  16                      301.304      301.796      283.964      310.512       5.69

  Speedup = (1-thread average 1714.896 ms) / (average of that configuration).
  Note: with 10 files, a pool larger than 10 threads cannot use the extra threads (only 10 tasks exist).

==================== MENU ====================
1. Run Part A - Sequential Processing
2. Run Part B - Multithreaded Processing
3. Run Part C - SHA-256 Comparison
4. Run Part D - Scalability Experiment
5. Run All Experiments
0. Exit
Select an option: 