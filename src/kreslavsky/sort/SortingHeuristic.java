package kreslavsky.sort;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.ToDoubleFunction;
import java.util.function.ToLongFunction;

public final class SortingHeuristic
{
    private static final int SAMPLE_SIZE = 16;
    private static final int INTEGER_RADIX_CUTOFF = 2000;
    private static final int DOUBLE_OBJECT_RADIX_CUTOFF = 500;
    private static final int DOUBLE_PRIMITIVE_RADIX_CUTOFF = 2000;
    private static final int STRING_RADIX_CUTOFF = 5000;
    private static final int OBJECT_KEY_RADIX_CUTOFF = 200;
    private static final int PRIMITIVE_BUCKET_CUTOFF = 32;
    private static final int BOXED_BUCKET_CUTOFF = 16;
    private static final long MAX_BUCKET_RANGE = 4_194_304L;
    private static final IntegerSelection ARRAYS_SELECTION =
            new IntegerSelection(SortSelected.ARRAYS_SORT, 0, 0);
    private static final IntegerSelection RADIX_SELECTION =
            new IntegerSelection(SortSelected.RADIX_SORT, 0, 0);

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
                arr.length, index -> arr[index], Double::compare, ArrayKind.PRIMITIVE_DOUBLE);
    }

    public static SortSelected algorithmFor(Double[] arr)
    {
        return selectComparableArray(
                arr.length, index -> arr[index], Double::compare, ArrayKind.BOXED_DOUBLE);
    }

    public static SortSelected algorithmFor(String[] arr)
    {
        return selectComparableArray(
                arr.length, index -> arr[index], String::compareTo, ArrayKind.STRING);
    }

    public static <T extends Comparable<T>> SortSelected algorithmFor(T[] arr)
    {
        return selectComparableArray(
                arr.length, index -> arr[index], Comparator.naturalOrder(), ArrayKind.OTHER);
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
        if (arr.length >= PRIMITIVE_BUCKET_CUTOFF
                && arr.length < INTEGER_RADIX_CUTOFF
                && isSampledIntegerRangeTooWide(
                        arr.length, Math.min(arr[0], arr[arr.length - 1]),
                        Math.max(arr[0], arr[arr.length - 1])))
        {
            Arrays.sort(arr);
            return SortSelected.ARRAYS_SORT;
        }

        IntegerSelection selection = selectIntegerArray(arr);
        if (selection.sortSelected == SortSelected.BUCKET_SORT)
            return BucketSort.bucketSortWithRange(arr, selection.min, selection.max);
        if (selection.sortSelected == SortSelected.RADIX_SORT)
            return RadixSort.radixSort(arr);
        Arrays.sort(arr);
        return SortSelected.ARRAYS_SORT;
    }

    public static SortSelected sort(Integer[] arr)
    {
        IntegerSelection selection = selectIntegerArray(arr);
        if (selection.sortSelected == SortSelected.BUCKET_SORT)
            return BucketSort.bucketSortWithRange(arr, selection.min, selection.max);
        if (selection.sortSelected == SortSelected.INSERTION_SORT)
            return InsertionSort.insertionSort(arr);
        if (selection.sortSelected == SortSelected.SELECTION_SORT)
            return SelectionSort.selectionSort(arr);
        if (selection.sortSelected == SortSelected.RADIX_SORT)
            return RadixSort.radixSort(arr, RadixSort.INTEGER);
        Arrays.sort(arr);
        return SortSelected.ARRAYS_SORT;
    }

    public static SortSelected sort(double[] arr)
    {
        SortSelected sortSelected = algorithmFor(arr);
        if (sortSelected == SortSelected.QUICK_SORT)
            return QuickSort.quickSort(arr);
        if (sortSelected == SortSelected.RADIX_SORT)
            return RadixSort.radixSort(arr);
        if (sortSelected == SortSelected.MERGE_SORT)
            return MergeSort.mergeSort(arr);
        if (sortSelected == SortSelected.TIM_SORT)
            return TimSort.timSort(arr);
        Arrays.sort(arr);
        return SortSelected.ARRAYS_SORT;
    }

    public static SortSelected sort(Double[] arr)
    {
        SortSelected sortSelected = algorithmFor(arr);
        if (sortSelected == SortSelected.RADIX_SORT)
            return RadixSort.radixSort(arr);
        return sortComparableArray(arr, sortSelected);
    }

    public static SortSelected sort(String[] arr)
    {
        SortSelected sortSelected = algorithmFor(arr);
        if (sortSelected == SortSelected.RADIX_SORT)
            return RadixSort.radixSort(arr);
        return sortComparableArray(arr, sortSelected);
    }

    public static <T extends Comparable<T>> SortSelected sort(T[] arr)
    {
        SortSelected sortSelected = algorithmFor(arr);
        return sortComparableArray(arr, sortSelected);
    }

    public static <T> SortSelected sortByDoubleKey(
            T[] arr,
            ToDoubleFunction<? super T> keyGetter)
    {
        SortSelected sortSelected = algorithmForDoubleKey(arr, keyGetter);
        if (sortSelected == SortSelected.RADIX_SORT)
            return RadixSort.radixSortByDoubleKey(arr, keyGetter);
        Arrays.sort(arr, Comparator.comparingDouble(keyGetter));
        return SortSelected.ARRAYS_SORT;
    }

    public static <T> SortSelected sortByLongKey(
            T[] arr,
            ToLongFunction<? super T> keyGetter)
    {
        SortSelected sortSelected = algorithmForLongKey(arr, keyGetter);
        if (sortSelected == SortSelected.RADIX_SORT)
            return RadixSort.radixSortByLongKey(arr, keyGetter);
        Arrays.sort(arr, Comparator.comparingLong(keyGetter));
        return SortSelected.ARRAYS_SORT;
    }

    private static IntegerSelection selectIntegerArray(int[] arr)
    {
        if (arr.length < PRIMITIVE_BUCKET_CUTOFF)
            return ARRAYS_SELECTION;

        if (arr.length < INTEGER_RADIX_CUTOFF && sampledIntegerRangeTooWide(arr))
            return ARRAYS_SELECTION;

        IntegerSample sample = inspectIntegerSample(arr.length, index -> arr[index]);
        if (useArraysForIntegerSample(sample))
            return ARRAYS_SELECTION;

        if (!isBucketSampleCandidate(arr.length, sample.min, sample.max))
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

        if (!isBucketRangeEligible(arr.length, (long) max - min + 1))
            return integerFallback(arr.length, sample);
        return new IntegerSelection(SortSelected.BUCKET_SORT, min, max);
    }

    private static boolean sampledIntegerRangeTooWide(int[] arr)
    {
        int step = Math.max(1, arr.length >>> 4);
        int min = arr[0];
        int max = min;
        int lastValue = arr[arr.length - 1];
        min = Math.min(min, lastValue);
        max = Math.max(max, lastValue);
        if (isSampledIntegerRangeTooWide(arr.length, min, max))
            return true;

        for (int sampleIndex = 1; sampleIndex < SAMPLE_SIZE - 1; ++sampleIndex)
        {
            int index = Math.min(sampleIndex * step, arr.length - 1);
            int value = arr[index];
            min = Math.min(min, value);
            max = Math.max(max, value);
            if (isSampledIntegerRangeTooWide(arr.length, min, max))
                return true;
        }
        return false;
    }

    private static boolean isSampledIntegerRangeTooWide(int length, int min, int max)
    {
        long range = (long) max - min + 1;
        return range > 8L * length || range > MAX_BUCKET_RANGE;
    }

    private static IntegerSelection selectIntegerArray(Integer[] arr)
    {
        SortSelected smallArraySort = smallComparableSort(arr, Integer::compare);
        if (smallArraySort != null)
            return new IntegerSelection(smallArraySort, 0, 0);

        IntegerSample sample = inspectIntegerSample(arr.length, index -> arr[index]);
        if (sample.allEqual)
            return ARRAYS_SELECTION;
        if (arr.length <= 200 && sample.inversions <= 1)
            return new IntegerSelection(SortSelected.INSERTION_SORT, 0, 0);
        if (useArraysForIntegerSample(sample))
            return ARRAYS_SELECTION;

        if (arr.length < BOXED_BUCKET_CUTOFF
                || !isBucketSampleCandidate(arr.length, sample.min, sample.max))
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

        if (!isBucketRangeEligible(arr.length, (long) max - min + 1))
            return integerFallback(arr.length, sample);
        return new IntegerSelection(SortSelected.BUCKET_SORT, min, max);
    }

    private static boolean useArraysForIntegerSample(IntegerSample sample)
    {
        return sample.sorted
                || sample.allEqual
                || (sample.reversed && !sample.heavyDuplicates);
    }

    private static boolean isBucketSampleCandidate(int length, int min, int max)
    {
        return isBucketRangeEligible(length, (long) max - min + 1);
    }

    private static boolean isBucketRangeEligible(int length, long range)
    {
        return range <= 8L * length
                && range <= MAX_BUCKET_RANGE
                && BucketSort.shouldUseBuckets(length, range);
    }

    private static IntegerSelection integerFallback(int length, IntegerSample sample)
    {
        return length >= INTEGER_RADIX_CUTOFF && sample.random
                ? RADIX_SELECTION
                : ARRAYS_SELECTION;
    }

    private static <T> SortSelected selectComparableArray(
            int length,
            IntFunction<T> valueAt,
            Comparator<? super T> comparator,
            ArrayKind kind)
    {
        SortSelected smallArraySort = smallComparableSort(length, valueAt, comparator);
        if (smallArraySort != null)
            return smallArraySort;

        SampleProfile<T> sample = inspectSample(length, valueAt, comparator);
        if (sample.allEqual || sample.sorted)
            return SortSelected.ARRAYS_SORT;

        if (kind == ArrayKind.PRIMITIVE_DOUBLE)
        {
            if (length >= 40 && length <= 1000 && !sample.heavyDuplicates
                    && (sample.fewRuns || sample.reversed))
                return SortSelected.TIM_SORT;
            if (length >= 30 && length <= 700 && sample.random && !sample.hasDuplicates)
                return SortSelected.MERGE_SORT;
            if (length >= DOUBLE_PRIMITIVE_RADIX_CUTOFF
                    && sample.random && !sample.hasDuplicates)
                return SortSelected.RADIX_SORT;
        }
        else if (kind == ArrayKind.BOXED_DOUBLE)
        {
            if (length >= 20 && length <= 200 && sample.fewRuns && !sample.hasDuplicates)
                return SortSelected.TIM_SORT;
            if (length >= 200 && length < DOUBLE_OBJECT_RADIX_CUTOFF
                    && sample.random && !sample.hasDuplicates)
                return SortSelected.MERGE_SORT;
            if (length >= DOUBLE_OBJECT_RADIX_CUTOFF
                    && sample.random && !sample.hasDuplicates)
                return SortSelected.RADIX_SORT;
        }
        else if (kind == ArrayKind.STRING
                && length >= STRING_RADIX_CUTOFF
                && sample.random && !sample.hasDuplicates)
        {
            return SortSelected.RADIX_SORT;
        }
        else if (length >= 20 && length <= 200
                && sample.fewRuns && !sample.hasDuplicates)
        {
            return SortSelected.TIM_SORT;
        }

        if (sample.heavyDuplicates)
            return SortSelected.QUICK_SORT;
        return SortSelected.ARRAYS_SORT;
    }

    private static <T> SortSelected smallComparableSort(
            T[] arr,
            Comparator<? super T> comparator)
    {
        return smallComparableSort(
                arr.length, index -> arr[index], comparator);
    }

    private static <T> SortSelected smallComparableSort(
            int length,
            IntFunction<T> valueAt,
            Comparator<? super T> comparator)
    {
        if (length <= 2)
            return SortSelected.ARRAYS_SORT;
        if (length == 3)
            return SortSelected.SELECTION_SORT;
        if (length <= 10 && comparator.compare(valueAt.apply(0), valueAt.apply(length - 1)) > 0)
            return SortSelected.SELECTION_SORT;
        if (length <= 15)
            return SortSelected.INSERTION_SORT;
        return null;
    }

    private static <T> SortSelected selectNumericKeyArray(
            int length,
            IntFunction<T> valueAt,
            Comparator<? super T> comparator)
    {
        if (length < OBJECT_KEY_RADIX_CUTOFF)
            return SortSelected.ARRAYS_SORT;
        SampleProfile<T> sample = inspectSample(length, valueAt, comparator);
        return sample.random && !sample.hasDuplicates
                ? SortSelected.RADIX_SORT
                : SortSelected.ARRAYS_SORT;
    }

    private static <T extends Comparable<T>> SortSelected sortComparableArray(
            T[] arr,
            SortSelected sortSelected)
    {
        if (sortSelected == SortSelected.INSERTION_SORT)
            return InsertionSort.insertionSort(arr);
        if (sortSelected == SortSelected.SELECTION_SORT)
            return SelectionSort.selectionSort(arr);
        if (sortSelected == SortSelected.QUICK_SORT)
            return QuickSort.quickSort(arr, 0, arr.length);
        if (sortSelected == SortSelected.MERGE_SORT)
            return MergeSort.mergeSort(arr, 0, arr.length);
        if (sortSelected == SortSelected.TIM_SORT)
            return TimSort.timSort(arr);
        Arrays.sort(arr);
        return SortSelected.ARRAYS_SORT;
    }

    private static IntegerSample inspectIntegerSample(
            int length,
            IntUnaryOperator valueAt)
    {
        int sampleCount = Math.min(SAMPLE_SIZE, length);
        int[] distinctValues = new int[SAMPLE_SIZE];
        int distinctCount = 0;
        int min = 0;
        int max = 0;
        int previous = 0;
        int inversions = 0;
        boolean sorted = true;
        boolean reversed = true;
        boolean allEqual = true;

        for (int sampleIndex = 0; sampleIndex < sampleCount; ++sampleIndex)
        {
            int value = valueAt.applyAsInt(sampleIndex(length, sampleIndex));
            if (sampleIndex == 0)
            {
                min = value;
                max = value;
            }
            else
            {
                sorted &= previous <= value;
                reversed &= previous >= value;
                allEqual &= previous == value;
                if (previous > value)
                    ++inversions;
                min = Math.min(min, value);
                max = Math.max(max, value);
            }

            boolean alreadyCounted = false;
            for (int i = 0; i < distinctCount; ++i)
            {
                if (distinctValues[i] == value)
                {
                    alreadyCounted = true;
                    break;
                }
            }
            if (!alreadyCounted)
                distinctValues[distinctCount++] = value;
            previous = value;
        }

        boolean heavyDuplicates = distinctCount * 2 <= sampleCount;
        return new IntegerSample(
                min,
                max,
                inversions,
                sorted,
                reversed,
                allEqual,
                heavyDuplicates,
                isRandom(inversions, heavyDuplicates));
    }

    private static <T> SampleProfile<T> inspectSample(
            int length,
            IntFunction<T> valueAt,
            Comparator<? super T> comparator)
    {
        int sampleCount = Math.min(SAMPLE_SIZE, length);
        List<T> distinctValues = new ArrayList<T>();
        T min = null;
        T max = null;
        T previous = null;
        int inversions = 0;
        boolean sorted = true;
        boolean reversed = true;
        boolean allEqual = true;

        for (int sampleIndex = 0; sampleIndex < sampleCount; ++sampleIndex)
        {
            T value = valueAt.apply(sampleIndex(length, sampleIndex));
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

        boolean hasDuplicates = distinctValues.size() < sampleCount;
        boolean heavyDuplicates = distinctValues.size() * 2 <= sampleCount;
        boolean fewRuns = inversions >= 1 && inversions <= 3;
        return new SampleProfile<T>(
                min,
                max,
                sorted,
                reversed,
                allEqual,
                hasDuplicates,
                heavyDuplicates,
                fewRuns,
                isRandom(inversions, heavyDuplicates));
    }

    private static int sampleIndex(int length, int sampleIndex)
    {
        int step = Math.max(1, length >>> 4);
        return sampleIndex == SAMPLE_SIZE - 1
                ? length - 1
                : Math.min(sampleIndex * step, length - 1);
    }

    private static boolean isRandom(int inversions, boolean heavyDuplicates)
    {
        return inversions >= 5 && inversions <= 11 && !heavyDuplicates;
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

    private static final class IntegerSample
    {
        private final int min;
        private final int max;
        private final int inversions;
        private final boolean sorted;
        private final boolean reversed;
        private final boolean allEqual;
        private final boolean heavyDuplicates;
        private final boolean random;

        private IntegerSample(
                int min,
                int max,
                int inversions,
                boolean sorted,
                boolean reversed,
                boolean allEqual,
                boolean heavyDuplicates,
                boolean random)
        {
            this.min = min;
            this.max = max;
            this.inversions = inversions;
            this.sorted = sorted;
            this.reversed = reversed;
            this.allEqual = allEqual;
            this.heavyDuplicates = heavyDuplicates;
            this.random = random;
        }
    }

    private static final class SampleProfile<T>
    {
        private final T min;
        private final T max;
        private final boolean sorted;
        private final boolean reversed;
        private final boolean allEqual;
        private final boolean hasDuplicates;
        private final boolean heavyDuplicates;
        private final boolean fewRuns;
        private final boolean random;

        private SampleProfile(
                T min,
                T max,
                boolean sorted,
                boolean reversed,
                boolean allEqual,
                boolean hasDuplicates,
                boolean heavyDuplicates,
                boolean fewRuns,
                boolean random)
        {
            this.min = min;
            this.max = max;
            this.sorted = sorted;
            this.reversed = reversed;
            this.allEqual = allEqual;
            this.hasDuplicates = hasDuplicates;
            this.heavyDuplicates = heavyDuplicates;
            this.fewRuns = fewRuns;
            this.random = random;
        }
    }

    private enum ArrayKind
    {
        PRIMITIVE_DOUBLE,
        BOXED_DOUBLE,
        STRING,
        OTHER
    }
}
