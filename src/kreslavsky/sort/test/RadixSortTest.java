package kreslavsky.sort.test;

import kreslavsky.sort.RadixSort;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

public class RadixSortTest {

    @Test
    void radixSort_Integers()
    {
        Integer[] sorted = {1, 2, 3, 4, 5};
        Integer[][] testArrays = {sorted.clone(),
                {5, 4, 3, 2, 1},
                {2, 4, 5, 3, 1}};

        for (int i = 0; i < testArrays.length; i++)
        {
            RadixSort.radixSort(testArrays[i], RadixSort.INTEGER);
            assertArrayEquals(testArrays[i], sorted);
        }
    }

    @Test
    void radixSort_Strings()
    {
        String[] sorted = {"aa", "bb", "cc", "dd", "ee"};
        String[][] testArrays = {sorted.clone(),
                {"ee", "dd", "cc", "bb", "aa"},
                {"bb", "dd", "ee", "cc", "aa"}};

        for (int i = 0; i < testArrays.length; i++)
        {
            RadixSort.radixSort(testArrays[i], RadixSort.STRING);
            assertArrayEquals(testArrays[i], sorted);
        }
    }

    @Test
    void radixSort_Doubles()
    {
        Double[] sorted = {0.1, 0.2, 0.3, 0.4, 0.5};
        Double[][] testArrays = {sorted.clone(),
                {0.5, 0.4, 0.3, 0.2, 0.1},
                {0.2, 0.4, 0.5, 0.3, 0.1}};

        for (int i = 0; i < testArrays.length; i++)
        {
            RadixSort.radixSort(testArrays[i], RadixSort.DOUBLE);
            assertArrayEquals(testArrays[i], sorted);
        }
    }

    @Test
    void radixSort_PrimitiveArrays()
    {
        int[] ints = {5, -1, 3, 3, 0};
        RadixSort.radixSort(ints);
        assertArrayEquals(new int[] {-1, 0, 3, 3, 5}, ints);

        double[] doubles = {0.5, -1.0, 0.0, 0.5, -0.5};
        RadixSort.radixSort(doubles);
        assertArrayEquals(new double[] {-1.0, -0.5, 0.0, 0.5, 0.5}, doubles);
    }

    @Test
    void radixSort_DoublesMatchesJavaOrderWithSpecialValues()
    {
        double[] values = new double[128];
        Random random = new Random(42L);
        for (int i = 0; i < values.length; ++i)
            values[i] = random.nextGaussian() * 1000;
        values[0] = Double.NEGATIVE_INFINITY;
        values[1] = -0.0;
        values[2] = 0.0;
        values[3] = Double.POSITIVE_INFINITY;
        values[4] = Double.NaN;

        double[] expected = values.clone();
        Arrays.sort(expected);
        RadixSort.radixSort(values);
        assertArrayEquals(expected, values);
    }

    @Test
    void radixSort_BoxedDoublesMatchesJavaOrder()
    {
        Double[] values = new Double[128];
        Random random = new Random(43L);
        for (int i = 0; i < values.length; ++i)
            values[i] = random.nextGaussian() * 1000;
        values[0] = Double.NEGATIVE_INFINITY;
        values[1] = -0.0;
        values[2] = 0.0;
        values[3] = Double.POSITIVE_INFINITY;
        values[4] = Double.NaN;

        Double[] expected = values.clone();
        Arrays.sort(expected);
        RadixSort.radixSort(values);
        assertArrayEquals(expected, values);
    }

    @Test
    void radixSort_StringsWithPrefixesAndUnicodeMatchJavaOrder()
    {
        String[] values = new String[64];
        String prefix = "shared-prefix-that-is-longer-than-thirty-two-characters-";
        for (int i = 0; i < values.length; ++i)
        {
            if (i % 4 == 0)
                values[i] = prefix + String.format("%03d", values.length - i);
            else if (i % 4 == 1)
                values[i] = "\u0100" + (char) ('a' + i);
            else if (i % 4 == 2)
                values[i] = "a" + (char) (0xFF - i);
            else
                values[i] = "prefix-" + (char) ('a' + i);
        }

        String[] expected = values.clone();
        Arrays.sort(expected);
        RadixSort.radixSort(values);
        assertArrayEquals(expected, values);
    }

    @Test
    void radixSortByLongKeyIsStableForEqualKeys()
    {
        KeyedValue first = new KeyedValue(4);
        KeyedValue lower = new KeyedValue(-2);
        KeyedValue second = new KeyedValue(4);
        KeyedValue third = new KeyedValue(4);
        KeyedValue[] values = {first, lower, second, third};

        RadixSort.radixSortByLongKey(values, value -> value.key);

        assertArrayEquals(new KeyedValue[] {lower, first, second, third}, values);
    }

    private static final class KeyedValue
    {
        private final long key;

        private KeyedValue(long key)
        {
            this.key = key;
        }
    }
}
