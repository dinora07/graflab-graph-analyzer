package graflab.algo;

import graflab.model.Edge;
import graflab.model.Graph;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Barcha juftliklar orasidagi bog'lanish darajasi.
 * λ(u,v) — qirralari kesishmaydigan yo'llar soni, κ(u,v) — ichki tugunlari kesishmaydigan yo'llar soni.
 * Menger teoremasi: ular birlik sig'imli tarmoqdagi maksimal oqimga teng (Edmonds–Karp).
 */
public final class Connectivity {

    /** flowEdges — oqim o'tgan qirralar indekslari (grafda ko'rsatish uchun). */
    public record Flow(int value, Set<Integer> flowEdges) {
    }

    private static final int INF = 1_000_000;

    private Connectivity() {
    }

    public static int[][] matrix(Graph g, boolean byNodes) {
        int n = g.n();
        int[][] m = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                if (!g.isDirected() && j < i) {
                    m[i][j] = m[j][i];
                    continue;
                }
                m[i][j] = (byNodes ? vertexFlow(g, i, j) : edgeFlow(g, i, j)).value();
            }
        }
        return m;
    }

    /** λ(s,t): har bir qirra sig'imi 1. */
    public static Flow edgeFlow(Graph g, int s, int t) {
        int n = g.n();
        int[][] cap = new int[n][n];
        for (Edge e : g.edges()) {
            cap[e.u()][e.v()] += 1;
            if (!g.isDirected()) cap[e.v()][e.u()] += 1;
        }
        int[][] base = copy(cap);
        int f = maxflow(cap, s, t);
        Set<Integer> used = new HashSet<>();
        for (int k = 0; k < g.edges().size(); k++) {
            Edge e = g.edges().get(k);
            int a = e.u(), b = e.v();
            int fab = base[a][b] - cap[a][b];
            int fba = base[b][a] - cap[b][a];
            if (fab > 0 || (!g.isDirected() && fba > 0)) used.add(k);
        }
        return new Flow(f, used);
    }

    /** κ(s,t): har bir tugun v_in -> v_out (sig'im 1) ga bo'linadi. */
    public static Flow vertexFlow(Graph g, int s, int t) {
        int n = g.n();
        int[][] cap = new int[2 * n][2 * n];
        for (int v = 0; v < n; v++) cap[v][v + n] = (v == s || v == t) ? INF : 1;
        for (Edge e : g.edges()) {
            addArc(cap, e.u(), e.v(), n, s, t);
            if (!g.isDirected()) addArc(cap, e.v(), e.u(), n, s, t);
        }
        int[][] base = copy(cap);
        int f = maxflow(cap, s + n, t);
        Set<Integer> used = new HashSet<>();
        for (int k = 0; k < g.edges().size(); k++) {
            Edge e = g.edges().get(k);
            int fab = base[e.u() + n][e.v()] - cap[e.u() + n][e.v()];
            int fba = base[e.v() + n][e.u()] - cap[e.v() + n][e.u()];
            if (fab > 0 || (!g.isDirected() && fba > 0)) used.add(k);
        }
        return new Flow(f, used);
    }

    private static void addArc(int[][] cap, int a, int b, int n, int s, int t) {
        boolean direct = (a == s && b == t) || (a == t && b == s);
        cap[a + n][b] += direct ? 1 : INF;
    }

    /** Edmonds–Karp: BFS bilan to'ldiruvchi yo'l topib, oqimni oshiramiz. cap — qoldiq sig'imlarga aylanadi. */
    static int maxflow(int[][] cap, int s, int t) {
        int n = cap.length, flow = 0;
        int[] parent = new int[n];
        while (true) {
            Arrays.fill(parent, -1);
            parent[s] = s;
            ArrayDeque<Integer> q = new ArrayDeque<>();
            q.add(s);
            while (!q.isEmpty() && parent[t] < 0) {
                int u = q.poll();
                for (int v = 0; v < n; v++) {
                    if (parent[v] < 0 && cap[u][v] > 0) {
                        parent[v] = u;
                        q.add(v);
                    }
                }
            }
            if (parent[t] < 0) break;
            int b = Integer.MAX_VALUE;
            for (int v = t; v != s; v = parent[v]) b = Math.min(b, cap[parent[v]][v]);
            for (int v = t; v != s; v = parent[v]) {
                cap[parent[v]][v] -= b;
                cap[v][parent[v]] += b;
            }
            flow += b;
            if (flow >= INF) break;
        }
        return flow;
    }

    private static int[][] copy(int[][] a) {
        int[][] c = new int[a.length][];
        for (int i = 0; i < a.length; i++) c[i] = a[i].clone();
        return c;
    }
}
