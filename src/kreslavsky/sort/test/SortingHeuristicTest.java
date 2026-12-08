package kreslavsky.sort.test;

import kreslavsky.sort.SortSelected;
import kreslavsky.sort.SortingHeuristic;
import kreslavsky.sort.BucketSort;
import kreslavsky.sort.InsertionSort;
import kreslavsky.sort.MergeSort;
import kreslavsky.sort.QuickSort;
import kreslavsky.sort.RadixSort;
import kreslavsky.sort.SelectionSort;
import kreslavsky.sort.TimSort;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SortingHeuristicTest
{
    @Test
    void selectedSortEnumContainsEveryProjectSort()
    {
        assertArrayEquals(new SortSelected[] {
                SortSelected.BUCKET_SORT,
                SortSelected.INSERTION_SORT,
                SortSelected.MERGE_SORT,
                SortSelected.QUICK_SORT,
                SortSelected.RADIX_SORT,
                SortSelected.SELECTION_SORT,
                SortSelected.TIM_SORT,
                SortSelected.ARRAYS_SORT
        }, SortSelected.values());
    }

    @Test
    void directSortingMethodsReturnTheirSortEnum()
    {
        assertDirectSort(SortSelected.BUCKET_SORT, new int[] {3, 1, 2}, BucketSort::bucketSort);
        assertDirectSort(SortSelected.QUICK_SORT, new int[] {3, 1, 2}, QuickSort::quickSort);
        assertDirectSort(SortSelected.RADIX_SORT, new int[] {3, 1, 2}, RadixSort::radixSort);
        assertDirectSort(SortSelected.INSERTION_SORT, new Integer[] {3, 1, 2},
                InsertionSort::insertionSort);
        assertDirectSort(SortSelected.SELECTION_SORT, new Integer[] {3, 1, 2},
                SelectionSort::selectionSort);
        assertDirectSort(SortSelected.MERGE_SORT, new int[] {3, 1, 2}, MergeSort::mergeSort);
        assertDirectSort(SortSelected.TIM_SORT, new int[] {3, 1, 2}, TimSort::timSort);
    }

    @Test
    void directSortOverloadsReturnTheAlgorithmThatActuallyRan()
    {
        assertDirectSort(SortSelected.BUCKET_SORT, new Integer[] {3, 1, 2},
                BucketSort::bucketSort);
        assertDirectSort(SortSelected.QUICK_SORT, new double[] {3, 1, 2},
                QuickSort::quickSort);
        assertDirectSort(SortSelected.RADIX_SORT, new double[] {3, 1, 2},
                RadixSort::radixSort);
        assertDirectSort(SortSelected.MERGE_SORT, new double[] {3, 1, 2},
                MergeSort::mergeSort);
        assertDirectSort(SortSelected.TIM_SORT, new double[] {3, 1, 2},
                TimSort::timSort);

        assertDirectSort(SortSelected.ARRAYS_SORT, new String[] {"b", "a"},
                RadixSort::radixSort);

        Integer[] rangeValues = {5, 3, 4};
        Integer[] expectedRange = {5, 3, 4};
        Arrays.sort(expectedRange);
        assertEquals(SortSelected.QUICK_SORT,
                QuickSort.quickSort(rangeValues, 0, rangeValues.length));
        assertArrayEquals(expectedRange, rangeValues);

        Integer[] mergeRangeValues = {5, 3, 4};
        Integer[] expectedMergeRange = {5, 3, 4};
        Arrays.sort(expectedMergeRange);
        assertEquals(SortSelected.MERGE_SORT,
                MergeSort.mergeSort(mergeRangeValues, 0, mergeRangeValues.length));
        assertArrayEquals(expectedMergeRange, mergeRangeValues);
    }

    @Test
    void returnsArraysSortForTinyAndCutoffSizedInputs()
    {
        assertEquals(SortSelected.ARRAYS_SORT,
                SortingHeuristic.sort(new int[] {3, 1, 2}));

        int[] cutoffValues = new int[16];
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(cutoffValues));
    }

    @Test
    void dispatchesAllEightSortingOutcomesAndMatchesArraysSort()
    {
        int[] bucketValues = new int[40];
        for (int i = 0; i < bucketValues.length; ++i)
            bucketValues[i] = (i % 9) - 4;
        assertSortedAs(SortSelected.BUCKET_SORT, bucketValues);

        String[] quickValues = new String[96];
        String[] symbols = {"a", "b", "c", "d"};
        for (int i = 0; i < quickValues.length; ++i)
            quickValues[i] = symbols[i % symbols.length];
        assertSortedAs(SortSelected.QUICK_SORT, quickValues);

        double[] radixValues = randomDoubles(2000, 201L);
        assertSortedAs(SortSelected.RADIX_SORT, radixValues);

        String[] insertionValues = {
                "00", "01", "02", "04", "03", "05",
                "06", "07", "08", "09", "10", "11"
        };
        assertSortedAs(SortSelected.INSERTION_SORT, insertionValues);

        String[] selectionValues = {"b", "a", "c"};
        assertSortedAs(SortSelected.SELECTION_SORT, selectionValues);

        double[] mergeValues = randomDoubles(200, 202L);
        assertSortedAs(SortSelected.MERGE_SORT, mergeValues);

        double[] timValues = nearlySortedDoubles(100);
        assertSortedAs(SortSelected.TIM_SORT, timValues);

        int[] arraysValues = randomIntegers(1000, 203L);
        assertSortedAs(SortSelected.ARRAYS_SORT, arraysValues);
    }

    @Test
    void usesInsertionForNearlySortedBoxedIntegersAndSelectionForReversedDoubles()
    {
        Integer[] nearlySorted = new Integer[64];
        for (int i = 0; i < nearlySorted.length; ++i)
            nearlySorted[i] = i;
        nearlySorted[30] = 31;
        nearlySorted[31] = 30;
        Integer[] sortedNearlySorted = nearlySorted.clone();
        Arrays.sort(sortedNearlySorted);
        assertEquals(SortSelected.INSERTION_SORT, SortingHeuristic.sort(nearlySorted));
        assertArrayEquals(sortedNearlySorted, nearlySorted);

        Double[] reversed = {6.0, 5.0, 4.0, 3.0, 2.0, 1.0};
        assertSortedAs(SortSelected.SELECTION_SORT, reversed);
    }

    @Test
    void selectsTimSortForFewRunBoxedAndComparableArrays()
    {
        Double[] boxedDoubles = box(nearlySortedDoubles(100));
        Double[] sortedDoubles = boxedDoubles.clone();
        Arrays.sort(sortedDoubles);
        assertEquals(SortSelected.TIM_SORT, SortingHeuristic.sort(boxedDoubles));
        assertArrayEquals(sortedDoubles, boxedDoubles);

        String[] strings = new String[100];
        for (int i = 0; i < strings.length; ++i)
            strings[i] = String.format(Locale.ROOT, "%03d", i);
        String temp = strings[18];
        strings[18] = strings[24];
        strings[24] = temp;
        String[] sortedStrings = strings.clone();
        Arrays.sort(sortedStrings);
        assertEquals(SortSelected.TIM_SORT, SortingHeuristic.sort(strings));
        assertArrayEquals(sortedStrings, strings);
    }

    @Test
    void selectsMergeSortForMediumRandomBoxedDoubles()
    {
        Double[] values = box(randomDoubles(200, 204L));
        Double[] expected = values.clone();
        Arrays.sort(expected);

        assertEquals(SortSelected.MERGE_SORT, SortingHeuristic.sort(values));
        assertArrayEquals(expected, values);
    }

    @Test
    void keepsPrimitiveBucketSortOffBelowItsSizeCutoff()
    {
        int[] values = new int[31];
        for (int i = 0; i < values.length; ++i)
            values[i] = (i % 5) - 2;

        assertSortedAs(SortSelected.ARRAYS_SORT, values);
    }

    @Test
    void returnsBucketSortForDenseIntegerRanges()
    {
        int[] values = new int[40];
        for (int i = 0; i < values.length; ++i)
            values[i] = (i % 9) - 4;

        Integer[] boxed = {7, -2, 0, 7, -2, 1, 1, 0, 3, 3, -1, 2, 4, -4, 5, 6, 8};

        assertEquals(SortSelected.BUCKET_SORT, SortingHeuristic.sort(values));
        assertEquals(SortSelected.BUCKET_SORT, SortingHeuristic.sort(boxed));
    }

    @Test
    void returnsArraysSortForSortedEqualAndUniqueReversedIntegers()
    {
        int[] sorted = new int[40];
        int[] reversed = new int[40];
        int[] allEqual = new int[40];
        Arrays.fill(allEqual, 5);
        for (int i = 0; i < sorted.length; ++i)
        {
            sorted[i] = i + 1;
            reversed[i] = sorted.length - i;
        }

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(sorted));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(reversed));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(allEqual));
    }

    @Test
    void allowsBucketSortForReversedIntegersWithHeavyDuplicates()
    {
        int[] values = new int[40];
        for (int i = 0; i < values.length; ++i)
            values[i] = 3 - (i / 10);

        assertEquals(SortSelected.BUCKET_SORT, SortingHeuristic.sort(values));
    }

    @Test
    void returnsArraysSortWhenAnUnsampledIntegerMakesTheFullRangeTooWide()
    {
        int[] values = new int[128];
        for (int i = 0; i < values.length; ++i)
            values[i] = (i / 4) % 4;
        values[50] = 1_000_000;

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(values));
    }

    @Test
    void selectsRadixSortForLargeRandomIntegerInputs()
    {
        int[] belowThreshold = randomIntegers(1999, 41L);
        int[] atThreshold = randomIntegers(2000, 42L);

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(belowThreshold));
        assertEquals(SortSelected.RADIX_SORT, SortingHeuristic.sort(atThreshold));
    }

    @Test
    void returnsQuickSortOnlyForHeavyDuplicateComparableInputs()
    {
        String[] duplicates = new String[96];
        String[] symbols = {"a", "b", "c", "d"};
        for (int i = 0; i < duplicates.length; ++i)
            duplicates[i] = symbols[i % symbols.length];

        String[] unique = new String[96];
        for (int i = 0; i < unique.length; ++i)
            unique[i] = String.format("%03d", (i * 37) % unique.length);

        assertEquals(SortSelected.QUICK_SORT, SortingHeuristic.sort(duplicates));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(unique));
    }

    @Test
    void returnsQuickSortForHeavyDuplicatePrimitiveDoubles()
    {
        double[] values = new double[64];
        Random random = new Random(44L);
        for (int i = 0; i < values.length; ++i)
            values[i] = random.nextInt(4);

        assertEquals(SortSelected.QUICK_SORT, SortingHeuristic.sort(values));
    }

    @Test
    void selectsRadixSortForRandomDoublesAtTypeSpecificThresholds()
    {
        double[] belowThreshold = randomDoubles(1999, 51L);
        double[] atThreshold = randomDoubles(2000, 52L);
        Double[] boxedAtThreshold = box(randomDoubles(500, 53L));

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(belowThreshold));
        assertEquals(SortSelected.RADIX_SORT, SortingHeuristic.sort(atThreshold));
        assertEquals(SortSelected.RADIX_SORT, SortingHeuristic.sort(boxedAtThreshold));
    }

    @Test
    void returnsArraysSortForOrderedAndAllEqualComparableInputs()
    {
        String[] sorted = new String[40];
        String[] reversed = new String[40];
        String[] allEqual = new String[40];
        Arrays.fill(allEqual, "same");
        for (int i = 0; i < sorted.length; ++i)
        {
            sorted[i] = String.format("%03d", i);
            reversed[i] = String.format("%03d", sorted.length - i);
        }

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(sorted));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(reversed));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(allEqual));
    }

    @Test
    void selectsRadixSortForLargeRandomStringsOnly()
    {
        String[] belowThreshold = randomStrings(4999, 61L);
        String[] atThreshold = randomStrings(5000, 62L);

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(belowThreshold));
        assertEquals(SortSelected.RADIX_SORT, SortingHeuristic.sort(atThreshold));
    }

    @Test
    void selectsRadixSortForRandomNumericKeyObjects()
    {
        NumericKeyedValue[] belowThreshold = numericKeyValues(199, 81L);
        NumericKeyedValue[] doubleKeyValues = numericKeyValues(200, 82L);
        NumericKeyedValue[] longKeyValues = numericKeyValues(200, 83L);

        assertEquals(SortSelected.ARRAYS_SORT,
                SortingHeuristic.sortByDoubleKey(belowThreshold, value -> value.doubleKey));
        assertEquals(SortSelected.RADIX_SORT,
                SortingHeuristic.sortByDoubleKey(doubleKeyValues, value -> value.doubleKey));
        assertEquals(SortSelected.RADIX_SORT,
                SortingHeuristic.sortByLongKey(longKeyValues, value -> value.longKey));
    }

    @Test
    void selectedSortsProduceSortedArrays()
    {
        int[] bucketInput = {5, -1, 3, 3, 0, 4, 2, -1, 5, 1, 0, 2, 3, 4, 1, -1, 3};
        int[] bucketExpected = bucketInput.clone();
        Arrays.sort(bucketExpected);
        SortingHeuristic.sort(bucketInput);
        assertArrayEquals(bucketExpected, bucketInput);

        String[] quickInput = new String[40];
        for (int i = 0; i < quickInput.length; ++i)
            quickInput[i] = new String[] {"d", "b", "a", "c"}[i % 4];
        String[] quickExpected = quickInput.clone();
        Arrays.sort(quickExpected);
        SortingHeuristic.sort(quickInput);
        assertArrayEquals(quickExpected, quickInput);

        int[] arraysInput = {8, 2, 5, 1};
        SortingHeuristic.sort(arraysInput);
        assertArrayEquals(new int[] {1, 2, 5, 8}, arraysInput);
    }

    @Test
    void radixSelectionsProduceArraysSortedLikeJava()
    {
        int[] ints = randomIntegers(2000, 71L);
        int[] sortedInts = ints.clone();
        Arrays.sort(sortedInts);
        SortingHeuristic.sort(ints);
        assertArrayEquals(sortedInts, ints);

        double[] doubles = randomDoubles(2000, 72L);
        double[] sortedDoubles = doubles.clone();
        Arrays.sort(sortedDoubles);
        SortingHeuristic.sort(doubles);
        assertArrayEquals(sortedDoubles, doubles);

        Double[] boxedDoubles = box(randomDoubles(500, 73L));
        Double[] sortedBoxedDoubles = boxedDoubles.clone();
        Arrays.sort(sortedBoxedDoubles);
        SortingHeuristic.sort(boxedDoubles);
        assertArrayEquals(sortedBoxedDoubles, boxedDoubles);

        String[] strings = randomStrings(5000, 74L);
        String[] sortedStrings = strings.clone();
        Arrays.sort(sortedStrings);
        SortingHeuristic.sort(strings);
        assertArrayEquals(sortedStrings, strings);

        NumericKeyedValue[] doubleKeyValues = numericKeyValues(2000, 75L);
        NumericKeyedValue[] sortedDoubleKeyValues = doubleKeyValues.clone();
        Arrays.sort(sortedDoubleKeyValues, Comparator.comparingDouble(value -> value.doubleKey));
        SortingHeuristic.sortByDoubleKey(doubleKeyValues, value -> value.doubleKey);
        assertArrayEquals(sortedDoubleKeyValues, doubleKeyValues);

        NumericKeyedValue[] longKeyValues = numericKeyValues(2000, 76L);
        NumericKeyedValue[] sortedLongKeyValues = longKeyValues.clone();
        Arrays.sort(sortedLongKeyValues, Comparator.comparingLong(value -> value.longKey));
        SortingHeuristic.sortByLongKey(longKeyValues, value -> value.longKey);
        assertArrayEquals(sortedLongKeyValues, longKeyValues);
    }

    private static int[] randomIntegers(int length, long seed)
    {
        int[] values = new int[length];
        Random random = new Random(seed);
        for (int i = 0; i < values.length; ++i)
            values[i] = random.nextInt();
        return values;
    }

    private static double[] nearlySortedDoubles(int length)
    {
        double[] values = new double[length];
        for (int i = 0; i < values.length; ++i)
            values[i] = i;
        double temp = values[18];
        values[18] = values[24];
        values[24] = temp;
        return values;
    }

    private static void assertSortedAs(SortSelected selected, int[] values)
    {
        int[] expected = values.clone();
        Arrays.sort(expected);
        assertEquals(selected, SortingHeuristic.sort(values));
        assertArrayEquals(expected, values);
    }

    private static void assertDirectSort(
            SortSelected selected,
            int[] values,
            Function<int[], SortSelected> sorter)
    {
        int[] expected = values.clone();
        Arrays.sort(expected);
        assertEquals(selected, sorter.apply(values));
        assertArrayEquals(expected, values);
    }

    private static void assertDirectSort(
            SortSelected selected,
            double[] values,
            Function<double[], SortSelected> sorter)
    {
        double[] expected = values.clone();
        Arrays.sort(expected);
        assertEquals(selected, sorter.apply(values));
        assertArrayEquals(expected, values);
    }

    private static <T extends Comparable<T>> void assertDirectSort(
            SortSelected selected,
            T[] values,
            Function<T[], SortSelected> sorter)
    {
        T[] expected = values.clone();
        Arrays.sort(expected);
        assertEquals(selected, sorter.apply(values));
        assertArrayEquals(expected, values);
    }

    private static void assertSortedAs(SortSelected selected, double[] values)
    {
        double[] expected = values.clone();
        Arrays.sort(expected);
        assertEquals(selected, SortingHeuristic.sort(values));
        assertArrayEquals(expected, values);
    }

    private static <T extends Comparable<T>> void assertSortedAs(
            SortSelected selected,
            T[] values)
    {
        T[] expected = values.clone();
        Arrays.sort(expected);
        assertEquals(selected, SortingHeuristic.sort(values));
        assertArrayEquals(expected, values);
    }

    private static double[] randomDoubles(int length, long seed)
    {
        double[] values = new double[length];
        Random random = new Random(seed);
        for (int i = 0; i < values.length; ++i)
            values[i] = random.nextDouble();
        return values;
    }

    private static Double[] box(double[] values)
    {
        Double[] boxed = new Double[values.length];
        for (int i = 0; i < values.length; ++i)
            boxed[i] = values[i];
        return boxed;
    }

    private static String[] randomStrings(int length, long seed)
    {
        String[] values = new String[length];
        for (int i = 0; i < values.length; ++i)
            values[i] = String.format(Locale.ROOT, "%05d", i);

        Random random = new Random(seed);
        for (int i = values.length - 1; i > 0; --i)
        {
            int other = random.nextInt(i + 1);
            String value = values[i];
            values[i] = values[other];
            values[other] = value;
        }
        return values;
    }

    private static NumericKeyedValue[] numericKeyValues(int length, long seed)
    {
        NumericKeyedValue[] values = new NumericKeyedValue[length];
        for (int i = 0; i < values.length; ++i)
            values[i] = new NumericKeyedValue(i - length / 2);

        Random random = new Random(seed);
        for (int i = values.length - 1; i > 0; --i)
        {
            int other = random.nextInt(i + 1);
            NumericKeyedValue value = values[i];
            values[i] = values[other];
            values[other] = value;
        }
        return values;
    }

    private static final class NumericKeyedValue
    {
        private final long longKey;
        private final double doubleKey;

        private NumericKeyedValue(long key)
        {
            longKey = key;
            doubleKey = key + 0.25;
        }
    }
}
