package graflab.algo;

import graflab.model.Graph;

import java.util.function.Supplier;

/**
 * Barcha algoritmlarni ketma-ket ishga tushiradi va har birining vaqtini o'lchaydi.
 */
public final class GraphAnalyzer {

    private GraphAnalyzer() {
    }

    public static AnalysisResult analyze(Graph g, double damping) {
        AnalysisResult r = new AnalysisResult();
        r.n = g.n();
        r.m = g.m();
        r.degree = time(r, "Bog'lanish darajasi", () -> Centrality.degree(g));
        r.inDegree = Centrality.inDegree(g);
        r.outDegree = Centrality.outDegree(g);
        r.degreeC = Centrality.degreeCentrality(r.degree);
        r.floyd = time(r, "Floyd–Warshall", () -> FloydWarshall.run(g));
        r.closeness = time(r, "Closeness", () -> Centrality.closeness(r.floyd.dist));
        double[][] bt = time(r, "Betweenness (Brandes)", () -> Centrality.betweenness(g));
        r.betweennessRaw = bt[0];
        r.betweenness = bt[1];
        r.pr = time(r, "PageRank", () -> PageRank.run(g, damping));
        r.pagerank = r.pr.rank();
        r.cuts = time(r, "Tarjan (kesish tugunlari)", () -> Robustness.tarjan(g));
        r.stats = Robustness.stats(g, r.floyd.dist);
        r.score = score(r);
        return r;
    }

    /** Umumiy ball: to'rtta ko'rsatkichning (maksimumga bo'lingan) o'rtachasi. */
    private static double[] score(AnalysisResult r) {
        double[][] ms = {r.degreeC, r.closeness, r.betweenness, r.pagerank};
        double[] sc = new double[r.n];
        for (double[] a : ms) {
            double mx = 0;
            for (double v : a) mx = Math.max(mx, v);
            if (mx == 0) mx = 1;
            for (int i = 0; i < r.n; i++) sc[i] += a[i] / mx / ms.length;
        }
        return sc;
    }

    private static <T> T time(AnalysisResult r, String name, Supplier<T> job) {
        long t0 = System.nanoTime();
        T res = job.get();
        r.timings.put(name, (System.nanoTime() - t0) / 1e6);
        return res;
    }
}
