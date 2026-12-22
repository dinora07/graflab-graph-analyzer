package graflab.algo;

import graflab.model.Arc;
import graflab.model.Edge;
import graflab.model.Graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Bog'lanish darajasi va markaziylik ko'rsatkichlari:
 * Degree, Closeness (Wasserman–Faust) va Betweenness (Brandes algoritmi).
 */
public final class Centrality {

    private Centrality() {
    }

    /** Chiquvchi darajalar (yo'naltirilmagan grafda oddiy daraja). O(V + E). */
    public static int[] outDegree(Graph g) {
        int[] d = new int[g.n()];
        for (Edge e : g.edges()) {
            d[e.u()]++;
            if (!g.isDirected()) d[e.v()]++;
        }
        return d;
    }

    /** Kiruvchi darajalar (faqat yo'naltirilgan grafda ma'noli). */
    public static int[] inDegree(Graph g) {
        int[] d = new int[g.n()];
        for (Edge e : g.edges()) {
            d[e.v()]++;
            if (!g.isDirected()) d[e.u()]++;
        }
        return d;
    }

    /** deg(v): yo'naltirilgan grafda deg+ + deg-. */
    public static int[] degree(Graph g) {
        if (!g.isDirected()) return outDegree(g);
        int[] in = inDegree(g), out = outDegree(g), d = new int[g.n()];
        for (int i = 0; i < d.length; i++) d[i] = in[i] + out[i];
        return d;
    }

    /** C_D(v) = deg(v) / (n - 1). */
    public static double[] degreeCentrality(int[] deg) {
        int n = deg.length;
        double[] c = new double[n];
        for (int i = 0; i < n; i++) c[i] = n > 1 ? deg[i] / (double) (n - 1) : 0;
        return c;
    }

    /** C_C(v) = (r/(n-1)) * (r / sum d(v,u)), r — yetib boriladigan tugunlar soni. */
    public static double[] closeness(double[][] dist) {
        int n = dist.length;
        double[] c = new double[n];
        for (int i = 0; i < n; i++) {
            int r = 0;
            double s = 0;
            for (int j = 0; j < n; j++) {
                if (i != j && dist[i][j] < Graph.INF) {
                    r++;
                    s += dist[i][j];
                }
            }
            c[i] = (s > 0 && n > 1) ? (r / s) * (r / (double) (n - 1)) : 0;
        }
        return c;
    }

    /** Brandes algoritmi (og'irlikli grafda Dijkstra bilan). raw[] — xom qiymat, natija — normallangan. */
    public static double[][] betweenness(Graph g) {
        int n = g.n();
        double[] cb = new double[n];
        List<List<Arc>> adj = g.adjacency();
        for (int s = 0; s < n; s++) {
            Deque<Integer> stack = new ArrayDeque<>();
            List<List<Integer>> pred = new ArrayList<>();
            for (int i = 0; i < n; i++) pred.add(new ArrayList<>());
            double[] sigma = new double[n];
            double[] dist = new double[n];
            boolean[] done = new boolean[n];
            java.util.Arrays.fill(dist, Graph.INF);
            sigma[s] = 1;
            dist[s] = 0;
            while (true) {
                int u = -1;
                for (int v = 0; v < n; v++)
                    if (!done[v] && dist[v] < Graph.INF && (u < 0 || dist[v] < dist[u])) u = v;
                if (u < 0) break;
                done[u] = true;
                stack.push(u);
                for (Arc a : adj.get(u)) {
                    double nd = dist[u] + a.w();
                    if (nd < dist[a.to()] - 1e-9) {
                        dist[a.to()] = nd;
                        sigma[a.to()] = sigma[u];
                        pred.get(a.to()).clear();
                        pred.get(a.to()).add(u);
                    } else if (Math.abs(nd - dist[a.to()]) < 1e-9 && !done[a.to()]) {
                        sigma[a.to()] += sigma[u];
                        pred.get(a.to()).add(u);
                    }
                }
            }
            double[] delta = new double[n];
            while (!stack.isEmpty()) {
                int w = stack.pop();
                for (int v : pred.get(w)) delta[v] += sigma[v] / sigma[w] * (1 + delta[w]);
                if (w != s) cb[w] += delta[w];
            }
        }
        double[] raw = new double[n], norm = new double[n];
        double den = (n - 1.0) * (n - 2.0);
        for (int i = 0; i < n; i++) {
            raw[i] = g.isDirected() ? cb[i] : cb[i] / 2;
            norm[i] = n > 2 ? cb[i] / den : 0;
        }
        return new double[][]{raw, norm};
    }
}
