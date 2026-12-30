import java.io.PrintStream;
import java.util.Arrays;
import java.util.Objects;

/** Java 17+ · java SortLens flag 1 1 0 1 */
public final class SortLens {
    private static final String USAGE = "Usage: java SortLens <correct|bound|once|flag> [int ...]";

    private SortLens() {}

    /**
     * 返回一份独立副本。只有 correct 模式保证升序。
     * Gibt eine Kopie zurück. Nur correct garantiert aufsteigende Reihenfolge.
     */
    public static int[] sort(int[] input, String mode) {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(mode, "mode");
        switch (mode) {
            case "correct", "bound", "once", "flag" -> {}
            default -> throw new IllegalArgumentException("Invalid mode: " + mode);
        }

        int[] a = input.clone();
        int n = a.length;
        boolean overwriteFlag = mode.equals("flag");
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            // bound 跳过最后一对。 / Das letzte Paar wird übersprungen.
            int limit = mode.equals("bound") ? n - 2 - i : n - 1 - i;
            for (int j = 0; j < limit; j++) {
                boolean exchange = a[j] > a[j + 1];
                // flag 只记住最后一次比较。 / Nur der letzte Vergleich zählt.
                swapped = overwriteFlag ? exchange : (swapped || exchange);
                if (exchange) {
                    int tmp = a[j];
                    a[j] = a[j + 1];
                    a[j + 1] = tmp;
                }
            }
            // once 只走一趟。 / Nach dem ersten Durchlauf ist Schluss.
            if (mode.equals("once") || !swapped) break;
        }
        return a;
    }

    public static void main(String[] args) {
        int status = run(args, System.out, System.err);
        if (status != 0) System.exit(status);
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            if (args.length == 0) throw new IllegalArgumentException("Missing mode");
            int[] input = new int[args.length - 1];
            for (int i = 1; i < args.length; i++) {
                input[i - 1] = Integer.parseInt(args[i]);
            }
            out.println(Arrays.toString(sort(input, args[0])));
            return 0;
        } catch (NumberFormatException ex) {
            err.println("Expected signed 32-bit integers.");
        } catch (IllegalArgumentException ex) {
            err.println(ex.getMessage());
        }
        err.println(USAGE);
        return 2;
    }
}
