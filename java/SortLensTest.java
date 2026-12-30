import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Self-contained checks. Run with java SortLensTest. No -ea flag required. */
public final class SortLensTest {
    private static final String[] MODES = {"correct", "bound", "once", "flag"};
    private static final int[] MIN_LENGTH = {Integer.MAX_VALUE, 2, 3, 4};
    private final int[] failures = new int[MODES.length];
    private int cases;

    private static void equal(int[] expected, int[] actual, String label) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(label + ": expected " + Arrays.toString(expected)
                    + ", got " + Arrays.toString(actual));
        }
    }

    private void check(int[] input) {
        int[] original = input.clone();
        int[] sorted = input.clone();
        Arrays.sort(sorted);
        for (int m = 0; m < MODES.length; m++) {
            String mode = MODES[m];
            int[] result = SortLens.sort(input, mode);
            if (result == input) throw new AssertionError(mode + " did not return a copy");
            equal(original, input, mode + " changed the input");

            if (input.length < MIN_LENGTH[m]) {
                equal(sorted, result, mode + " on " + Arrays.toString(input));
            }
            if (!Arrays.equals(sorted, result)) failures[m]++;
            // Even the deliberately faulty variants must preserve all elements.
            Arrays.sort(result);
            equal(sorted, result, mode + " lost or duplicated a value");
        }
        cases++;
    }

    private void enumerate(int[] a, int pos) {
        if (pos == a.length) {
            check(a);
            return;
        }
        for (int x = -1; x <= 1; x++) {
            a[pos] = x;
            enumerate(a, pos + 1);
        }
    }

    private static void regressionCases() {
        // 最短反例 / Kürzeste Gegenbeispiele
        equal(new int[]{1, 0}, SortLens.sort(new int[]{1, 0}, "bound"), "bound");
        equal(new int[]{1, 0, 1}, SortLens.sort(new int[]{1, 1, 0}, "once"), "once");
        equal(new int[]{1, 0, 1, 1}, SortLens.sort(new int[]{1, 1, 0, 1}, "flag"), "flag");
        equal(new int[]{1, 2, 3, 0}, SortLens.sort(new int[]{3, 2, 1, 0}, "bound"), "prefix");
        equal(new int[]{0, 0, 1, 1}, SortLens.sort(new int[]{1, 1, 0, 0}, "flag"), "last swap");
        try {
            SortLens.sort(new int[0], "unknown");
            throw new AssertionError("Invalid mode accepted");
        } catch (IllegalArgumentException expected) {
            // Reject invalid modes even for an empty input.
        }
    }

    private static void cli(int expectedStatus, String expectedText, String... args) {
        var stdout = new ByteArrayOutputStream();
        var stderr = new ByteArrayOutputStream();
        int status;
        try (var out = new PrintStream(stdout, true, StandardCharsets.UTF_8);
             var err = new PrintStream(stderr, true, StandardCharsets.UTF_8)) {
            status = SortLens.run(args, out, err);
        }
        String output = stdout.toString(StandardCharsets.UTF_8).strip();
        String error = stderr.toString(StandardCharsets.UTF_8).strip();
        boolean matches = expectedStatus == 0
                ? output.equals(expectedText) && error.isEmpty()
                : output.isEmpty() && error.startsWith(expectedText) && error.contains("Usage:");
        if (status != expectedStatus || !matches) {
            throw new AssertionError(Arrays.toString(args) + " -> " + status + " " + output + error);
        }
    }

    private static void cliCases() {
        cli(0, "[]", "correct");
        cli(0, "[-8, -8, 0, 4]", "correct", "4", "-8", "0", "-8");
        cli(0, "[-2147483648, 2147483647]", "correct", "2147483647", "-2147483648");
        cli(0, "[1, 0]", "bound", "1", "0");
        cli(0, "[1, 0, 1]", "once", "1", "1", "0");
        cli(0, "[1, 0, 1, 1]", "flag", "1", "1", "0", "1");
        cli(2, "Missing mode");
        cli(2, "Invalid mode", "unknown", "5");
        cli(2, "Expected signed", "correct", "1.5");
        cli(2, "Expected signed", "correct", "2147483648");
        cli(2, "Expected signed", "correct", "-2147483649");
    }

    private void exhaustiveCases() {
        for (int n = 0; n <= 8; n++) enumerate(new int[n], 0);
        if (cases != 9841) throw new AssertionError("Enumeration incomplete");
        // Changing a bug's behavior can change the set of exercises it breaks.
        equal(new int[]{0, 6297, 8920, 3678}, failures, "Unsorted counts");
        System.out.println("Unsorted outputs among " + cases + " arrays: "
                + Arrays.toString(MODES) + " = " + Arrays.toString(failures));
    }

    public static void main(String[] args) {
        regressionCases();
        cliCases();
        SortLensTest test = new SortLensTest();
        test.exhaustiveCases();
        test.check(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE, -2, 0, Integer.MAX_VALUE});
        System.out.println("OK: exhaustive checks, regression cases, integer extremes and 11 CLI checks");
    }
}
