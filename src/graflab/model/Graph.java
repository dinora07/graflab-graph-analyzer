package graflab.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Graf modeli: tugunlar (nomi va ekrandagi joyi) hamda qirralar ro'yxati.
 * Joylashuv [0..1] oralig'ida normallangan holda saqlanadi.
 */
public class Graph {

    public static final double INF = Double.POSITIVE_INFINITY;
    public static final int MAX_NODES = 40;

    private final List<String> labels = new ArrayList<>();
    private final List<double[]> positions = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private boolean directed;
    private boolean weighted;

    // ------------------------------------------------------------ tugunlar

    public int n() {
        return labels.size();
    }

    public int m() {
        return edges.size();
    }

    public String label(int i) {
        return labels.get(i);
    }

    public void setLabel(int i, String label) {
        labels.set(i, label);
    }

    public double[] pos(int i) {
        return positions.get(i);
    }

    public void setPos(int i, double x, double y) {
        positions.get(i)[0] = clamp(x);
        positions.get(i)[1] = clamp(y);
    }

    public int indexOf(String label) {
        for (int i = 0; i < labels.size(); i++) {
            if (labels.get(i).equalsIgnoreCase(label)) return i;
        }
        return -1;
    }

    public int addNode(String label, double x, double y) {
        if (n() >= MAX_NODES) throw new IllegalArgumentException("Tugunlar soni " + MAX_NODES + " tadan oshmasligi kerak");
        labels.add(label == null ? nextLabel() : label);
        positions.add(new double[]{clamp(x), clamp(y)});
        return n() - 1;
    }

    /** Tugunni o'chiradi va qolgan qirralar indekslarini qayta tartiblaydi. */
    public void removeNode(int idx) {
        labels.remove(idx);
        positions.remove(idx);
        List<Edge> keep = new ArrayList<>();
        for (Edge e : edges) {
            if (e.touches(idx)) continue;
            int u = e.u() > idx ? e.u() - 1 : e.u();
            int v = e.v() > idx ? e.v() - 1 : e.v();
            keep.add(new Edge(u, v, e.w()));
        }
        edges.clear();
        edges.addAll(keep);
    }

    /** Tugunlar sonini k ga keltiradi; yangi tugunlar aylana bo'ylab joylashadi. */
    public void setNodeCount(int k) {
        k = Math.max(0, Math.min(MAX_NODES, k));
        while (n() > k) removeNode(n() - 1);
        boolean grow = n() < k;
        while (n() < k) addNode(null, 0.5, 0.5);
        if (grow) circleLayout();
    }

    public String nextLabel() {
        for (int i = 0; ; i++) {
            String l = labelFor(i);
            if (indexOf(l) < 0) return l;
        }
    }

    public static String labelFor(int i) {
        char c = (char) ('A' + i % 26);
        return i < 26 ? String.valueOf(c) : c + String.valueOf(i / 26);
    }

    // ------------------------------------------------------------ qirralar

    public List<Edge> edges() {
        return Collections.unmodifiableList(edges);
    }

    public int findEdge(int u, int v) {
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.u() == u && e.v() == v) return i;
            if (!directed && e.u() == v && e.v() == u) return i;
        }
        return -1;
    }

    /** @return true — yangi qirra qo'shildi, false — mavjud qirra og'irligi yangilandi */
    public boolean addEdge(int u, int v, double w) {
        if (u < 0 || v < 0 || u >= n() || v >= n()) throw new IllegalArgumentException("Bunday tugun mavjud emas");
        if (u == v) throw new IllegalArgumentException("Tugun o'ziga ulana olmaydi (sirtmoq)");
        if (!(w > 0)) throw new IllegalArgumentException("Og'irlik musbat son bo'lishi kerak");
        int k = findEdge(u, v);
        if (k >= 0) {
            edges.set(k, new Edge(edges.get(k).u(), edges.get(k).v(), w));
            return false;
        }
        edges.add(new Edge(u, v, w));
        return true;
    }

    public boolean removeEdge(int u, int v) {
        int k = findEdge(u, v);
        if (k < 0) return false;
        edges.remove(k);
        return true;
    }

    public void removeEdgeAt(int index) {
        edges.remove(index);
    }

    /** Algoritmlar ishlatadigan og'irlik: og'irliksiz grafda har doim 1. */
    public double weight(Edge e) {
        return weighted ? e.w() : 1.0;
    }

    /** Qo'shnichilik ro'yxati. Yo'naltirilmagan grafda har bir qirra ikki tomonga yoziladi. */
    public List<List<Arc>> adjacency() {
        List<List<Arc>> adj = new ArrayList<>();
        for (int i = 0; i < n(); i++) adj.add(new ArrayList<>());
        for (Edge e : edges) {
            double w = weight(e);
            adj.get(e.u()).add(new Arc(e.v(), w));
            if (!directed) adj.get(e.v()).add(new Arc(e.u(), w));
        }
        return adj;
    }

    // ------------------------------------------------------------ xossalar

    public boolean isDirected() {
        return directed;
    }

    public void setDirected(boolean directed) {
        this.directed = directed;
    }

    public boolean isWeighted() {
        return weighted;
    }

    public void setWeighted(boolean weighted) {
        this.weighted = weighted;
    }

    public void clear() {
        labels.clear();
        positions.clear();
        edges.clear();
    }

    public Graph copy() {
        Graph g = new Graph();
        g.directed = directed;
        g.weighted = weighted;
        for (int i = 0; i < n(); i++) g.addNode(labels.get(i), positions.get(i)[0], positions.get(i)[1]);
        g.edges.addAll(edges);
        return g;
    }

    /** Berilgan tugunsiz nusxa — barqarorlikni tekshirish uchun. */
    public Graph without(int node) {
        Graph g = copy();
        g.removeNode(node);
        return g;
    }

    public void circleLayout() {
        int k = n();
        for (int i = 0; i < k; i++) {
            double a = 2 * Math.PI * i / Math.max(1, k) - Math.PI / 2;
            setPos(i, 0.5 + 0.42 * Math.cos(a), 0.5 + 0.42 * Math.sin(a));
        }
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** Matn ko'rinishi: har qatorda "u v [w]". */
    public String toText() {
        StringBuilder sb = new StringBuilder();
        for (Edge e : edges) {
            sb.append(label(e.u()).replace(' ', '_')).append(' ').append(label(e.v()).replace(' ', '_'));
            if (weighted) sb.append(' ').append(fmtWeight(e.w()));
            sb.append('\n');
        }
        for (int i = 0; i < n(); i++) {
            boolean used = false;
            for (Edge e : edges) if (e.touches(i)) { used = true; break; }
            if (!used) sb.append(label(i)).append('\n');
        }
        return sb.toString();
    }

    public static String fmtWeight(double w) {
        return w == Math.rint(w) ? String.valueOf((long) w) : String.valueOf(w);
    }
}
