package graflab.ui.tabs;

import graflab.algo.AnalysisResult;
import graflab.algo.Connectivity;
import graflab.model.Graph;
import graflab.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.Set;

/**
 * Barcha juftliklar orasidagi bog'lanish darajasi: λ(u,v) va κ(u,v) matritsalari (Menger teoremasi, maksimal oqim).
 */
public class ConnectivityTab extends AlgoTab {

    private final MatrixPanel matrix = new MatrixPanel();
    private final Chip chipL, chipK;
    private final FloydTab.InfoBox kMin = new FloydTab.InfoBox("Graf bog'lanishi (minimum)", Theme.RED);
    private final FloydTab.InfoBox kMax = new FloydTab.InfoBox("Eng mustahkam juftlik", Theme.GREEN);
    private final FloydTab.InfoBox kAvg = new FloydTab.InfoBox("O'rtacha qiymat", Theme.YELLOW);
    private final FloydTab.InfoBox kSel = new FloydTab.InfoBox("Tanlangan juftlik", Theme.PINK);
    private final JLabel info = Theme.wrap("", 12.5f, Theme.TEXT);
    private boolean byNodes;
    private int[][] data;
    private Graph cachedFor;
    private AnalysisResult cachedResult;

    public ConnectivityTab(AppContext app) {
        super(app, "Bog'lanish darajasi λ / κ", Theme.GREEN);
        setLayout(new BorderLayout(12, 10));
        chipL = new Chip("λ(u,v) — qirra bog'lanishi", Theme.GREEN, () -> setMode(false));
        chipK = new Chip("κ(u,v) — tugun bog'lanishi", Theme.PINK, () -> setMode(true));
        JPanel top = Theme.transparent(new BorderLayout(0, 6));
        top.add(Theme.row(6, chipL, chipK), BorderLayout.NORTH);
        top.add(info, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        matrix.setEmptyText("Graf bo'sh");
        matrix.setOnClick(this::showPair);
        add(scroll(matrix), BorderLayout.CENTER);

        JPanel kp = Theme.transparent(new GridLayout(4, 1, 0, 8));
        kp.add(kMin);
        kp.add(kMax);
        kp.add(kAvg);
        kp.add(kSel);
        JScrollPane kpScroll = ScrollBox.of(kp);
        kpScroll.setPreferredSize(new Dimension(230, 10));
        add(kpScroll, BorderLayout.EAST);
        setMode(false);
    }

    private void setMode(boolean nodes) {
        byNodes = nodes;
        chipL.setOn(!nodes);
        chipK.setOn(nodes);
        cachedResult = null;
        refresh();
    }

    @Override
    public void refresh() {
        Graph g = app.graph();
        AnalysisResult r = app.result();
        String sym = byNodes ? "κ" : "λ";
        info.setText("<html><b>" + sym + "(u,v)</b> — u va v ni ajratish uchun olib tashlash kerak bo'lgan eng kam "
                + (byNodes ? "<b>tugunlar</b>" : "<b>qirralar</b>") + " soni. Menger teoremasi: bu son "
                + (byNodes ? "tugun bo'yicha kesishmaydigan" : "qirra bo'yicha kesishmaydigan") + " yo'llar soniga teng; "
                + "har bir juftlik uchun Edmonds–Karp maksimal oqimi hisoblanadi. "
                + "<span style='color:" + Theme.hex(Theme.MUTED) + "'>Katakni bosing — mustaqil yo'llar grafda ko'rsatiladi.</span></html>");
        kSel.set("katakni bosing");
        int n = g.n();
        if (n < 2) {
            matrix.setData(null, new String[0], null, -1, true);
            kMin.set("—");
            kMax.set("—");
            kAvg.set("—");
            return;
        }
        if (cachedResult != r || cachedFor != g) {
            data = Connectivity.matrix(g, byNodes);
            cachedResult = r;
            cachedFor = g;
        }
        double[][] d = new double[n][n];
        String[] labels = new String[n];
        int mn = Integer.MAX_VALUE, mx = -1, bi = 0, bj = 0, cnt = 0;
        double sum = 0;
        for (int i = 0; i < n; i++) {
            labels[i] = g.label(i);
            for (int j = 0; j < n; j++) {
                d[i][j] = data[i][j];
                if (i == j) continue;
                mn = Math.min(mn, data[i][j]);
                if (data[i][j] > mx) {
                    mx = data[i][j];
                    bi = i;
                    bj = j;
                }
                sum += data[i][j];
                cnt++;
            }
        }
        matrix.setData(d, labels, null, -1, true);
        kMin.set(sym + "(G) = " + mn + (mn == 0 ? "  (bog'lanmagan)" : mn == 1 ? "  (zaif)" : ""));
        kMax.set(g.label(bi) + " – " + g.label(bj) + " : " + mx);
        kAvg.set(String.format("%.2f", sum / cnt));
    }

    private void showPair(int i, int j) {
        Graph g = app.graph();
        if (i == j || i < 0 || j < 0 || i >= g.n() || j >= g.n()) return;
        Connectivity.Flow f = byNodes ? Connectivity.vertexFlow(g, i, j) : Connectivity.edgeFlow(g, i, j);
        String sym = byNodes ? "κ" : "λ";
        kSel.set(sym + "(" + g.label(i) + ", " + g.label(j) + ") = " + f.value());
        app.graphPanel().highlightEdges(f.flowEdges(), Set.of(i, j),
                sym + "(" + g.label(i) + ", " + g.label(j) + ") = " + f.value() + " ta mustaqil yo'l (Menger)");
    }

    public void demoPair() {
        Graph g = app.graph();
        if (g.n() < 2 || data == null) return;
        int bi = 0, bj = 1;
        for (int i = 0; i < g.n(); i++)
            for (int j = 0; j < g.n(); j++)
                if (i != j && data[i][j] > data[bi][bj]) {
                    bi = i;
                    bj = j;
                }
        showPair(bi, bj);
    }

    @Override
    public void onShow() {
        app.graphPanel().clearHighlights();
    }
}
