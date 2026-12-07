package kreslavsky.sort;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.ToDoubleFunction;
import java.util.function.ToLongFunction;

public final class SortingHeuristic
{
    private static final int ARRAYS_SORT_CUTOFF = 16;
    private static final int INTEGER_RADIX_CUTOFF = 2000;
    private static final int DOUBLE_OBJECT_RADIX_CUTOFF = 500;
    private static final int DOUBLE_PRIMITIVE_RADIX_CUTOFF = 2000;
    private static final int STRING_RADIX_CUTOFF = 5000;
    private static final int OBJECT_KEY_RADIX_CUTOFF = 2000;

    private SortingHeuristic()
    {
    }

    public static SortSelected algorithmFor(int[] arr)
    {
        return selectIntegerArray(arr).sortSelected;
    }

    public static SortSelected algorithmFor(Integer[] arr)
    {
        return selectIntegerArray(arr).sortSelected;
    }

    public static SortSelected algorithmFor(double[] arr)
    {
        return selectComparableArray(
                arr.length, index -> arr[index], Double::compare, DOUBLE_PRIMITIVE_RADIX_CUTOFF);
    }

    public static SortSelected algorithmFor(Double[] arr)
    {
        return selectComparableArray(
                arr.length, index -> arr[index], Double::compare, DOUBLE_OBJECT_RADIX_CUTOFF);
    }

    public static SortSelected algorithmFor(String[] arr)
    {
        return selectComparableArray(
                arr.length, index -> arr[index], String::compareTo, STRING_RADIX_CUTOFF);
    }

    public static <T extends Comparable<T>> SortSelected algorithmFor(T[] arr)
    {
        return selectComparableArray(
                arr.length, index -> arr[index], Comparator.naturalOrder(), Integer.MAX_VALUE);
    }

    public static <T> SortSelected algorithmForDoubleKey(
            T[] arr,
            ToDoubleFunction<? super T> keyGetter)
    {
        return selectNumericKeyArray(
                arr.length,
                index -> keyGetter.applyAsDouble(arr[index]),
                Double::compare);
    }

    public static <T> SortSelected algorithmForLongKey(
            T[] arr,
            ToLongFunction<? super T> keyGetter)
    {
        return selectNumericKeyArray(
                arr.length,
                index -> keyGetter.applyAsLong(arr[index]),
                Long::compare);
    }

    public static SortSelected sort(int[] arr)
    {
        IntegerSelection selection = selectIntegerArray(arr);
        if (selection.sortSelected == SortSelected.BUCKET_SORT)
            BucketSort.bucketSortWithRange(arr, selection.min, selection.max);
        else if (selection.sortSelected == SortSelected.RADIX_SORT)
            RadixSort.radixSort(arr);
        else
            Arrays.sort(arr);
        return selection.sortSelected;
    }

    public static SortSelected sort(Integer[] arr)
    {
        IntegerSelection selection = selectIntegerArray(arr);
        if (selection.sortSelected == SortSelected.BUCKET_SORT)
            BucketSort.bucketSortWithRange(arr, selection.min, selection.max);
        else if (selection.sortSelected == SortSelected.RADIX_SORT)
            RadixSort.radixSort(arr, RadixSort.INTEGER);
        else
            Arrays.sort(arr);
        return selection.sortSelected;
    }

    public static SortSelected sort(double[] arr)
    {
        SortSelected sortSelected = algorithmFor(arr);
        if (sortSelected == SortSelected.QUICK_SORT)
            QuickSort.quickSort(arr);
        else if (sortSelected == SortSelected.RADIX_SORT)
            RadixSort.radixSort(arr);
        else
            Arrays.sort(arr);
        return sortSelected;
    }

    public static SortSelected sort(Double[] arr)
    {
        SortSelected sortSelected = algorithmFor(arr);
        if (sortSelected == SortSelected.QUICK_SORT)
            QuickSort.quickSort(arr, 0, arr.length);
        else if (sortSelected == SortSelected.RADIX_SORT)
            RadixSort.radixSort(arr);
        else
            Arrays.sort(arr);
        return sortSelected;
    }

    public static SortSelected sort(String[] arr)
    {
        SortSelected sortSelected = algorithmFor(arr);
        if (sortSelected == SortSelected.QUICK_SORT)
            QuickSort.quickSort(arr, 0, arr.length);
        else if (sortSelected == SortSelected.RADIX_SORT)
            RadixSort.radixSort(arr);
        else
            Arrays.sort(arr);
        return sortSelected;
    }

    public static <T extends Comparable<T>> SortSelected sort(T[] arr)
    {
        SortSelected sortSelected = algorithmFor(arr);
        if (sortSelected == SortSelected.QUICK_SORT)
            QuickSort.quickSort(arr, 0, arr.length);
        else
            Arrays.sort(arr);
        return sortSelected;
    }

    public static <T> SortSelected sortByDoubleKey(
            T[] arr,
            ToDoubleFunction<? super T> keyGetter)
    {
        SortSelected sortSelected = algorithmForDoubleKey(arr, keyGetter);
        if (sortSelected == SortSelected.RADIX_SORT)
            RadixSort.radixSortByDoubleKey(arr, keyGetter);
        else
            Arrays.sort(arr, Comparator.comparingDouble(keyGetter));
        return sortSelected;
    }

    public static <T> SortSelected sortByLongKey(
            T[] arr,
            ToLongFunction<? super T> keyGetter)
    {
        SortSelected sortSelected = algorithmForLongKey(arr, keyGetter);
        if (sortSelected == SortSelected.RADIX_SORT)
            RadixSort.radixSortByLongKey(arr, keyGetter);
        else
            Arrays.sort(arr, Comparator.comparingLong(keyGetter));
        return sortSelected;
    }

    private static IntegerSelection selectIntegerArray(int[] arr)
    {
        if (arr.length <= ARRAYS_SORT_CUTOFF)
            return new IntegerSelection(SortSelected.ARRAYS_SORT, 0, 0);

        SampleProfile<Integer> sample = inspectSample(
                arr.length, index -> arr[index], Integer::compare);
        if (shouldUseArraysSort(sample))
            return new IntegerSelection(SortSelected.ARRAYS_SORT, 0, 0);

        long sampledRange = (long) sample.max - sample.min + 1;
        if (!BucketSort.shouldUseBuckets(arr.length, sampledRange))
            return integerFallback(arr.length, sample);

        int min = sample.min;
        int max = sample.max;
        for (int value : arr)
        {
            if (value < min)
                min = value;
            else if (value > max)
                max = value;
        }

        long range = (long) max - min + 1;
        if (!BucketSort.shouldUseBuckets(arr.length, range))
            return integerFallback(arr.length, sample);
        return new IntegerSelection(SortSelected.BUCKET_SORT, min, max);
    }

    private static IntegerSelection selectIntegerArray(Integer[] arr)
    {
        if (arr.length <= ARRAYS_SORT_CUTOFF)
            return new IntegerSelection(SortSelected.ARRAYS_SORT, 0, 0);

        SampleProfile<Integer> sample = inspectSample(
                arr.length, index -> arr[index], Integer::compare);
        if (shouldUseArraysSort(sample))
            return new IntegerSelection(SortSelected.ARRAYS_SORT, 0, 0);

        long sampledRange = (long) sample.max - sample.min + 1;
        if (!BucketSort.shouldUseBuckets(arr.length, sampledRange))
            return integerFallback(arr.length, sample);

        int min = sample.min;
        int max = sample.max;
        for (int value : arr)
        {
            if (value < min)
                min = value;
            else if (value > max)
                max = value;
        }

        long range = (long) max - min + 1;
        if (!BucketSort.shouldUseBuckets(arr.length, range))
            return integerFallback(arr.length, sample);
        return new IntegerSelection(SortSelected.BUCKET_SORT, min, max);
    }

    private static IntegerSelection integerFallback(int length, SampleProfile<Integer> sample)
    {
        SortSelected selectedSort = length >= INTEGER_RADIX_CUTOFF
                && sample.random
                ? SortSelected.RADIX_SORT
                : SortSelected.ARRAYS_SORT;
        return new IntegerSelection(selectedSort, 0, 0);
    }

    private static <T> SortSelected selectComparableArray(
            int length,
            IntFunction<T> valueAt,
            Comparator<? super T> comparator,
            int radixCutoff)
    {
        if (length <= ARRAYS_SORT_CUTOFF)
            return SortSelected.ARRAYS_SORT;

        SampleProfile<T> sample = inspectSample(length, valueAt, comparator);
        if (length >= radixCutoff && sample.random)
            return SortSelected.RADIX_SORT;
        if (sample.sorted || sample.allEqual || !sample.heavyDuplicates)
            return SortSelected.ARRAYS_SORT;
        return SortSelected.QUICK_SORT;
    }

    private static <T> SortSelected selectNumericKeyArray(
            int length,
            IntFunction<T> valueAt,
            Comparator<? super T> comparator)
    {
        if (length < OBJECT_KEY_RADIX_CUTOFF)
            return SortSelected.ARRAYS_SORT;

        SampleProfile<T> sample = inspectSample(length, valueAt, comparator);
        return sample.random ? SortSelected.RADIX_SORT : SortSelected.ARRAYS_SORT;
    }

    private static boolean shouldUseArraysSort(SampleProfile<Integer> sample)
    {
        return sample.sorted
                || sample.allEqual
                || (sample.reversed && !sample.heavyDuplicates);
    }

    private static <T> SampleProfile<T> inspectSample(
            int length,
            IntFunction<T> valueAt,
            Comparator<? super T> comparator)
    {
        int step = Math.max(1, length / 32);
        int sampleCount = Math.min(32, length);

        List<T> distinctValues = new ArrayList<T>();
        T min = null;
        T max = null;
        T previous = null;
        boolean sorted = true;
        boolean reversed = true;
        boolean allEqual = true;
        int inversions = 0;

        for (int sampleIndex = 0; sampleIndex < sampleCount; ++sampleIndex)
        {
            int index = sampleIndex == sampleCount - 1 && length > sampleCount
                    ? length - 1
                    : sampleIndex * step;

            T value = valueAt.apply(index);
            if (sampleIndex == 0)
            {
                min = value;
                max = value;
            }
            else
            {
                int order = comparator.compare(previous, value);
                sorted &= order <= 0;
                reversed &= order >= 0;
                allEqual &= order == 0;
                if (order > 0)
                    ++inversions;
                if (comparator.compare(value, min) < 0)
                    min = value;
                if (comparator.compare(value, max) > 0)
                    max = value;
            }

            boolean alreadyCounted = false;
            for (T distinctValue : distinctValues)
            {
                if (comparator.compare(value, distinctValue) == 0)
                {
                    alreadyCounted = true;
                    break;
                }
            }
            if (!alreadyCounted)
                distinctValues.add(value);

            previous = value;
        }

        // At least half of the sample must repeat a comparison-equal value.
        boolean heavyDuplicates = distinctValues.size() * 2 <= sampleCount;
        boolean random = sampleCount == 32
                && inversions >= 11
                && inversions <= 21
                && !heavyDuplicates;
        return new SampleProfile<T>(
                min, max, sorted, reversed, allEqual, heavyDuplicates, random);
    }

    private static final class IntegerSelection
    {
        private final SortSelected sortSelected;
        private final int min;
        private final int max;

        private IntegerSelection(SortSelected sortSelected, int min, int max)
        {
            this.sortSelected = sortSelected;
            this.min = min;
            this.max = max;
        }
    }

    private static final class SampleProfile<T>
    {
        private final T min;
        private final T max;
        private final boolean sorted;
        private final boolean reversed;
        private final boolean allEqual;
        private final boolean heavyDuplicates;
        private final boolean random;

        private SampleProfile(
                T min,
                T max,
                boolean sorted,
                boolean reversed,
                boolean allEqual,
                boolean heavyDuplicates,
                boolean random)
        {
            this.min = min;
            this.max = max;
            this.sorted = sorted;
            this.reversed = reversed;
            this.allEqual = allEqual;
            this.heavyDuplicates = heavyDuplicates;
            this.random = random;
        }
    }
}
