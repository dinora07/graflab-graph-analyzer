package graflab.algo;

import graflab.model.Graph;

import java.util.ArrayList;
import java.util.List;

/**
 * Natijalardan oddiy tildagi xulosalar tuzadi (HTML qatorlar).
 */
public final class Insights {

    private Insights() {
    }

    public static List<String> build(Graph g, AnalysisResult r) {
        List<String> out = new ArrayList<>();
        if (r.n == 0) {
            out.add("Graf bo'sh — tugun va qirralarni kiriting.");
            return out;
        }
        int top = r.top();
        out.add("Eng ta'sirli tugun — <b>" + g.label(top) + "</b> (umumiy ball " + f2(r.score[top]) + ").");
        int dm = AnalysisResult.argmax(r.degree);
        out.add("<b>" + g.label(dm) + "</b> eng ko'p bog'lanishga ega: " + r.degree[dm] + " ta qo'shni.");
        int bm = AnalysisResult.argmax(r.betweenness);
        if (r.betweenness[bm] > 0)
            out.add("<b>" + g.label(bm) + "</b> eng qisqa yo'llarning " + Math.round(r.betweenness[bm] * 100) + "% ida vositachi (ko'prik).");
        int cm = AnalysisResult.argmax(r.closeness);
        out.add("<b>" + g.label(cm) + "</b> boshqalarga eng yaqin: o'rtacha masofa " + f2(r.avgDistFrom(cm)) + ".");
        if (!r.cuts.articulation().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int v : r.cuts.articulation()) sb.append(sb.length() > 0 ? ", " : "").append(g.label(v));
            out.add("Kesish tugunlari: <b>" + sb + "</b> — ishdan chiqsa tarmoq bo'linadi.");
        } else if (r.n > 2 && r.stats.components() == 1) {
            out.add("Kesish tugunlari yo'q — tarmoq bitta tugun yo'qolishiga chidamli.");
        }
        out.add(r.stats.components() == 1
                ? "Graf bog'langan, diametr = " + fmt(r.stats.diameter()) + "."
                : "Graf " + r.stats.components() + " ta alohida qismdan iborat.");
        return out;
    }

    public static String f2(double v) {
        return String.format(java.util.Locale.US, "%.2f", v);
    }

    public static String fmt(double v) {
        if (Double.isInfinite(v)) return "∞";
        if (v == Math.rint(v) && Math.abs(v) < 1e9) return String.valueOf((long) v);
        if (Math.abs(v) < 0.01 && v != 0) return String.format(java.util.Locale.US, "%.4f", v);
        return String.format(java.util.Locale.US, "%.3f", v);
    }
}
