package kreslavsky.sort;

import java.util.Arrays;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

public class RadixSort
{
    private static final int DOUBLE_RADIX_BITS = 8;
    private static final int DOUBLE_RADIX = 1 << DOUBLE_RADIX_BITS;
    private static final int DOUBLE_MASK = DOUBLE_RADIX - 1;
    private static final int STRING_INSERTION_CUTOFF = 16;
    private static final int STRING_RADIX_DEPTH_LIMIT = 32;

    public interface Key<T>
    {
        int radix();                  //how many different digit values there are (digits go from 0 to radix - 1)
        int length(T item);           //how many digits this item's key has
        int digitAt(T item, int pos); //the digit at pos, where pos 0 is the most significant
    }

    public static <T> SortSelected radixSort(T[] arr, Key<T> key)
    {
        if (arr.length <= 1)
            return SortSelected.RADIX_SORT;

        int maxLength = 0;
        for (T item : arr)
            maxLength = Math.max(maxLength, key.length(item));

        @SuppressWarnings("unchecked")
        T[] buffer = arr.clone();
        int[] count = new int[key.radix() + 1];
        T[] source = arr;
        T[] destination = buffer;

        for (int pos = maxLength - 1; pos >= 0; --pos) //least significant digit first
        {
            countingSortByDigit(source, destination, key, pos, count);
            T[] swap = source;
            source = destination;
            destination = swap;
        }

        if (source != arr)
            System.arraycopy(source, 0, arr, 0, arr.length);
        return SortSelected.RADIX_SORT;
    }

    public static SortSelected radixSort(int[] arr)
    {
        if (arr.length <= 1)
            return SortSelected.RADIX_SORT;
        int[] buffer = new int[arr.length];
        int[] count = new int[257];
        int[] source = arr;
        int[] destination = buffer;
        for (int byteIndex = 0; byteIndex < 4; ++byteIndex)
        {
            java.util.Arrays.fill(count, 0);
            int shift = byteIndex * 8;
            for (int value : source)
                ++count[((value ^ Integer.MIN_VALUE) >>> shift) & 0xFF];
            for (int i = 1; i < count.length; ++i)
                count[i] += count[i - 1];
            for (int i = source.length - 1; i >= 0; --i)
            {
                int digit = ((source[i] ^ Integer.MIN_VALUE) >>> shift) & 0xFF;
                destination[--count[digit]] = source[i];
            }
            int[] swap = source;
            source = destination;
            destination = swap;
        }
        if (source != arr)
            System.arraycopy(source, 0, arr, 0, arr.length);
        return SortSelected.RADIX_SORT;
    }

    public static SortSelected radixSort(double[] arr)
    {
        if (arr.length <= 1)
            return SortSelected.RADIX_SORT;

        long[] source = new long[arr.length];
        long[] destination = new long[arr.length];
        for (int i = 0; i < arr.length; ++i)
            source[i] = toSortableLong(arr[i]);

        int[] count = new int[DOUBLE_RADIX];
        for (int byteIndex = 0; byteIndex < 8; ++byteIndex)
        {
            Arrays.fill(count, 0);
            int shift = byteIndex * DOUBLE_RADIX_BITS;
            for (long value : source)
                ++count[(int) ((value >>> shift) & DOUBLE_MASK)];

            int firstBucket = (int) ((source[0] >>> shift) & DOUBLE_MASK);
            if (count[firstBucket] == arr.length)
                continue;

            int total = 0;
            for (int i = 0; i < count.length; ++i)
            {
                int frequency = count[i];
                count[i] = total;
                total += frequency;
            }

            for (long value : source)
            {
                int digit = (int) ((value >>> shift) & DOUBLE_MASK);
                destination[count[digit]++] = value;
            }

            long[] swap = source;
            source = destination;
            destination = swap;
        }
        for (int i = 0; i < arr.length; ++i)
            arr[i] = fromSortableLong(source[i]);
        return SortSelected.RADIX_SORT;
    }

    public static SortSelected radixSort(Double[] arr)
    {
        return radixSortByDoubleKey(arr, value -> value);
    }

    public static <T> SortSelected radixSortByDoubleKey(
            T[] arr,
            ToDoubleFunction<? super T> keyGetter)
    {
        if (arr.length <= 1)
            return SortSelected.RADIX_SORT;

        long[] sourceKeys = new long[arr.length];
        for (int i = 0; i < arr.length; ++i)
            sourceKeys[i] = toSortableLong(keyGetter.applyAsDouble(arr[i]));
        radixSortReferences(arr, sourceKeys);
        return SortSelected.RADIX_SORT;
    }

    public static <T> SortSelected radixSortByLongKey(
            T[] arr,
            ToLongFunction<? super T> keyGetter)
    {
        if (arr.length <= 1)
            return SortSelected.RADIX_SORT;

        long[] sourceKeys = new long[arr.length];
        for (int i = 0; i < arr.length; ++i)
            sourceKeys[i] = keyGetter.applyAsLong(arr[i]) ^ Long.MIN_VALUE;
        radixSortReferences(arr, sourceKeys);
        return SortSelected.RADIX_SORT;
    }

    private static <T> void radixSortReferences(T[] arr, long[] sourceKeys)
    {
        long[] destinationKeys = new long[arr.length];
        T[] sourceValues = arr;
        T[] destinationValues = arr.clone();

        int[] count = new int[DOUBLE_RADIX];
        for (int byteIndex = 0; byteIndex < 8; ++byteIndex)
        {
            Arrays.fill(count, 0);
            int shift = byteIndex * DOUBLE_RADIX_BITS;
            for (long value : sourceKeys)
                ++count[(int) ((value >>> shift) & DOUBLE_MASK)];

            int firstBucket = (int) ((sourceKeys[0] >>> shift) & DOUBLE_MASK);
            if (count[firstBucket] == arr.length)
                continue;

            int total = 0;
            for (int i = 0; i < count.length; ++i)
            {
                int frequency = count[i];
                count[i] = total;
                total += frequency;
            }

            for (int i = 0; i < arr.length; ++i)
            {
                long key = sourceKeys[i];
                int digit = (int) ((key >>> shift) & DOUBLE_MASK);
                int destinationIndex = count[digit]++;
                destinationKeys[destinationIndex] = key;
                destinationValues[destinationIndex] = sourceValues[i];
            }

            long[] keySwap = sourceKeys;
            sourceKeys = destinationKeys;
            destinationKeys = keySwap;
            T[] valueSwap = sourceValues;
            sourceValues = destinationValues;
            destinationValues = valueSwap;
        }

        if (sourceValues != arr)
            System.arraycopy(sourceValues, 0, arr, 0, arr.length);
    }

    public static SortSelected radixSort(String[] arr)
    {
        if (arr.length <= STRING_INSERTION_CUTOFF)
        {
            Arrays.sort(arr);
            return SortSelected.ARRAYS_SORT;
        }

        int radix = isLatin1(arr) ? 256 : 65536;
        StringWorkspace workspace = new StringWorkspace(radix);
        String[] auxiliary = new String[arr.length];
        msdSortStrings(arr, auxiliary, 0, arr.length - 1, 0, workspace);
        return SortSelected.RADIX_SORT;
    }

    private static long toSortableLong(double value)
    {
        long bits = Double.doubleToLongBits(value);
        return bits ^ ((bits >> 63) | Long.MIN_VALUE);
    }

    private static double fromSortableLong(long value)
    {
        long mask = ((value ^ Long.MIN_VALUE) >> 63) | Long.MIN_VALUE;
        return Double.longBitsToDouble(value ^ mask);
    }

    private static boolean isLatin1(String[] arr)
    {
        for (String value : arr)
        {
            for (int i = 0; i < value.length(); ++i)
            {
                if (value.charAt(i) > 0xFF)
                    return false;
            }
        }
        return true;
    }

    private static void msdSortStrings(
            String[] arr,
            String[] auxiliary,
            int low,
            int high,
            int depth,
            StringWorkspace workspace)
    {
        if (high - low + 1 <= STRING_INSERTION_CUTOFF)
        {
            insertionSortStrings(arr, low, high, depth);
            return;
        }
        if (depth >= STRING_RADIX_DEPTH_LIMIT)
        {
            Arrays.sort(arr, low, high + 1);
            return;
        }

        int[] count = workspace.histogramAt(depth);
        Arrays.fill(count, 0);
        for (int i = low; i <= high; ++i)
        {
            int character = depth < arr[i].length() ? arr[i].charAt(depth) : -1;
            ++count[character + 2];
        }
        for (int i = 0; i <= workspace.radix; ++i)
            count[i + 1] += count[i];

        for (int i = low; i <= high; ++i)
        {
            int character = depth < arr[i].length() ? arr[i].charAt(depth) : -1;
            auxiliary[count[character + 1]++] = arr[i];
        }
        System.arraycopy(auxiliary, 0, arr, low, high - low + 1);

        for (int character = 0; character < workspace.radix; ++character)
        {
            int childLow = low + count[character];
            int childHigh = low + count[character + 1] - 1;
            if (childHigh > childLow)
                msdSortStrings(arr, auxiliary, childLow, childHigh, depth + 1, workspace);
        }
    }

    private static void insertionSortStrings(String[] arr, int low, int high, int depth)
    {
        for (int i = low + 1; i <= high; ++i)
        {
            String value = arr[i];
            int j = i - 1;
            while (j >= low && compareFrom(arr[j], value, depth) > 0)
            {
                arr[j + 1] = arr[j];
                --j;
            }
            arr[j + 1] = value;
        }
    }

    private static int compareFrom(String left, String right, int depth)
    {
        int sharedLength = Math.min(left.length(), right.length());
        for (int i = depth; i < sharedLength; ++i)
        {
            char leftCharacter = left.charAt(i);
            char rightCharacter = right.charAt(i);
            if (leftCharacter != rightCharacter)
                return leftCharacter - rightCharacter;
        }
        return left.length() - right.length();
    }

    private static final class StringWorkspace
    {
        private final int radix;
        private final int[][] histograms = new int[STRING_RADIX_DEPTH_LIMIT][];

        private StringWorkspace(int radix)
        {
            this.radix = radix;
        }

        private int[] histogramAt(int depth)
        {
            if (histograms[depth] == null)
                histograms[depth] = new int[radix + 2];
            return histograms[depth];
        }
    }

    private static <T> int digitOf(T item, Key<T> key, int pos)
    {
        //shift real digits up by 1 so 0 can mean "ran out of digits", which makes shorter keys sort first
        return (pos < key.length(item)) ? key.digitAt(item, pos) + 1 : 0;
    }

    private static <T> void countingSortByDigit(T[] arr, T[] output, Key<T> key, int pos, int[] count)
    {
        java.util.Arrays.fill(count, 0);

        for (T item : arr)
            ++count[digitOf(item, key, pos)];

        for (int d = 1; d < count.length; ++d)
            count[d] += count[d - 1];

        for (int i = arr.length - 1; i >= 0; --i) //backwards keeps each pass stable
        {
            int digit = digitOf(arr[i], key, pos);
            --count[digit];
            output[count[digit]] = arr[i];
        }
    }

    public static <T> Key<T> byInt(ToIntFunction<T> getter)
    {
        return new Key<T>()
        {
            public int radix()
            {
                return 256;
            }

            public int length(T item)
            {
                return 4; //4 bytes
            }

            public int digitAt(T item, int pos)
            {
                //flipping the sign bit makes negatives sort before positives
                return ((getter.applyAsInt(item) ^ Integer.MIN_VALUE) >>> (24 - 8 * pos)) & 0xFF;
            }
        };
    }

    public static <T> Key<T> byLong(ToLongFunction<T> getter)
    {
        return new Key<T>()
        {
            public int radix()
            {
                return 256;
            }

            public int length(T item)
            {
                return 8;
            }

            public int digitAt(T item, int pos)
            {
                return (int)(((getter.applyAsLong(item) ^ Long.MIN_VALUE) >>> (56 - 8 * pos)) & 0xFF);
            }
        };
    }

    public static <T> Key<T> byDouble(ToDoubleFunction<T> getter)
    {
        return new Key<T>()
        {
            public int radix()
            {
                return 256;
            }

            public int length(T item)
            {
                return 8;
            }

            public int digitAt(T item, int pos)
            {
                long bits = Double.doubleToLongBits(getter.applyAsDouble(item));
                long fixed = (bits < 0) ? ~bits : bits ^ Long.MIN_VALUE; //same bit fix as the double version
                return (int)((fixed >>> (56 - 8 * pos)) & 0xFF);
            }
        };
    }

    public static <T> Key<T> byString(Function<T, String> getter)
    {
        return new Key<T>()
        {
            public int radix()
            {
                return 65536; //a Java char has 65536 possible values
            }

            public int length(T item)
            {
                return getter.apply(item).length();
            }

            public int digitAt(T item, int pos)
            {
                return getter.apply(item).charAt(pos);
            }
        };
    }

    public static final Key<Integer> INTEGER = byInt(x -> x);
    public static final Key<Long> LONG = byLong(x -> x);
    public static final Key<Double> DOUBLE = byDouble(x -> x);
    public static final Key<String> STRING = byString(x -> x);
}
