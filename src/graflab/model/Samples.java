package graflab.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Namunaviy graflar — taqdimotdagi misollar va real ma'lumot (O'zbekiston yo'llari).
 */
public final class Samples {

    private Samples() {
    }

    /** Ro'yxatdagi nom -> kalit. */
    public static Map<String, String> catalog() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("Test 1 — Ijtimoiy tarmoq (A markaz)", "social");
        m.put("Test 2 — Daraja misoli (5 tugun)", "pentagon");
        m.put("Test 3 — Floyd–Warshall (og'irlikli uchburchak)", "floyd");
        m.put("Test 4 — Shahar yo'llari (og'irlikli)", "city");
        m.put("Test 5 — PageRank (yo'naltirilgan)", "pagerank");
        m.put("Test 6 — Barqarorlik (D kritik tugun)", "robust");
        m.put("Test 7 — Ikki klaster va ko'prik", "bridge");
        m.put("Real — O'zbekiston yo'l tarmog'i (km)", "uz");
        return m;
    }

    public static Graph build(String key) {
        return switch (key) {
            case "social" -> make(false, false,
                    new Object[][]{{"A", .50, .48}, {"B", .25, .15}, {"C", .78, .15}, {"D", .18, .70}, {"E", .48, .92}, {"F", .82, .72}},
                    new Object[][]{{"A", "B"}, {"A", "C"}, {"A", "D"}, {"A", "E"}, {"A", "F"}, {"E", "F"}});
            case "pentagon" -> make(false, false,
                    new Object[][]{{"A", .50, .08}, {"B", .20, .40}, {"C", .80, .40}, {"D", .30, .92}, {"E", .70, .92}},
                    new Object[][]{{"A", "B"}, {"A", "C"}, {"B", "D"}, {"B", "E"}, {"C", "E"}, {"D", "E"}});
            case "floyd" -> make(false, true,
                    new Object[][]{{"A", .50, .10}, {"B", .20, .88}, {"C", .80, .88}},
                    new Object[][]{{"A", "B", 4.0}, {"A", "C", 2.0}, {"B", "C", 5.0}});
            case "city" -> make(false, true,
                    new Object[][]{{"A", .05, .50}, {"B", .25, .10}, {"C", .32, .55}, {"D", .62, .10}, {"E", .95, .50}, {"F", .60, .85}, {"G", .28, .95}},
                    new Object[][]{{"A", "B", 7.0}, {"A", "C", 9.0}, {"A", "G", 14.0}, {"B", "C", 10.0}, {"B", "D", 15.0}, {"C", "D", 11.0},
                            {"C", "F", 2.0}, {"D", "E", 6.0}, {"E", "F", 9.0}, {"F", "G", 3.0}, {"C", "G", 8.0}});
            case "pagerank" -> make(true, false,
                    new Object[][]{{"A", .50, .08}, {"B", .15, .50}, {"C", .85, .50}, {"D", .50, .92}},
                    new Object[][]{{"B", "A"}, {"A", "C"}, {"A", "D"}, {"B", "D"}, {"C", "D"}});
            case "robust" -> make(false, false,
                    new Object[][]{{"A", .50, .06}, {"B", .25, .30}, {"C", .75, .30}, {"D", .50, .52}, {"E", .30, .92}, {"F", .70, .92}},
                    new Object[][]{{"A", "B"}, {"A", "C"}, {"A", "D"}, {"B", "D"}, {"C", "D"}, {"D", "E"}, {"D", "F"}, {"E", "F"}});
            case "bridge" -> make(false, false,
                    new Object[][]{{"A", .05, .20}, {"B", .25, .08}, {"C", .08, .80}, {"D", .32, .55}, {"E", .50, .50},
                            {"F", .68, .55}, {"G", .74, .08}, {"H", .95, .20}, {"I", .92, .80}, {"J", .50, .95}},
                    new Object[][]{{"A", "B"}, {"A", "C"}, {"A", "D"}, {"B", "D"}, {"C", "D"}, {"B", "C"}, {"D", "E"}, {"E", "F"},
                            {"F", "G"}, {"F", "H"}, {"F", "I"}, {"G", "H"}, {"H", "I"}, {"G", "I"}, {"E", "J"}});
            case "uz" -> make(false, true,
                    new Object[][]{{"Nukus", .03, .22}, {"Urganch", .11, .50}, {"Buxoro", .29, .62}, {"Navoiy", .38, .36},
                            {"Qarshi", .41, .86}, {"Termiz", .54, .99}, {"Samarqand", .53, .60}, {"Jizzax", .59, .33},
                            {"Guliston", .68, .16}, {"Toshkent", .78, .02}, {"Qo'qon", .80, .45}, {"Namangan", .91, .19},
                            {"Farg'ona", .88, .68}, {"Andijon", .97, .42}},
                    new Object[][]{{"Nukus", "Urganch", 150.0}, {"Urganch", "Buxoro", 440.0}, {"Buxoro", "Navoiy", 110.0},
                            {"Navoiy", "Samarqand", 170.0}, {"Buxoro", "Qarshi", 165.0}, {"Samarqand", "Qarshi", 155.0},
                            {"Qarshi", "Termiz", 265.0}, {"Samarqand", "Jizzax", 100.0}, {"Jizzax", "Guliston", 95.0},
                            {"Guliston", "Toshkent", 115.0}, {"Toshkent", "Qo'qon", 230.0}, {"Qo'qon", "Farg'ona", 90.0},
                            {"Qo'qon", "Namangan", 95.0}, {"Farg'ona", "Andijon", 75.0}, {"Namangan", "Andijon", 70.0}});
            default -> throw new IllegalArgumentException("Noma'lum namuna: " + key);
        };
    }

    /** Tasodifiy bog'langan graf: avval daraxt, keyin p ehtimol bilan qo'shimcha qirralar. */
    public static Graph random(int n, double p, boolean weighted, boolean directed) {
        Random rnd = new Random();
        Graph g = new Graph();
        g.setWeighted(weighted);
        g.setDirected(directed);
        for (int i = 0; i < n; i++) g.addNode(null, 0.5, 0.5);
        for (int i = 1; i < n; i++) {
            int j = rnd.nextInt(i);
            g.addEdge(j, i, 1 + rnd.nextInt(9));
        }
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                if (g.findEdge(i, j) < 0 && rnd.nextDouble() < p) {
                    if (rnd.nextBoolean()) g.addEdge(i, j, 1 + rnd.nextInt(9));
                    else g.addEdge(j, i, 1 + rnd.nextInt(9));
                }
        g.circleLayout();
        Layouts.force(g, 350);
        return g;
    }

    private static Graph make(boolean directed, boolean weighted, Object[][] nodes, Object[][] edges) {
        Graph g = new Graph();
        g.setDirected(directed);
        g.setWeighted(weighted);
        for (Object[] nd : nodes) g.addNode((String) nd[0], (Double) nd[1], (Double) nd[2]);
        for (Object[] e : edges) {
            double w = e.length > 2 ? (Double) e[2] : 1.0;
            g.addEdge(g.indexOf((String) e[0]), g.indexOf((String) e[1]), w);
        }
        return g;
    }
}
