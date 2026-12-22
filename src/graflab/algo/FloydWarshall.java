package graflab.algo;

import graflab.model.Arc;
import graflab.model.Graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Floyd–Warshall algoritmi: barcha juftliklar orasidagi eng qisqa masofa.
 * d[i][j] = min(d[i][j], d[i][k] + d[k][j]),  vaqt O(n^3), xotira O(n^2).
 * Har bir k qadam saqlanadi — dastur uni qadamma-qadam ko'rsatadi.
 */
public final class FloydWarshall {

    /** Bitta qadam: k — oraliq tugun (-1 = boshlang'ich matritsa). */
    public record Step(int k, double[][] dist, boolean[][] changed, int changedCount) {
    }

    public static final class Result {
        public final double[][] dist;
        public final int[][] next;
        public final List<Step> steps;

        Result(double[][] dist, int[][] next, List<Step> steps) {
            this.dist = dist;
            this.next = next;
            this.steps = steps;
        }

        /** i dan j gacha eng qisqa yo'l (tugunlar ketma-ketligi) yoki bo'sh ro'yxat. */
        public List<Integer> path(int i, int j) {
            if (next[i][j] < 0) return Collections.emptyList();
            List<Integer> p = new ArrayList<>();
            p.add(i);
            int guard = 0;
            while (i != j && guard++ < 10_000) {
                i = next[i][j];
                p.add(i);
            }
            return p;
        }
    }

    private FloydWarshall() {
    }

    public static Result run(Graph g) {
        int n = g.n();
        double[][] d = new double[n][n];
        int[][] next = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                d[i][j] = i == j ? 0 : Graph.INF;
                next[i][j] = i == j ? i : -1;
            }
        }
        List<List<Arc>> adj = g.adjacency();
        for (int i = 0; i < n; i++) {
            for (Arc a : adj.get(i)) {
                if (a.w() < d[i][a.to()]) {
                    d[i][a.to()] = a.w();
                    next[i][a.to()] = a.to();
                }
            }
        }
        List<Step> steps = new ArrayList<>();
        steps.add(new Step(-1, copy(d), new boolean[n][n], 0));
        for (int k = 0; k < n; k++) {
            boolean[][] ch = new boolean[n][n];
            int cnt = 0;
            for (int i = 0; i < n; i++) {
                if (d[i][k] == Graph.INF) continue;
                for (int j = 0; j < n; j++) {
                    double via = d[i][k] + d[k][j];
                    if (via < d[i][j] - 1e-12) {
                        d[i][j] = via;
                        next[i][j] = next[i][k];
                        ch[i][j] = true;
                        cnt++;
                    }
                }
            }
            steps.add(new Step(k, copy(d), ch, cnt));
        }
        return new Result(d, next, steps);
    }

    static double[][] copy(double[][] a) {
        double[][] c = new double[a.length][];
        for (int i = 0; i < a.length; i++) c[i] = a[i].clone();
        return c;
    }
}
