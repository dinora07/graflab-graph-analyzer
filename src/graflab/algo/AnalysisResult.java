package graflab.algo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bir marta tahlil qilish natijasi: barcha algoritmlar chiqargan qiymatlar va bajarilish vaqtlari.
 */
public final class AnalysisResult {

    public int n, m;
    public int[] degree, inDegree, outDegree;
    public double[] degreeC, closeness, betweenness, betweennessRaw, pagerank, score;
    public FloydWarshall.Result floyd;
    public PageRank.Result pr;
    public Robustness.Stats stats;
    public Robustness.Cuts cuts;
    public final Map<String, Double> timings = new LinkedHashMap<>();

    public double totalMs() {
        return timings.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    /** Massivdagi eng katta qiymat indeksi (bo'sh bo'lsa -1). */
    public static int argmax(double[] a) {
        if (a == null || a.length == 0) return -1;
        int b = 0;
        for (int i = 1; i < a.length; i++) if (a[i] > a[b]) b = i;
        return b;
    }

    public static int argmax(int[] a) {
        if (a == null || a.length == 0) return -1;
        int b = 0;
        for (int i = 1; i < a.length; i++) if (a[i] > a[b]) b = i;
        return b;
    }

    /** Umumiy ball bo'yicha eng ta'sirli tugun. */
    public int top() {
        return argmax(score);
    }

    /** i tugundan boshqa tugunlargacha o'rtacha masofa. */
    public double avgDistFrom(int i) {
        double s = 0;
        int c = 0;
        for (int j = 0; j < n; j++) {
            double d = floyd.dist[i][j];
            if (j != i && d < Double.POSITIVE_INFINITY) {
                s += d;
                c++;
            }
        }
        return c == 0 ? 0 : s / c;
    }
}
