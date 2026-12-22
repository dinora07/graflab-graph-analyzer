package graflab.algo;

import graflab.model.Arc;
import graflab.model.Graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * PageRank: PR(v) = (1-d)/N + d * sum PR(u)/deg+(u).
 * Chiquvchi havolasi yo'q tugunlar reytingi barcha tugunlarga teng taqsimlanadi.
 */
public final class PageRank {

    public record Result(double[] rank, List<double[]> iterations, int converged, double damping) {
    }

    private PageRank() {
    }

    public static Result run(Graph g, double d) {
        int n = g.n();
        List<double[]> its = new ArrayList<>();
        if (n == 0) return new Result(new double[0], its, 0, d);
        double[] pr = new double[n];
        Arrays.fill(pr, 1.0 / n);
        its.add(pr.clone());
        List<List<Arc>> adj = g.adjacency();
        double[] outW = new double[n];
        for (int i = 0; i < n; i++) for (Arc a : adj.get(i)) outW[i] += a.w();
        int it;
        for (it = 0; it < 200; it++) {
            double[] np = new double[n];
            Arrays.fill(np, (1 - d) / n);
            double dangling = 0;
            for (int i = 0; i < n; i++) {
                if (outW[i] == 0) {
                    dangling += pr[i];
                    continue;
                }
                for (Arc a : adj.get(i)) np[a.to()] += d * pr[i] * a.w() / outW[i];
            }
            double diff = 0;
            for (int j = 0; j < n; j++) {
                np[j] += d * dangling / n;
                diff += Math.abs(np[j] - pr[j]);
            }
            pr = np;
            its.add(pr.clone());
            if (diff < 1e-6) break;
        }
        return new Result(pr, its, its.size() - 1, d);
    }
}
