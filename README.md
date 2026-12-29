# Final Task — Patient Queue Sorting & Searching Benchmark

**Universitas Muhammadiyah Malang** · Algorithms and Programming Final Assignment  
**Author:** Revyan Aldy Wilaga (202510370110103, Informatics Class E)  
**Main package:** `finaltask`

This repository benchmarks sorting and searching algorithms on a **Patient Queue** case study. Queue numbers are `int[]` values in the range **1–10,000**, with duplicates allowed. A deterministic base array of 10,000 values is generated with `new Random(42)` and sliced into prefixes of **100, 1,000, 5,000, and 10,000** elements.

- **Sorting:** Bubble Sort (with early exit when a pass makes no swaps) and Selection Sort, evaluated on **Random**, **Ascending**, and **Descending** input.
- **Searching:** Fibonacci Search and Interpolation Search on ascending-sorted input, evaluated for **First**, **Middle**, **Last**, and **Not Found** targets.
- **Output:** `out/benchmark_patient_queue.csv` and charts in `out/charts/`.

## Repository Layout

```text
.
├── Makefile
├── README.md
├── requirements.txt            # Python dependencies for the local venv
├── scripts/
│   └── plot_benchmarks.py          # pandas + matplotlib chart pipeline
└── src/finaltask/
    ├── Main.java                   # entry point (default: Patient Queue)
    ├── benchmark/BenchmarkRunner.java
    ├── core/{SortResult,SearchResult}.java
    ├── generator/{CaseStudy,DataGenerator}.java
    ├── sorting/{SortAlgorithm,BubbleSort,SelectionSort}.java
    └── searching/{SearchAlgorithm,FibonacciSearch,InterpolationSearch}.java
```

`out/` holds compiled `.class` files, `benchmark_patient_queue.csv`, and `charts/`. It is ignored via `.gitignore`, so regenerate it with `make run` and the plotting script after cloning or running `make clean`.

## Prerequisites

- **JDK 16 or newer** (the result models use Java `records`) and `javac`
- **GNU `make`** (for the Makefile workflow)
- **Optional:** Python 3 for chart generation; pinned dependencies (`pandas`, `matplotlib`, and their transitive packages) are listed in `requirements.txt` and installed in a local virtual environment `.venv` inside the repository (gitignored):

```sh
python3 -m venv .venv
.venv/bin/python -m pip install -r requirements.txt
```

On Windows with PowerShell:

```powershell
py -3 -m venv .venv
.venv\Scripts\python -m pip install -r requirements.txt
```

## Build & Run

From the repository root:

```sh
make help     # list available targets
make build    # compile src/ into out/
make run      # build, then run finaltask.Main (Patient Queue benchmark)
make clean    # remove out/
```

`make run` writes `out/benchmark_patient_queue.csv` and prints a small sample comparison to stdout. `make rebuild` combines `clean` and `build`. The case study defaults to code `3` (Patient Queue); you can also pass it explicitly:

```sh
java -cp out finaltask.Main 3
```

### Manual build without Make (no `/tmp` dependency)

These commands compile and write everything inside the repository's `out/` directory:

```sh
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out finaltask.Main 3
```

On Windows with PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java -cp out finaltask.Main 3
```

## Experiment Scenarios & Recorded Metrics

Every trial uses `System.nanoTime()` wrapping **only the algorithm call** (no I/O inside the timed region). Sorting trials receive a fresh `Arrays.copyOf(...)` before each of the **5 runs** so every iteration starts from the same input; searching reads an unchanged ascending array. `BenchmarkRunner` averages elapsed time, comparisons, and swaps over those 5 runs.

| Dimension | Scenarios |
| --- | --- |
| Input sizes `n` | 100, 1,000, 5,000, 10,000 (prefixes of the `Random(42)` base array) |
| Sorting | Bubble Sort, Selection Sort × Random, Ascending, Descending (24 rows) |
| Searching | Fibonacci Search, Interpolation Search × Awal (First), Tengah (Middle), Akhir (Last), Tidak Ditemukan (Not Found, target `10001`) on ascending-sorted data (32 rows) |

CSV header:

```text
category,case_study,algorithm,condition_or_pos,size,avg_time_ns,avg_comparisons,avg_swaps,target,found_index,sorted_valid
```

| Column | Meaning |
| --- | --- |
| `category` | `sort` or `search` |
| `case_study` | `Patient Queue` |
| `algorithm` | Algorithm name |
| `condition_or_pos` | `Random` / `Ascending` / `Descending` for sorting; `Awal` / `Tengah` / `Akhir` / `Tidak Ditemukan` for searching |
| `size` | Array length `n` |
| `avg_time_ns` | Mean execution time in nanoseconds over 5 runs |
| `avg_comparisons` | Mean number of comparisons |
| `avg_swaps` | Mean number of swaps (sort rows only; blank for search rows) |
| `target` | Searched value (search rows only; blank for sort rows) |
| `found_index` | 0-based index of the found target, or `-1` when absent (search rows only) |
| `sorted_valid` | `true` if the sorted output is non-decreasing (sort rows only) |

## Chart Generation Workflow

After `make run` has produced `out/benchmark_patient_queue.csv`, generate the charts from the repository root using the local virtual environment:

```sh
.venv/bin/python scripts/plot_benchmarks.py
```

Or pass the CSV path explicitly:

```sh
.venv/bin/python scripts/plot_benchmarks.py out/benchmark_patient_queue.csv
```

On Windows with PowerShell: `.venv\Scripts\python scripts\plot_benchmarks.py`.

The script loads the CSV with `pandas`, filters sorting by `Random` and searching by `Tengah`, prints pivot tables, and writes four PNGs to `out/charts/`:

- `01_sort_time_random.png` — average sort time (ns) vs. `n`
- `02_sort_comparisons_random.png` — average sort comparisons vs. `n`
- `03_search_time_tengah.png` — average search time (ns) vs. `n`
- `04_search_comparisons_tengah.png` — average search comparisons vs. `n`

Because `out/` is gitignored, run the Java benchmark first whenever you need fresh CSV data or charts.

## Technical Notes

- **Swap differences in sorting:** Bubble Sort swaps adjacent out-of-order elements for every inversion, so its swap count scales with input disorder (zero on Ascending thanks to early exit after one pass, high on Random and Descending). Selection Sort performs at most one swap per outer pass (`n - 1` total), independent of input order, while keeping `n(n-1)/2` comparisons across all conditions; duplicates are not swapped when equal.
- **0-comparison boundary guard for Not Found in Interpolation Search:** the main loop requires `target >= sortedData[low] && target <= sortedData[high]` before probing. For target `10001` (above the maximum `10000`), the loop never runs, returning `found_index = -1` with `0` comparisons. This is an intentional out-of-range guard, not a missing measurement.
- **JIT/OS warmup jitter at nanosecond scale:** fast searches and small arrays can complete in hundreds of nanoseconds, where JIT compilation, CPU cache state, frequency scaling, and OS scheduling cause noticeable variance. The 5-run average smooths part of this noise; for algorithmic comparisons, prefer comparison counts over tiny absolute timings.
