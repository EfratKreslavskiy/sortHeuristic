package kreslavsky.sort.test;

import kreslavsky.sort.SortSelected;
import kreslavsky.sort.SortingHeuristic;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Random;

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
    void returnsArraysSortForTinyAndCutoffSizedInputs()
    {
        assertEquals(SortSelected.ARRAYS_SORT,
                SortingHeuristic.sort(new int[] {3, 1, 2}));

        int[] cutoffValues = new int[16];
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(cutoffValues));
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
        for (int i = 0; i < values.length; ++i)
            values[i] = i % 4;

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
        NumericKeyedValue[] doubleKeyValues = numericKeyValues(2000, 81L);
        NumericKeyedValue[] longKeyValues = numericKeyValues(2000, 82L);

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
