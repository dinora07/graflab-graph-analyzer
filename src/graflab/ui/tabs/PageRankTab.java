package graflab.ui.tabs;

import graflab.algo.AnalysisResult;
import graflab.algo.Insights;
import graflab.model.Graph;
import graflab.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * PageRank: so'nish koeffitsienti d, iteratsiyalar bo'yicha yaqinlashish grafigi va yakuniy reyting.
 */
public class PageRankTab extends AlgoTab {

    private static final Color[] LINE = {Theme.RED, Theme.YELLOW, Theme.GREEN, Theme.PINK,
            new Color(0xB91C1C), new Color(0xBE185D)};

    private final JSlider damp = new JSlider(50, 95, 85);
    private final JLabel dLbl = Theme.label("d = 0.85", Font.BOLD, 15, Theme.darker(Theme.PINK));
    private final JSlider iter = new JSlider(0, 1, 1);
    private final JLabel iLbl = Theme.label("", Font.BOLD, 12.5f, Theme.TEXT);
    private final JLabel info = Theme.wrap("", 12.5f, Theme.TEXT);
    private final LineChartPanel line = new LineChartPanel();
    private final BarChartPanel bars = new BarChartPanel();
    private boolean syncing;

    public PageRankTab(AppContext app) {
        super(app, "PageRank", Theme.PINK);
        setLayout(new BorderLayout(14, 0));

        JPanel ctl = Theme.transparent(null);
        ctl.setLayout(new BoxLayout(ctl, BoxLayout.Y_AXIS));
        ctl.add(left(Theme.label("So'nish koeffitsienti", Font.BOLD, 13.5f, Theme.TEXT)));
        ctl.add(left(dLbl));
        damp.setOpaque(false);
        damp.addChangeListener(e -> {
            dLbl.setText(String.format("d = %.2f", damp.getValue() / 100.0));
            if (!syncing && !damp.getValueIsAdjusting()) app.setDamping(damp.getValue() / 100.0);
        });
        ctl.add(left(damp));
        ctl.add(left(Theme.wrap("Foydalanuvchi d ehtimol bilan havola bo'yicha o'tadi, 1−d ehtimol bilan tasodifiy sahifaga «sakraydi».", 11.5f, Theme.MUTED)));
        ctl.add(Box.createVerticalStrut(14));
        ctl.add(left(Theme.label("Iteratsiya", Font.BOLD, 13.5f, Theme.TEXT)));
        iter.setOpaque(false);
        iter.addChangeListener(e -> {
            if (!syncing) showIteration(iter.getValue());
        });
        ctl.add(left(iter));
        ctl.add(left(iLbl));
        ctl.add(Box.createVerticalStrut(8));
        ModernButton play = new ModernButton("Iteratsiyalarni ko'rsatish", Theme.PINK);
        Timer t = new Timer(350, null);
        t.addActionListener(e -> {
            if (iter.getValue() >= iter.getMaximum()) t.stop();
            else iter.setValue(iter.getValue() + 1);
        });
        play.addActionListener(e -> {
            iter.setValue(0);
            t.restart();
        });
        ctl.add(left(play));
        ctl.add(Box.createVerticalStrut(10));
        ctl.add(left(info));
        JScrollPane ctlScroll = ScrollBox.of(ctl);
        ctlScroll.setPreferredSize(new Dimension(240, 10));
        add(ctlScroll, BorderLayout.WEST);

        JPanel charts = Theme.transparent(new GridLayout(1, 2, 14, 0));
        charts.add(line);
        charts.add(scroll(bars));
        add(charts, BorderLayout.CENTER);
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    @Override
    public void refresh() {
        AnalysisResult r = app.result();
        Graph g = app.graph();
        syncing = true;
        damp.setValue((int) Math.round(app.damping() * 100));
        if (r == null || r.n == 0) {
            line.setSeries("Ma'lumot yo'q", "iteratsiya", List.of());
            bars.setBars("Ma'lumot yo'q", List.of());
            syncing = false;
            return;
        }
        List<double[]> its = r.pr.iterations();
        iter.setMaximum(its.size() - 1);
        iter.setValue(its.size() - 1);
        syncing = false;

        Integer[] idx = new Integer[r.n];
        for (int i = 0; i < r.n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Double.compare(r.pagerank[b], r.pagerank[a]));
        double[] x = new double[its.size()];
        for (int q = 0; q < x.length; q++) x[q] = q;
        List<LineChartPanel.Series> ss = new ArrayList<>();
        for (int q = 0; q < Math.min(6, r.n); q++) {
            int v = idx[q];
            double[] y = new double[its.size()];
            for (int s = 0; s < y.length; s++) y[s] = its.get(s)[v];
            ss.add(new LineChartPanel.Series(g.label(v), x, y, LINE[q], q >= 4));
        }
        line.setSeries("Yaqinlashish: top " + ss.size() + " tugun", "iteratsiya", ss);

        double mx = Math.max(1e-12, r.pagerank[idx[0]]);
        List<BarChartPanel.Bar> bl = new ArrayList<>();
        for (int q = 0; q < Math.min(12, r.n); q++) {
            int v = idx[q];
            bl.add(new BarChartPanel.Bar(g.label(v), r.pagerank[v], Insights.fmt(r.pagerank[v]),
                    Theme.mix(Color.WHITE, Theme.PINK, 0.35 + 0.65 * r.pagerank[v] / mx)));
        }
        bars.setBars("Yakuniy PageRank (yig'indisi = 1)", bl);
        info.setText("<html><b>" + r.pr.converged() + "</b> ta iteratsiyada yaqinlashdi (ε = 10<sup>−6</sup>).<br>"
                + "Eng yuqori: <b>" + g.label(idx[0]) + "</b> = " + Insights.fmt(r.pagerank[idx[0]])
                + (g.isDirected() ? "" : "<br><span style='color:" + Theme.hex(Theme.MUTED)
                + "'>Yo'naltirilmagan grafda PageRank darajaga yaqin bo'ladi — «Test 5» namunasini sinang.</span>")
                + "</html>");
        showIteration(iter.getValue());
    }

    private void showIteration(int s) {
        AnalysisResult r = app.result();
        if (r == null || r.n == 0) return;
        List<double[]> its = r.pr.iterations();
        s = Math.max(0, Math.min(s, its.size() - 1));
        line.setMarker(s);
        iLbl.setText("Iteratsiya " + s + " / " + (its.size() - 1) + (s == 0 ? "  (hammasi 1/n)" : ""));
        if (isShowing()) app.graphPanel().setMetricOverride(s == its.size() - 1 ? null : its.get(s));
    }

    @Override
    public void onShow() {
        app.graphPanel().clearHighlights();
        app.graphPanel().setColorMode(GraphPanel.ColorMode.PAGERANK);
    }

    @Override
    public void onHide() {
        app.graphPanel().setColorMode(GraphPanel.ColorMode.PALETTE);
    }
}
