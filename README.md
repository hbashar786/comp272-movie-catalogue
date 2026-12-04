# COMP 272/400C Team Project, Application B: Movie Catalogue Search Backend

**Team:** Brendan Gallagher · Hamza Bashar

| | Design | Source |
|---|---|---|
| **Solution 1** | `HashMap` by ID + `ArrayList` kept sorted by (year, ID) | Team code (binary search, shifting, `loadAll`, `topRated`) around `java.util` |
| **Solution 2** | `HashMap` by ID + `TreeMap` (Red-Black tree) by (year, ID) | Team adapter around `java.util.TreeMap` |

Both use a binary heap of size k (`java.util.PriorityQueue`) for `topRated`. The report is
`docs/Movie Catalogue Final Report.pdf`.

## Repository layout

```
src/main/java/movies/          MovieCatalogue, Movie, DatasetReader, Solution1, Solution2, Demo
src/main/java/movies/bench/    Benchmark.java (benchmark harness)
src/test/java/movies/          JUnit tests: MovieCatalogueTest (shared), Solution1Test, Solution2Test
results/                       Raw benchmark results: raw_timing.csv, counters.csv
docs/                          Movie Catalogue Final Report.pdf, proposal, BenchmarkResults/
                               (workbook, results PDF, Brendan's Stage 4 report)
data/                          MovieLens CSV files (not included)
```

## 1. Get the dataset

The dataset is not included: its license does not allow redistribution.

1. Download **ml-latest-small.zip** and **ml-32m.zip** from https://grouplens.org/datasets/movielens/
2. Unzip them. Put `movies.csv` and `ratings.csv` of **ml-latest-small** directly in `data/`
   (used by the tests), and those of **ml-32m** in `data/ml-32m/` (used by the benchmark and the demo).

```
data/movies.csv           data/ratings.csv           (ml-latest-small)
data/ml-32m/movies.csv    data/ml-32m/ratings.csv    (ml-32m)
```

## 2. Run the tests

Java 17 or later and Maven. From the project folder:

```
mvn test
```

49 tests run (23 shared tests on each solution + 3 for Solution 1) and all pass. The dataset tests need
ml-latest-small in `data/`.

## 3. Run the demo

```
mvn -q compile
java -Xmx4g -cp target/classes movies.Demo data/ml-32m
```

The demo loads ml-32m into both solutions (about 10 s), then runs each command on both and prints the
answers and the time of each:

```
1 getById   2 moviesInYears   3 topRated   4 addRating   5 insertMovie   0 quit
```

Example: `3`, then `1990`, `1999`, `10`, `50` shows the 10 best-rated movies of the 1990s with at least
50 ratings.

## 4. Reproduce every table and plot

All tables and plots of the report come from two raw CSV files and one Excel workbook.

**Step 1: run the benchmark** (a few minutes):

1. Set `COUNTERS = false` in `Solution1.java`, then:
   ```
   mvn -q compile && java -Xmx4g -cp target/classes movies.bench.Benchmark timing data/ml-32m results
   ```
   This writes `results/raw_timing.csv`: one line per measured run (5 warm-up + 7 measured runs per data point).
2. Set `COUNTERS = true` in `Solution1.java`, then:
   ```
   mvn -q compile && java -Xmx4g -cp target/classes movies.bench.Benchmark counters data/ml-32m results
   ```
   This writes `results/counters.csv`.

Add `quick` at the end of either command for a short test run (fewer runs and ratings).

**Step 2: update the workbook** `docs/BenchmarkResults/Benchmark-Results.xlsx`:

1. Paste the rows of `raw_timing.csv` (without the header) into the sheet **Raw Timings** from cell A2.
2. Paste the rows of `counters.csv` (without the header) into the sheet **Counters** from cell A2.
3. Enter the machine details in **Machine & Results**.

Everything else is formulas and updates by itself. The benchmark always runs the experiments in
the same order, so every row lands in the same place:

| In the report | In the workbook |
|---|---|
| Sections 7.1–7.3 (medians, min, max, avg results per query) | sheet **Summary** |
| Shifts per insert (Section 7.1) | sheet **Counters** |
| Requirements check B-N1 to B-N6 (Section 9.1) | sheet **Machine & Results** |
| B-N7 estimate (Section 9.1) | 78 ns + 0.081 ns × shifts, from the Year_Ascending and Year_Descending rows of **Summary** and **Counters** |
| Figures 3–4 and A1–A4 (Figures 1–2 are diagrams) | sheet **Charts** (data in **Chart Data**) |

To export the plots as a PDF: select the sheets **Machine & Results** and **Charts**, then
**File → Print → Active Sheets → Save as PDF**. That is `docs/BenchmarkResults/Benchmark-Results.pdf`.

`docs/BenchmarkResults/Benchmark-Report.pdf` is Brendan's separate Stage 4 benchmark run (3 warm-up and
5 measured runs, mean, before `topRated` was made the same in both solutions). Following the
instructor's feedback, the final report uses only the run in `results/`.

## Machine used for the report

Apple M3 Pro, 18 GB RAM, macOS 27.0.1, OpenJDK 25.0.4.1 LTS (Eclipse Temurin), `-Xmx4g`.

## References

Dataset: F. M. Harper and J. A. Konstan, "The MovieLens Datasets: History and Context,"
ACM TiiS 5(4), 2015. Library classes: OpenJDK `java.util` (HashMap, ArrayList, TreeMap, PriorityQueue).
