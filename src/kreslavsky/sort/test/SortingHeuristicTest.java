package kreslavsky.sort.test;

import kreslavsky.sort.SortSelected;
import kreslavsky.sort.SortingHeuristic;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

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
    void usesArraysSortForTinyInputs()
    {
        int[] values = {3, 1, 2};
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(values));
        assertArrayEquals(new int[] {1, 2, 3}, values);

        String[] strings = {"b", "a"};
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(strings));
        assertArrayEquals(new String[] {"a", "b"}, strings);

        int[] cutoffValues = new int[16];
        for (int i = 0; i < cutoffValues.length; ++i)
            cutoffValues[i] = cutoffValues.length - i;
        int[] cutoffExpected = cutoffValues.clone();
        Arrays.sort(cutoffExpected);
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(cutoffValues));
        assertArrayEquals(cutoffExpected, cutoffValues);
    }

    @Test
    void usesBucketSortForDenseIntegerRanges()
    {
        int[] values = new int[40];
        for (int i = 0; i < values.length; ++i)
            values[i] = (i % 9) - 4;
        int[] expected = values.clone();
        Arrays.sort(expected);

        assertEquals(SortSelected.BUCKET_SORT, SortingHeuristic.sort(values));
        assertArrayEquals(expected, values);

        Integer[] boxed = {7, -2, 0, 7, -2, 1, 1, 0, 3, 3, -1, 2, 4, -4, 5, 6, 8};
        Integer[] boxedExpected = boxed.clone();
        Arrays.sort(boxedExpected);
        assertEquals(SortSelected.BUCKET_SORT, SortingHeuristic.sort(boxed));
        assertArrayEquals(boxedExpected, boxed);
    }

    @Test
    void skipsBucketSortForSortedEqualAndUniqueReversedIntegers()
    {
        int[] sorted = new int[40];
        int[] reversed = new int[40];
        int[] allEqual = new int[40];
        int[] reversedExpected;
        int[] allEqualExpected;
        Arrays.fill(allEqual, 5);
        for (int i = 0; i < sorted.length; ++i)
        {
            sorted[i] = i + 1;
            reversed[i] = sorted.length - i;
        }
        reversedExpected = reversed.clone();
        allEqualExpected = allEqual.clone();
        Arrays.sort(reversedExpected);

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(sorted));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(reversed));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(allEqual));
        assertArrayEquals(reversedExpected, reversed);
        assertArrayEquals(allEqualExpected, allEqual);
    }

    @Test
    void allowsBucketSortForReversedIntegersWithHeavyDuplicates()
    {
        int[] values = new int[40];
        for (int i = 0; i < values.length; ++i)
            values[i] = 3 - (i / 10);
        int[] expected = values.clone();
        Arrays.sort(expected);

        assertEquals(SortSelected.BUCKET_SORT, SortingHeuristic.sort(values));
        assertArrayEquals(expected, values);
    }

    @Test
    void rejectsBucketWhenAnUnsampledIntegerMakesTheFullRangeTooWide()
    {
        int[] values = new int[128];
        for (int i = 0; i < values.length; ++i)
            values[i] = (i / 4) % 4;
        values[50] = 1_000_000;
        int[] expected = values.clone();
        Arrays.sort(expected);

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(values));
        assertArrayEquals(expected, values);
    }

    @Test
    void usesQuickSortOnlyForHeavyDuplicateComparableInputs()
    {
        String[] duplicates = new String[96];
        String[] symbols = {"a", "b", "c", "d"};
        for (int i = 0; i < duplicates.length; ++i)
            duplicates[i] = symbols[i % symbols.length];
        String[] expectedDuplicates = duplicates.clone();
        Arrays.sort(expectedDuplicates);

        assertEquals(SortSelected.QUICK_SORT, SortingHeuristic.sort(duplicates));
        assertArrayEquals(expectedDuplicates, duplicates);

        String[] unique = new String[96];
        for (int i = 0; i < unique.length; ++i)
            unique[i] = String.format("%03d", (i * 37) % unique.length);
        String[] expectedUnique = unique.clone();
        Arrays.sort(expectedUnique);

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(unique));
        assertArrayEquals(expectedUnique, unique);
    }

    @Test
    void usesQuickSortForHeavyDuplicatePrimitiveDoubles()
    {
        double[] values = new double[64];
        for (int i = 0; i < values.length; ++i)
            values[i] = i % 4;
        double[] expected = values.clone();
        Arrays.sort(expected);

        assertEquals(SortSelected.QUICK_SORT, SortingHeuristic.sort(values));
        assertArrayEquals(expected, values);
    }

    @Test
    void routesOrderedAndAllEqualComparableInputsToArraysSort()
    {
        String[] sorted = new String[40];
        String[] reversed = new String[40];
        String[] allEqual = new String[40];
        String[] sortedExpected;
        String[] reversedExpected;
        String[] allEqualExpected;
        Arrays.fill(allEqual, "same");
        for (int i = 0; i < sorted.length; ++i)
        {
            sorted[i] = String.format("%03d", i);
            reversed[i] = String.format("%03d", sorted.length - i);
        }
        sortedExpected = sorted.clone();
        reversedExpected = reversed.clone();
        allEqualExpected = allEqual.clone();
        Arrays.sort(reversedExpected);

        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(sorted));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(reversed));
        assertEquals(SortSelected.ARRAYS_SORT, SortingHeuristic.sort(allEqual));
        assertArrayEquals(sortedExpected, sorted);
        assertArrayEquals(reversedExpected, reversed);
        assertArrayEquals(allEqualExpected, allEqual);
    }
}
