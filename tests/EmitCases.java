import java.util.Arrays;

/** Emits one JSON array per line for the cross-language comparison. */
public class EmitCases {
    public static void main(String[] args) {
        for (int n = 0; n <= 8; n++) emit(new int[n], 0);
    }

    private static void emit(int[] a, int i) {
        if (i < a.length) {
            for (int v = -1; v <= 1; v++) {
                a[i] = v;
                emit(a, i + 1);
            }
            return;
        }
        StringBuilder row = new StringBuilder("[").append(Arrays.toString(a)).append(",{");
        for (String m : new String[]{"correct", "bound", "once", "flag"}) {
            row.append('"').append(m).append("\":").append(Arrays.toString(SortLens.sort(a, m))).append(',');
        }
        row.setLength(row.length() - 1);
        System.out.println(row.append("}]"));
    }
}
