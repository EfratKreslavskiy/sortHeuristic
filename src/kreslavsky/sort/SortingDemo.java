package kreslavsky.sort;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public final class SortingDemo
{
    private static final Color BACKGROUND = new Color(239, 242, 238);
    private static final Color PANEL = Color.WHITE;
    private static final Color NAVY = new Color(38, 57, 69);
    private static final Color MUTED = new Color(94, 108, 112);
    private static final Color ACCENT = new Color(54, 106, 101);
    private static final int WARMUP_RUNS = 20;
    private static final int MEASUREMENTS = 20;

    private final JFrame frame = new JFrame("Sorting Heuristic | Demonstration");
    private final JComboBox<DemoCase> examples = new JComboBox<DemoCase>(createExamples());
    private final JCheckBox customInput = new JCheckBox("Use my custom integer array");
    private final JCheckBox randomInput = new JCheckBox("Generate a random array of any supported type");
    private final JSpinner randomLength = new JSpinner(
            new SpinnerNumberModel(10000, 500, 20000, 500));
    private final JTextArea inputArea = textArea(7);
    private final JTextArea outputArea = textArea(14);
    private final JLabel exampleDescription = label("", 13, MUTED);
    private final JLabel algorithmValue = metricValue("—");
    private final JLabel heuristicTimeValue = metricValue("—");
    private final JLabel builtInTimeValue = metricValue("—");
    private final JLabel comparisonValue = metricValue("—");
    private final JLabel status = label("Choose an example or enter your own integers.", 12, MUTED);
    private final JButton runButton = new JButton("Run comparison");

    private SortingDemo()
    {
        configureFrame();
        frame.setContentPane(buildContent());
        updateExampleDescription();
        examples.addActionListener(event -> updateExampleDescription());
        customInput.addActionListener(event -> {
            if (customInput.isSelected())
                randomInput.setSelected(false);
            updateExampleDescription();
        });
        randomInput.addActionListener(event -> {
            if (randomInput.isSelected())
                customInput.setSelected(false);
            updateExampleDescription();
        });
        runButton.addActionListener(event -> runComparison());
        runButton.setBackground(ACCENT);
        runButton.setForeground(new Color(25, 54, 56));
        runButton.setFocusPainted(false);
        runButton.setFont(runButton.getFont().deriveFont(Font.BOLD));
        runButton.setOpaque(true);
        runButton.setContentAreaFilled(true);
        runButton.setBorderPainted(true);
        runButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        runButton.setBackground(new Color(190, 220, 210));
    }

    public static void main(String[] args)
    {
        try
        {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Could not initialize the desktop look and feel.", exception);
        }
        javax.swing.SwingUtilities.invokeLater(() -> new SortingDemo().frame.setVisible(true));
    }

    private void configureFrame()
    {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(900, 680));
        frame.setSize(1120, 780);
        frame.setLocationRelativeTo(null);
    }

    private JPanel buildContent()
    {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        root.setBackground(BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridLayout(1, 2, 18, 0));
        columns.setOpaque(false);
        columns.add(buildInputPanel());
        columns.add(buildResultsPanel());
        root.add(columns, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(status, BorderLayout.CENTER);
        footer.add(runButton, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildHeader()
    {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(225, 238, 237));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(207, 225, 223)),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)));
        JLabel title = label("Sorting Heuristic", 25, NAVY);
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        JLabel subtitle = label(
                "Compare the repository heuristic with Java's Arrays.sort on the same input.",
                14,
                MUTED);
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 5));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);
        header.add(text, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildInputPanel()
    {
        JPanel panel = card();
        panel.setLayout(new BorderLayout(0, 12));
        panel.add(sectionTitle("Input"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        JPanel choose = new JPanel(new BorderLayout(0, 6));
        choose.setOpaque(false);
        choose.add(label("Demonstration case", 12, MUTED), BorderLayout.NORTH);
        choose.add(examples, BorderLayout.CENTER);
        choose.add(exampleDescription, BorderLayout.SOUTH);

        JPanel edit = new JPanel(new BorderLayout(0, 6));
        edit.setOpaque(false);
        customInput.setOpaque(false);
        customInput.setForeground(NAVY);
        randomInput.setOpaque(false);
        randomInput.setForeground(NAVY);
        JPanel inputOptions = new JPanel(new GridLayout(2, 1, 0, 3));
        inputOptions.setOpaque(false);
        inputOptions.add(customInput);
        JPanel randomOptions = new JPanel(new BorderLayout(8, 0));
        randomOptions.setOpaque(false);
        randomOptions.add(randomInput, BorderLayout.CENTER);
        JPanel sizeControl = new JPanel(new BorderLayout(4, 0));
        sizeControl.setOpaque(false);
        sizeControl.add(label("Size", 11, MUTED), BorderLayout.WEST);
        sizeControl.add(randomLength, BorderLayout.CENTER);
        randomOptions.add(sizeControl, BorderLayout.EAST);
        inputOptions.add(randomOptions);
        edit.add(inputOptions, BorderLayout.NORTH);
        inputArea.setText("8, -3, 5, 1, 0, 12, -9");
        edit.add(new JScrollPane(inputArea), BorderLayout.CENTER);
        edit.add(label("Enter integers separated by commas or spaces.", 11, MUTED),
                BorderLayout.SOUTH);

        content.add(choose, BorderLayout.NORTH);
        content.add(edit, BorderLayout.CENTER);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildResultsPanel()
    {
        JPanel panel = card();
        panel.setLayout(new BorderLayout(0, 12));
        panel.add(sectionTitle("Results"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(2, 2, 10, 10));
        metrics.setOpaque(false);
        metrics.add(metricCard("Faster sorting method", algorithmValue, new Color(226, 240, 236)));
        metrics.add(metricCard("Heuristic median per run", heuristicTimeValue,
                new Color(221, 237, 232)));
        metrics.add(metricCard("Arrays.sort median per run", builtInTimeValue,
                new Color(222, 234, 246)));
        metrics.add(metricCard("Which is faster?", comparisonValue,
                new Color(247, 232, 211)));
        content.add(metrics, BorderLayout.NORTH);

        JPanel output = new JPanel(new BorderLayout(0, 6));
        output.setOpaque(false);
        JPanel outputHeader = new JPanel(new BorderLayout(0, 4));
        outputHeader.setOpaque(false);
        outputHeader.add(label("Sorted output", 12, MUTED), BorderLayout.NORTH);
        outputHeader.add(label(
                "20 warmups, then 20 measurements; copying is excluded. "
                        + "Both medians use the same unit; lower time is faster.",
                11,
                MUTED),
                BorderLayout.SOUTH);
        output.add(outputHeader, BorderLayout.NORTH);
        outputArea.setEditable(false);
        outputArea.setText("Sorted results will appear here.");
        output.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        content.add(output, BorderLayout.CENTER);

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private void runComparison()
    {
        final Object source;
        try
        {
            if (randomInput.isSelected())
            {
                source = randomArray((Integer) randomLength.getValue());
                inputArea.setText(formatArray(source));
                inputArea.setCaretPosition(0);
                exampleDescription.setText(
                        "Generated " + typeName(source) + " with " + arrayLength(source) + " values.");
            }
            else if (customInput.isSelected())
                source = parseCustomIntegers(inputArea.getText());
            else
                source = ((DemoCase) examples.getSelectedItem()).newInput();
        }
        catch (IllegalArgumentException exception)
        {
            JOptionPane.showMessageDialog(
                    frame, exception.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        runButton.setEnabled(false);
        status.setText("Warming up and benchmarking…");
        outputArea.setText("");
        new SwingWorker<BenchmarkResult, Void>()
        {
            @Override
            protected BenchmarkResult doInBackground()
            {
                return benchmark(source);
            }

            @Override
            protected void done()
            {
                runButton.setEnabled(true);
                try
                {
                    BenchmarkResult result = get();
                    algorithmValue.setText(formatSortName(result.selected));
                    long largestTime = Math.max(result.heuristicMedian, result.builtInMedian);
                    heuristicTimeValue.setText(result.heuristicMeasured
                            ? formatTime(result.heuristicMedian, largestTime)
                            : "N/A");
                    builtInTimeValue.setText(formatTime(result.builtInMedian, largestTime));
                    comparisonValue.setText(result.heuristicMeasured
                            ? formatSpeed(result.heuristicMedian, result.builtInMedian)
                            : "N/A");
                    outputArea.setText(result.sortedOutput);
                    status.setText(result.heuristicMeasured
                            ? "Median of 20 timed runs after 20 warmups per sorter."
                            : "The heuristic selected Arrays.sort; a separate heuristic comparison is not applicable.");
                }
                catch (Exception exception)
                {
                    Throwable cause = exception.getCause() == null ? exception : exception.getCause();
                    status.setText("The comparison could not be completed.");
                    JOptionPane.showMessageDialog(
                            frame, cause.getMessage(), "Sorting error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private BenchmarkResult benchmark(Object source)
    {
        SortSelected heuristicChoice = selectedByHeuristic(source);
        if (heuristicChoice == SortSelected.ARRAYS_SORT)
            return benchmarkArraysOnly(source);

        for (int run = 0; run < WARMUP_RUNS; ++run)
        {
            Object heuristicWarmup = copyArray(source);
            Object builtInWarmup = copyArray(source);
            if ((run & 1) == 0)
            {
                heuristicSort(heuristicWarmup);
                builtInSort(builtInWarmup);
            }
            else
            {
                builtInSort(builtInWarmup);
                heuristicSort(heuristicWarmup);
            }
        }

        Object expected = copyArray(source);
        builtInSort(expected);
        System.gc();
        long[] heuristicTimes = new long[MEASUREMENTS];
        long[] builtInTimes = new long[MEASUREMENTS];
        SortSelected selected = SortSelected.ARRAYS_SORT;
        Object heuristicResult = null;

        for (int run = 0; run < MEASUREMENTS; ++run)
        {
            boolean heuristicFirst = (run & 1) == 0;
            Measurement first = measure(source, heuristicFirst);
            Measurement second = measure(source, !heuristicFirst);
            Measurement heuristic = heuristicFirst ? first : second;
            Measurement builtIn = heuristicFirst ? second : first;

            heuristicTimes[run] = heuristic.elapsedNanos;
            builtInTimes[run] = builtIn.elapsedNanos;
            if (run == 0)
            {
                selected = heuristic.selected;
                heuristicResult = heuristic.firstResult;
            }
            if (!sameArray(heuristic.firstResult, expected)
                    || !sameArray(builtIn.firstResult, expected))
                throw new IllegalStateException("A sorter produced output different from Arrays.sort.");
        }

        long heuristicMedian = median(heuristicTimes);
        long builtInMedian = median(builtInTimes);
        SortSelected fasterMethod = heuristicMedian <= builtInMedian
                ? selected
                : SortSelected.ARRAYS_SORT;
        return new BenchmarkResult(
                fasterMethod,
                heuristicMedian,
                builtInMedian,
                formatArray(heuristicResult),
                true);
    }

    private BenchmarkResult benchmarkArraysOnly(Object source)
    {
        for (int run = 0; run < WARMUP_RUNS; ++run)
            builtInSort(copyArray(source));

        Object expected = copyArray(source);
        builtInSort(expected);
        System.gc();
        long[] times = new long[MEASUREMENTS];
        Object sortedResult = null;
        for (int run = 0; run < MEASUREMENTS; ++run)
        {
            Measurement measurement = measure(source, false);
            times[run] = measurement.elapsedNanos;
            if (run == 0)
                sortedResult = measurement.firstResult;
            if (!sameArray(measurement.firstResult, expected))
                throw new IllegalStateException("Arrays.sort produced unexpected output.");
        }
        return new BenchmarkResult(
                SortSelected.ARRAYS_SORT,
                -1,
                median(times),
                formatArray(sortedResult),
                false);
    }

    private static SortSelected selectedByHeuristic(Object array)
    {
        if (array instanceof int[])
            return SortingHeuristic.algorithmFor((int[]) array);
        if (array instanceof double[])
            return SortingHeuristic.algorithmFor((double[]) array);
        if (array instanceof Integer[])
            return SortingHeuristic.algorithmFor((Integer[]) array);
        if (array instanceof Double[])
            return SortingHeuristic.algorithmFor((Double[]) array);
        return SortingHeuristic.algorithmFor((String[]) array);
    }

    private Measurement measure(Object source, boolean useHeuristic)
    {
        int length = arrayLength(source);
        int batchSize = length <= 100 ? 1000 : length <= 1000 ? 10 : 1;
        Object[] copies = new Object[batchSize];
        for (int index = 0; index < batchSize; ++index)
            copies[index] = copyArray(source);

        Object firstResult = null;
        SortSelected selected = SortSelected.ARRAYS_SORT;
        long start = System.nanoTime();
        for (int index = 0; index < batchSize; ++index)
        {
            Object copy = copies[index];
            SortSelected actual = useHeuristic ? heuristicSort(copy) : builtInSort(copy);
            if (index == 0)
            {
                firstResult = copy;
                selected = actual;
            }
        }
        long elapsed = (System.nanoTime() - start) / batchSize;
        return new Measurement(elapsed, firstResult, selected);
    }

    private void updateExampleDescription()
    {
        boolean usingCustom = customInput.isSelected();
        boolean usingRandom = randomInput.isSelected();
        examples.setEnabled(!usingCustom && !usingRandom);
        randomLength.setEnabled(usingRandom);
        inputArea.setEditable(usingCustom);
        if (usingCustom)
        {
            exampleDescription.setText("Custom input is sorted as a primitive integer array.");
            return;
        }
        if (usingRandom)
        {
            exampleDescription.setText(
                    "Each run randomly chooses int[], Integer[], double[], Double[], or String[].");
            inputArea.setText("A new random array will appear here after you run the comparison.");
            return;
        }

        DemoCase selected = (DemoCase) examples.getSelectedItem();
        Object values = selected.newInput();
        inputArea.setText(formatArray(values));
        inputArea.setCaretPosition(0);
        exampleDescription.setText(
                selected.description + "  " + typeName(values) + " · " + arrayLength(values) + " values");
    }

    private static DemoCase[] createExamples()
    {
        return new DemoCase[] {
                new DemoCase("Dense random integers — Bucket Sort",
                        "A compact value range exercises Bucket Sort.",
                        () -> randomIntegers(10000, 32, 101L)),
                new DemoCase("Wide random integers — Radix Sort",
                        "Wide-range primitive integers exercise Radix Sort.",
                        () -> randomIntArray(10000, 102L)),
                new DemoCase("Nearly sorted boxed integers — Insertion Sort",
                        "One adjacent swap exercises the nearly-sorted Integer[] path.",
                        SortingDemo::nearlySortedBoxedIntegers),
                new DemoCase("Three reversed doubles — Selection Sort",
                        "A tiny reversed boxed array exercises Selection Sort.",
                        () -> new Double[] {3.0, 2.0, 1.0}),
                new DemoCase("Random doubles, medium size — Merge Sort",
                        "A medium random primitive double array exercises Merge Sort.",
                        () -> randomDoubles(200, 104L)),
                new DemoCase("Few-run doubles — Tim Sort",
                        "A mostly ordered double array with a short disorder exercises Tim Sort.",
                        () -> nearlySortedDoubles(100)),
                new DemoCase("Heavy-duplicate doubles — Quick Sort",
                        "Repeated values in shuffled order exercise Quick Sort.",
                        () -> randomDoubles(96, 4, 106L)),
                new DemoCase("Wide random integers, 1k — Arrays.sort",
                        "A sparse wide range exercises the Arrays.sort fallback.",
                        () -> randomIntArray(1000, 107L)),
                new DemoCase("Random strings, large — Radix Sort",
                        "Shuffled unique strings exercise the String Radix Sort path.",
                        () -> randomStrings(5000, 108L))
        };
    }

    private static SortSelected heuristicSort(Object array)
    {
        if (array instanceof int[])
            return SortingHeuristic.sort((int[]) array);
        if (array instanceof double[])
            return SortingHeuristic.sort((double[]) array);
        if (array instanceof Integer[])
            return SortingHeuristic.sort((Integer[]) array);
        if (array instanceof Double[])
            return SortingHeuristic.sort((Double[]) array);
        return SortingHeuristic.sort((String[]) array);
    }

    private static SortSelected builtInSort(Object array)
    {
        if (array instanceof int[])
            Arrays.sort((int[]) array);
        else if (array instanceof double[])
            Arrays.sort((double[]) array);
        else
            Arrays.sort((Comparable[]) array);
        return SortSelected.ARRAYS_SORT;
    }

    private static Object copyArray(Object array)
    {
        if (array instanceof int[])
            return ((int[]) array).clone();
        if (array instanceof double[])
            return ((double[]) array).clone();
        if (array instanceof Integer[])
            return ((Integer[]) array).clone();
        if (array instanceof Double[])
            return ((Double[]) array).clone();
        return ((String[]) array).clone();
    }

    private static int arrayLength(Object array)
    {
        if (array instanceof int[])
            return ((int[]) array).length;
        if (array instanceof double[])
            return ((double[]) array).length;
        if (array instanceof Integer[])
            return ((Integer[]) array).length;
        if (array instanceof Double[])
            return ((Double[]) array).length;
        return ((String[]) array).length;
    }

    private static boolean sameArray(Object left, Object right)
    {
        if (left instanceof int[])
            return Arrays.equals((int[]) left, (int[]) right);
        if (left instanceof double[])
            return Arrays.equals((double[]) left, (double[]) right);
        if (left instanceof Integer[])
            return Arrays.equals((Integer[]) left, (Integer[]) right);
        if (left instanceof Double[])
            return Arrays.equals((Double[]) left, (Double[]) right);
        return Arrays.equals((String[]) left, (String[]) right);
    }

    private static String formatArray(Object array)
    {
        if (array instanceof int[])
            return Arrays.toString((int[]) array);
        if (array instanceof double[])
            return Arrays.toString((double[]) array);
        if (array instanceof Integer[])
            return Arrays.toString((Integer[]) array);
        if (array instanceof Double[])
            return Arrays.toString((Double[]) array);
        return Arrays.toString((String[]) array);
    }

    private static int[] parseCustomIntegers(String text)
    {
        String trimmed = text.trim();
        if (trimmed.isEmpty())
            throw new IllegalArgumentException("Enter at least one integer.");

        String[] parts = trimmed.split("[,\\s]+");
        if (parts.length == 0)
            throw new IllegalArgumentException("Enter at least one integer.");

        int[] values = new int[parts.length];
        for (int index = 0; index < parts.length; ++index)
        {
            try
            {
                values[index] = Integer.parseInt(parts[index]);
            }
            catch (NumberFormatException exception)
            {
                throw new IllegalArgumentException(
                        "Could not read \"" + parts[index] + "\" as a 32-bit integer.");
            }
        }
        return values;
    }

    private static int[] randomIntArray(int length, long seed)
    {
        int[] values = new int[length];
        Random random = new Random(seed);
        for (int index = 0; index < length; ++index)
            values[index] = random.nextInt();
        return values;
    }

    private static Object randomArray(int length)
    {
        Random random = new Random();
        switch (random.nextInt(5))
        {
            case 0:
                return randomIntArray(length, random.nextLong());
            case 1:
                return randomIntegerArray(length, random);
            case 2:
                return randomDoubleArray(length, random);
            case 3:
                return randomBoxedDoubleArray(length, random);
            default:
                return randomStrings(length, random.nextLong());
        }
    }

    private static Integer[] randomIntegerArray(int length, Random random)
    {
        Integer[] values = new Integer[length];
        for (int index = 0; index < length; ++index)
            values[index] = random.nextInt();
        return values;
    }

    private static double[] randomDoubleArray(int length, Random random)
    {
        double[] values = new double[length];
        for (int index = 0; index < length; ++index)
            values[index] = random.nextDouble();
        return values;
    }

    private static Double[] randomBoxedDoubleArray(int length, Random random)
    {
        Double[] values = new Double[length];
        for (int index = 0; index < length; ++index)
            values[index] = random.nextDouble();
        return values;
    }

    private static int[] randomIntegers(int length, int range, long seed)
    {
        int[] values = new int[length];
        Random random = new Random(seed);
        for (int index = 0; index < length; ++index)
            values[index] = random.nextInt(range) - range / 2;
        return values;
    }

    private static double[] randomDoubles(int length, long seed)
    {
        double[] values = new double[length];
        Random random = new Random(seed);
        for (int index = 0; index < length; ++index)
            values[index] = random.nextDouble();
        return values;
    }

    private static double[] randomDoubles(int length, int distinctValues, long seed)
    {
        double[] values = new double[length];
        Random random = new Random(seed);
        for (int index = 0; index < length; ++index)
            values[index] = random.nextInt(distinctValues);
        return values;
    }

    private static Integer[] nearlySortedBoxedIntegers()
    {
        Integer[] values = new Integer[64];
        for (int index = 0; index < values.length; ++index)
            values[index] = index;
        Integer temp = values[30];
        values[30] = values[31];
        values[31] = temp;
        return values;
    }

    private static double[] nearlySortedDoubles(int length)
    {
        double[] values = new double[length];
        for (int index = 0; index < length; ++index)
            values[index] = index;
        double temp = values[18];
        values[18] = values[24];
        values[24] = temp;
        return values;
    }

    private static String[] randomStrings(int length, long seed)
    {
        String[] values = new String[length];
        for (int index = 0; index < length; ++index)
            values[index] = String.format(Locale.ROOT, "%05d", index);
        Random random = new Random(seed);
        for (int index = values.length - 1; index > 0; --index)
        {
            int other = random.nextInt(index + 1);
            String value = values[index];
            values[index] = values[other];
            values[other] = value;
        }
        return values;
    }

    private static String[] randomStrings(int length, Random random)
    {
        String[] values = new String[length];
        for (int index = 0; index < length; ++index)
            values[index] = String.format(Locale.ROOT, "%08d", index);
        for (int index = values.length - 1; index > 0; --index)
        {
            int other = random.nextInt(index + 1);
            String value = values[index];
            values[index] = values[other];
            values[other] = value;
        }
        return values;
    }

    private static long median(long[] values)
    {
        long[] sorted = values.clone();
        Arrays.sort(sorted);
        return (sorted[sorted.length / 2 - 1] + sorted[sorted.length / 2]) / 2;
    }

    private static String formatTime(long nanos, long largestTime)
    {
        if (largestTime < 1000)
            return nanos + " ns";
        if (largestTime < 1_000_000)
            return String.format(Locale.ROOT, "%.2f µs", nanos / 1000.0);
        return String.format(Locale.ROOT, "%.2f ms", nanos / 1_000_000.0);
    }

    private static String formatSpeed(long heuristic, long builtIn)
    {
        if (heuristic == 0 || builtIn == 0)
            return "—";
        if (heuristic == builtIn)
            return "Same median";
        if (heuristic < builtIn)
            return String.format(Locale.ROOT, "Heuristic is %.2f× faster",
                    (double) builtIn / heuristic);
        return String.format(Locale.ROOT, "Arrays.sort is %.2f× faster",
                (double) heuristic / builtIn);
    }

    private static String formatSortName(SortSelected selected)
    {
        switch (selected)
        {
            case BUCKET_SORT:
                return "Bucket Sort";
            case INSERTION_SORT:
                return "Insertion Sort";
            case MERGE_SORT:
                return "Merge Sort";
            case QUICK_SORT:
                return "Quick Sort";
            case RADIX_SORT:
                return "Radix Sort";
            case SELECTION_SORT:
                return "Selection Sort";
            case TIM_SORT:
                return "Tim Sort";
            default:
                return "Arrays.sort";
        }
    }

    private static JTextArea textArea(int rows)
    {
        JTextArea area = new JTextArea(rows, 30);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        area.setBackground(new Color(249, 250, 252));
        area.setForeground(NAVY);
        return area;
    }

    private static JPanel card()
    {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 228, 234)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    private static JPanel metricCard(String title, JLabel value, Color background)
    {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 227, 231)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        panel.add(label(title, 11, MUTED), BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    private static String typeName(Object array)
    {
        if (array instanceof int[])
            return "int[]";
        if (array instanceof double[])
            return "double[]";
        if (array instanceof Integer[])
            return "Integer[]";
        if (array instanceof Double[])
            return "Double[]";
        return "String[]";
    }

    private static JLabel sectionTitle(String text)
    {
        JLabel title = label(text, 17, NAVY);
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        return title;
    }

    private static JLabel metricValue(String initial)
    {
        JLabel value = label(initial, 16, ACCENT);
        value.setFont(value.getFont().deriveFont(Font.BOLD));
        return value;
    }

    private static JLabel label(String text, int size, Color color)
    {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setFont(new Font("SansSerif", Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private static final class DemoCase
    {
        private final String name;
        private final String description;
        private final InputFactory inputFactory;

        private DemoCase(String name, String description, InputFactory inputFactory)
        {
            this.name = name;
            this.description = description;
            this.inputFactory = inputFactory;
        }

        private Object newInput()
        {
            return inputFactory.create();
        }

        @Override
        public String toString()
        {
            return name;
        }
    }

    private interface InputFactory
    {
        Object create();
    }

    private static final class Measurement
    {
        private final long elapsedNanos;
        private final Object firstResult;
        private final SortSelected selected;

        private Measurement(long elapsedNanos, Object firstResult, SortSelected selected)
        {
            this.elapsedNanos = elapsedNanos;
            this.firstResult = firstResult;
            this.selected = selected;
        }
    }

    private static final class BenchmarkResult
    {
        private final SortSelected selected;
        private final long heuristicMedian;
        private final long builtInMedian;
        private final String sortedOutput;
        private final boolean heuristicMeasured;

        private BenchmarkResult(
                SortSelected selected,
                long heuristicMedian,
                long builtInMedian,
                String sortedOutput,
                boolean heuristicMeasured)
        {
            this.selected = selected;
            this.heuristicMedian = heuristicMedian;
            this.builtInMedian = builtInMedian;
            this.sortedOutput = sortedOutput;
            this.heuristicMeasured = heuristicMeasured;
        }
    }

}
