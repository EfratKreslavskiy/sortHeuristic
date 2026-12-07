# Sorting Heuristic Specification

Each public full-array sorting method in the seven project sort classes returns
`SortSelected` and sorts the supplied array in place. `SortingHeuristic` follows
the same return convention. Range-based sorting overloads return the same enum.
`QuickSort.partition` returns its partition index, and `MergeSort.mergeHalves` is a
merge helper rather than a full sorting method.

## Shared Rules

- Comparable object arrays of length 3 use Selection Sort. Arrays of length 4–15
  use Insertion Sort, except reversed endpoint pairs of length 4–10 use Selection
  Sort.
- The profiler reads 16 evenly spaced values. Its stride is
  `max(1, length >>> 4)`, and its final sample is the last array element.
- `FLAG_SORTED` means the sampled values are nondecreasing. `FLAG_REVERSED` means
  they are nonincreasing. `FLAG_ALL_EQUAL` means all sampled values compare equal.
  `FLAG_HEAVY_DUPES` means no more than half of sampled values are distinct.
- `FLAG_FEW_RUNS` is 1–3 adjacent inversions among the 15 sampled pairs.
  `FLAG_RANDOM` is 5–11 adjacent inversions and is not heavy-duplicate. Algorithms
  requiring unique data additionally require no repeated sample values.
- Sampling is a heuristic, not a proof of the complete array's order. Every
  dispatched implementation must produce the same ordering as `Arrays.sort`.

## Integer Arrays

For `int[]` and `Integer[]`:

- Primitive `int[]` arrays shorter than 32 use `Arrays.sort`. `Integer[]` arrays
  from 16 through 200 use Insertion Sort when the sample is sorted or has at most
  one inversion, except all-equal inputs use `Arrays.sort`.
- Bucket Sort is eligible for non-sorted, non-all-equal inputs at 32 or more
  primitive elements and 16 or more boxed elements. Before scanning the full
  array, reject Bucket Sort when the sampled inclusive range exceeds `8 * length`
  or 4,194,304. Only promising samples trigger an exact min/max scan, and the
  complete range must meet both limits as well.
- Exact bounds are passed to Bucket Sort. If its internal guard falls back to
  `Arrays.sort`, the selector reports `ARRAYS_SORT`.
- If Bucket Sort is not eligible, use Radix Sort for random, non-heavy-duplicate
  arrays of at least 2,000 elements; otherwise use `Arrays.sort`.

## Double, String, and Comparable Arrays

- Primitive `double[]`: use Tim Sort for 40–1,000 elements when the sample has few
  runs or is reversed without heavy duplicates. Use Merge Sort for 30–700 random,
  unique samples. Use Radix Sort for at least 2,000 random, unique elements.
- Boxed `Double[]`: use Tim Sort for 20–200 few-run, unique samples; Merge Sort for
  200–499 random, unique samples; and Radix Sort for at least 500 random, unique
  elements.
- `String[]`: use Radix Sort for at least 5,000 random, unique samples. Few-run
  arrays of 20–200 elements may use Tim Sort.
- Other comparable object arrays may use Tim Sort for 20–200 few-run, unique
  samples.
- For non-integer arrays, use Quick Sort for heavy-duplicate samples that are not
  sorted or all-equal. Use `Arrays.sort` for the remaining inputs.

## Numeric-Key Object Arrays

`sortByDoubleKey` and `sortByLongKey` use Radix Sort for arrays of at least 200
elements when the sample is random and unique. Other inputs use `Arrays.sort` with
the supplied key ordering.

## Measurement Boundary

There are no `System.out` calls in `SortingHeuristic` or any project sorting
algorithm. Callers may report the returned `SortSelected` value after the timed
sort call.
