package graflab.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Matndan graf qurish.
 * Format: har qatorda "u v [og'irlik]". u, v — nom (Toshkent) yoki raqam (0, 1, ...).
 * Bitta so'z — yakka tugun. '#' bilan boshlangan qator — izoh.
 * Agar birinchi qator bitta butun son bo'lsa, u tugunlar soni (V) deb olinadi: tugunlar 0..V-1.
 */
public final class GraphParser {

    private GraphParser() {
    }

    public static Graph parse(String text, boolean directed) {
        String[] lines = text.split("\\R");
        Graph g = new Graph();
        g.setDirected(directed);
        List<String[]> rows = new ArrayList<>();
        List<Integer> lineNo = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            String l = lines[i].trim();
            if (l.isEmpty() || l.startsWith("#")) continue;
            rows.add(l.split("[\\s,;]+"));
            lineNo.add(i + 1);
        }
        if (rows.isEmpty()) throw new IllegalArgumentException("Matn bo'sh — hech qanday tugun kiritilmadi");

        int start = 0;
        if (rows.get(0).length == 1 && rows.get(0)[0].matches("\\d+")) {
            int v = Integer.parseInt(rows.get(0)[0]);
            if (v > Graph.MAX_NODES) throw new IllegalArgumentException("1-qator: V ko'pi bilan " + Graph.MAX_NODES);
            for (int i = 0; i < v; i++) g.addNode(String.valueOf(i), 0.5, 0.5);
            start = 1;
        }
        boolean weighted = false;
        for (int r = start; r < rows.size(); r++) {
            String[] t = rows.get(r);
            int ln = lineNo.get(r);
            if (t.length > 3) throw new IllegalArgumentException(ln + "-qator: ortiqcha ma'lumot bor");
            int u = nodeOf(g, t[0], ln);
            if (t.length == 1) continue;
            int v = nodeOf(g, t[1], ln);
            double w = 1;
            if (t.length == 3) {
                try {
                    w = Double.parseDouble(t[2].replace(',', '.'));
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException(ln + "-qator: og'irlik son bo'lishi kerak");
                }
                if (w != 1) weighted = true;
            }
            try {
                g.addEdge(u, v, w);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(ln + "-qator: " + ex.getMessage());
            }
        }
        g.setWeighted(weighted);
        g.circleLayout();
        Layouts.force(g, 350);
        return g;
    }

    private static int nodeOf(Graph g, String token, int ln) {
        String name = token.length() > 14 ? token.substring(0, 14) : token;
        int idx = g.indexOf(name);
        if (idx >= 0) return idx;
        if (g.n() >= Graph.MAX_NODES) throw new IllegalArgumentException(ln + "-qator: tugunlar soni " + Graph.MAX_NODES + " tadan oshdi");
        return g.addNode(name, 0.5, 0.5);
    }
}
