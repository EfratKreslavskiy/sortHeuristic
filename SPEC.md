# Initial Sorting Heuristic Specification

The first selector is intentionally conservative: `Arrays.sort` is the default
when the input does not match a benchmark-supported case. `SortSelected` includes
all project algorithms (`BUCKET_SORT`, `INSERTION_SORT`, `MERGE_SORT`,
`QUICK_SORT`, `RADIX_SORT`, `SELECTION_SORT`, and `TIM_SORT`) plus `ARRAYS_SORT`.
The current first-pass selector dispatches only Bucket Sort, Quick Sort, and
`Arrays.sort`. A sort call returns its selected `SortSelected` value and does not
print output.

## Shared Rules

- Arrays of at most 16 elements use `Arrays.sort`; this avoids inspection overhead
  for tiny inputs.
- Larger arrays are profiled at indices separated by
  `step = max(1, length / 32)`. The final array element is also included when the
  stride does not land on it.
- The sample marks input as sorted when sampled values are nondecreasing, reversed
  when they are nonincreasing, and all-equal when every sampled value compares
  equal. A sample is considered heavy-duplicate when at most half of its values
  are distinct under the sort's comparison order.
- Sampling is a heuristic, not a proof of the full array's order or distribution.
  False positives only select a different correct sorting implementation; the
  selected sort must still produce the same order as `Arrays.sort`.

## Integer Arrays

For `int[]` and `Integer[]` with more than 16 elements:

1. Use `Arrays.sort` for sampled sorted or all-equal data, and for sampled reversed
   data that is not heavy-duplicate.
2. Before a full-range scan, reject Bucket Sort if the sampled value range fails
   Bucket Sort's existing density or memory limits.
3. If the sample is promising, scan the array once to determine its actual minimum
   and maximum. Use Bucket Sort only when that complete range still satisfies the
   same limits; otherwise use `Arrays.sort`.
4. The full-array bounds are passed to Bucket Sort, avoiding a second bounds scan.

Bucket Sort eligibility remains the implementation's existing rule: the inclusive
value range is no more than eight times the array length, is representable as an
array length, and consumes at most 16 MiB for its integer frequency table.

## Non-Integer Arrays

For `double[]` and comparable object arrays with more than 16 elements, use
QuickSort only when the sample is heavy-duplicate and is neither sorted nor
all-equal. All other inputs, including low/no-duplicate and reversed samples, use
`Arrays.sort`.

## Measurement Boundary

There are no console writes in `SortingHeuristic`. Callers that want to record the
selected algorithm can do so after the sort call, outside the measured sorting
interval.
