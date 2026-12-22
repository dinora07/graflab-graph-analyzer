package graflab.algo;

import graflab.model.Edge;
import graflab.model.Graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tarmoq barqarorligi: umumiy statistika, Tarjan algoritmi (kesish tugunlari va ko'priklar),
 * tugun ishdan chiqqandagi ta'sir.
 */
public final class Robustness {

    public record Stats(int n, int m, int components, int largest, double avgDist, double efficiency,
                        double diameter, double density) {
        public double connectedShare() {
            return n == 0 ? 0 : largest / (double) n;
        }
    }

    public record Cuts(List<Integer> articulation, List<int[]> bridges) {
    }

    /** node — ishdan chiqqan tugun, drop — samaradorlik necha foizga kamaygani (0..1). */
    public record Impact(int node, Stats after, double drop) {
    }

    private Robustness() {
    }

    public static Stats stats(Graph g, double[][] dist) {
        int n = g.n();
        int pairs = 0;
        double sum = 0, inv = 0, diam = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (i != j && dist[i][j] < Graph.INF) {
                    pairs++;
                    sum += dist[i][j];
                    inv += 1 / dist[i][j];
                    diam = Math.max(diam, dist[i][j]);
                }
        // komponentlar (yo'nalishni hisobga olmay) — union-find
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (Edge e : g.edges()) union(parent, e.u(), e.v());
        int[] size = new int[n];
        for (int i = 0; i < n; i++) size[find(parent, i)]++;
        int comps = 0, largest = 0;
        for (int s : size) if (s > 0) {
            comps++;
            largest = Math.max(largest, s);
        }
        int m = g.m();
        double density = n > 1 ? (g.isDirected() ? m / (double) (n * (n - 1)) : 2.0 * m / (n * (n - 1))) : 0;
        return new Stats(n, m, comps, largest, pairs > 0 ? sum / pairs : 0,
                n > 1 ? inv / (n * (double) (n - 1)) : 0, diam, density);
    }

    /** Tarjan algoritmi, O(V + E). Yo'nalish hisobga olinmaydi. */
    public static Cuts tarjan(Graph g) {
        int n = g.n();
        List<Set<Integer>> nb = new ArrayList<>();
        for (int i = 0; i < n; i++) nb.add(new HashSet<>());
        for (Edge e : g.edges()) {
            nb.get(e.u()).add(e.v());
            nb.get(e.v()).add(e.u());
        }
        int[] disc = new int[n], low = new int[n];
        Arrays.fill(disc, -1);
        Set<Integer> ap = new java.util.TreeSet<>();
        List<int[]> bridges = new ArrayList<>();
        int[] time = {0};
        for (int i = 0; i < n; i++) if (disc[i] < 0) dfs(i, -1, nb, disc, low, ap, bridges, time);
        return new Cuts(new ArrayList<>(ap), bridges);
    }

    private static void dfs(int u, int parent, List<Set<Integer>> nb, int[] disc, int[] low,
                            Set<Integer> ap, List<int[]> bridges, int[] time) {
        disc[u] = low[u] = time[0]++;
        int children = 0;
        for (int v : nb.get(u)) {
            if (disc[v] < 0) {
                children++;
                dfs(v, u, nb, disc, low, ap, bridges, time);
                low[u] = Math.min(low[u], low[v]);
                if (parent >= 0 && low[v] >= disc[u]) ap.add(u);
                if (low[v] > disc[u]) bridges.add(new int[]{u, v});
            } else if (v != parent) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        if (parent < 0 && children > 1) ap.add(u);
    }

    /** Har bir tugun ishdan chiqqandagi ta'sir — kritiklik reytingi. */
    public static List<Impact> impacts(Graph g, Stats base) {
        List<Impact> list = new ArrayList<>();
        for (int v = 0; v < g.n(); v++) list.add(impactOf(g, base, v));
        list.sort((a, b) -> Double.compare(b.drop(), a.drop()));
        return list;
    }

    public static Impact impactOf(Graph g, Stats base, int v) {
        Graph h = g.without(v);
        Stats s = stats(h, FloydWarshall.run(h).dist);
        // "keyin" ulanganlik ulushi asl tugunlar soniga nisbatan hisoblanadi
        s = new Stats(s.n(), s.m(), s.components(), s.largest(), s.avgDist(), s.efficiency(), s.diameter(), s.density());
        double drop = base.efficiency() > 0 ? (base.efficiency() - s.efficiency()) / base.efficiency() : 0;
        return new Impact(v, s, drop);
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) x = p[x] = p[p[x]];
        return x;
    }

    private static void union(int[] p, int a, int b) {
        p[find(p, a)] = find(p, b);
    }
}
