# Optimal Sort Heuristic

An honors thesis project that investigates how the performance of sorting algorithms
changes with the data type, input length, and sorted state of an array. The project
uses those characteristics to build a heuristic that selects the sorting method most
likely to sort a given input efficiently.

Sorting is a fundamental operation in computer science. Organized data is easier to
search, maintain, and manipulate, but no single sorting algorithm performs best for
every possible input. A method that is effective for a small, nearly sorted array may
be inefficient for a large, randomly ordered dataset. This project studies those
tradeoffs and uses measured results to guide algorithm selection.

<img width="876" height="658" alt="Screenshot 2026-12-16 174639" src="https://github.com/user-attachments/assets/d3f29cf0-a700-4f35-b583-dc9bf2579e68" />



## Project Goals

- Implement and analyze several comparison-based and non-comparison sorting methods.
- Compare performance across different input lengths and data distributions.
- Evaluate integer, floating-point, character, word, and alphanumeric string data.
- Consider whether an input is random, sorted, reverse sorted, or partially sorted.
- Record execution times and use the results to develop a sorting heuristic.
- Select an appropriate sorting algorithm based on the characteristics of the input.

## Sorting Algorithms

The project evaluates the following methods:

### Selection Sort

Selection Sort is simple and uses very little extra memory, but it repeatedly scans
the unsorted portion of the array. Its performance is typically `O(n^2)` even when
the input is already sorted, so it is best for small arrays or when minimizing swaps
matters.

### Insertion Sort

Insertion Sort performs very well on small or nearly sorted arrays because it only
moves elements that are out of place. Its best-case performance is `O(n)`, but it is
typically `O(n^2)` for random or reverse-sorted input.

### Merge Sort

Merge Sort divides the array and combines sorted sections, giving it consistent
`O(n log n)` performance for best-, average-, and worst-case inputs. It handles large
datasets reliably, but requires extra memory while merging.

### Quick Sort

Quick Sort is often one of the fastest practical comparison-based algorithms because
it usually sorts in place with low memory overhead. Its average performance is
`O(n log n)`, although a poor pivot choice can produce `O(n^2)` performance.

### Radix Sort

Radix Sort can outperform comparison-based algorithms when sorting integers or
fixed-length strings with a limited number of digits. Its performance depends on the
input size and number of digits, so it is less suitable for arbitrary data types.

### Timsort

Timsort combines Insertion Sort and Merge Sort and is especially effective when data
already contains sorted runs. It can achieve `O(n)` performance on favorable inputs
and has `O(n log n)` worst-case performance, with extra memory required.

### Bucket Sort

Bucket Sort is typically very fast for uniformly distributed values within a known,
limited range and can approach `O(n)` performance. Its speed decreases when values
are unevenly distributed, and it requires extra memory for the buckets.

The heuristic will account for each algorithm's strengths and limitations. For
example, Insertion Sort may be preferable for a short, nearly sorted array, while
Merge Sort may be more appropriate when predictable worst-case performance matters.
Radix Sort and Bucket Sort can be especially effective for suitable numeric inputs,
but are less flexible than comparison-based algorithms.

## Initial Sorting Heuristic

`SortingHeuristic` dispatches among all seven project algorithms and `Arrays.sort`
using input type, size, sampled order, duplicates, and integer range. The selector
returns the `SortSelected` value for the algorithm that actually completed the
sort. The public full-array sorting methods in the individual algorithm classes
use the same `SortSelected` return style. See [SPEC.md](SPEC.md) for thresholds
and sampling rules.

## Sorting Demonstration UI

Run `kreslavsky.sort.SortingDemo` from IntelliJ to open a desktop demonstration.
Choose a preset to see which heuristic algorithm runs, the sorted output, and a
timed comparison with `Arrays.sort`. You can also switch to custom input and enter
your own comma- or whitespace-separated integer array, or enable random input and
choose its size in increments of 500. Random input picks a supported
primitive/boxed integer, double, or String array type for each run.

The comparison follows the benchmark conventions: 20 warmups per sorter using the same input, 20 measurements, input copies created
outside the timed interval, alternating sorter order, and batched runs for very
small arrays. The displayed times use the same unit and are medians per array; the
comparison explicitly names which sorter is faster, and the method card reports
the faster measured method. If the heuristic itself selects `Arrays.sort`, the
heuristic timing and comparison show N/A rather than timing the same method twice.
The UI checks outputs against `Arrays.sort` before displaying them. Timing is
machine- and JVM-dependent; a heuristic-selected algorithm is not guaranteed to
beat the JDK sort on every run.

## Benchmarking Plan

After the sorting methods are implemented, the project will benchmark them using
hundreds of generated arrays. Planned input sizes range from very small arrays to
arrays containing up to one million elements. The test data will include integers,
floating-point values, letters, words, and strings containing letters and numbers.

Each sorting method will process comparable inputs while execution times are recorded.
The results will then be analyzed to identify patterns based on:

- Data type
- Array length
- Degree of existing order
- Value range and digit length
- Distribution of the input values

These measurements will provide the evidence used to structure and refine the final
heuristic.

## Complexity and Evaluation

The project uses asymptotic complexity notation to compare how each algorithm scales
as the input size, `n`, increases. For example, `O(n)` describes linear growth and
`O(n^2)` describes quadratic growth. Actual execution times will also be measured,
since constant factors, memory usage, implementation details, and the characteristics
of a particular dataset can affect real-world performance.

## Advisors

- [Dr. Dmitry Kreslavskiy](https://www.linkedin.com/in/gt6989b/)
- [Dr. Andrew Katz](https://www.linkedin.com/in/andrew-katz-24611a8/)

## Links

- [JUnit](https://junit.org/)


## Slide Presentation

[![View PDF](https://img.shields.io/badge/View-PDF-red?style=for-the-badge)](Sorting%20Heuristic%20-%20Thesis%20Slides.pdf)

<img width="491" height="273" alt="image" src="https://github.com/user-attachments/assets/f331de9e-a14f-421a-8f05-551fd15aa0fe" />

