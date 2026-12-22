package graflab.ui.tabs;

import graflab.algo.AnalysisResult;
import graflab.algo.Insights;
import graflab.algo.Robustness;
import graflab.model.Graph;
import graflab.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tarmoq barqarorligi: tugun ishdan chiqsa nima bo'ladi? Oldin / keyin taqqoslash va eng kritik tugunlar.
 */
public class RobustnessTab extends AlgoTab {

    private final JComboBox<String> nodes = new JComboBox<>();
    private final Cmp cComp = new Cmp("Komponentlar", Theme.RED, false);
    private final Cmp cShare = new Cmp("Eng katta qism", Theme.YELLOW, true);
    private final Cmp cEff = new Cmp("Samaradorlik", Theme.GREEN, true);
    private final Cmp cAvg = new Cmp("O'rtacha masofa", Theme.PINK, false);
    private final BarChartPanel chart = new BarChartPanel();
    private final JLabel verdict = Theme.wrap("", 13, Theme.TEXT);
    private List<Robustness.Impact> impacts = List.of();
    private AnalysisResult cached;

    public RobustnessTab(AppContext app) {
        super(app, "Barqarorlik", Theme.PINK);
        setLayout(new BorderLayout(14, 0));

        JPanel ctl = Theme.transparent(null);
        ctl.setLayout(new BoxLayout(ctl, BoxLayout.Y_AXIS));
        ctl.add(left(Theme.label("Tugunni tanlang", Font.BOLD, 13.5f, Theme.TEXT)));
        ctl.add(Box.createVerticalStrut(6));
        nodes.setFont(Theme.font(Font.PLAIN, 13));
        ctl.add(left(nodes));
        ctl.add(Box.createVerticalStrut(8));
        ModernButton fail = new ModernButton("Ishdan chiqarish", Theme.RED);
        fail.addActionListener(e -> app.simulateFailure(nodes.getSelectedIndex()));
        ModernButton crit = new ModernButton("Eng kritik tugun", Theme.PINK);
        crit.addActionListener(e -> {
            if (!impacts.isEmpty()) app.simulateFailure(impacts.get(0).node());
        });
        ModernButton restore = new ModernButton("Tiklash", Theme.GREEN);
        restore.addActionListener(e -> restore());
        ModernButton weak = new ModernButton("Zaif nuqtalar (Tarjan)", Theme.YELLOW);
        weak.addActionListener(e -> {
            AnalysisResult r = app.result();
            if (r == null) return;
            app.graphPanel().setRemoved(-1);
            app.graphPanel().showWeakPoints(r.cuts.articulation(), r.cuts.bridges());
            Graph g = app.graph();
            verdict.setText("<html><b>Kesish tugunlari:</b> " + names(g, r.cuts.articulation()) + "<br><b>Ko'priklar:</b> "
                    + bridges(g, r.cuts.bridges()) + "<br><span style='color:" + Theme.hex(Theme.MUTED)
                    + "'>Ulardan biri yo'qolsa, graf bo'laklarga ajraladi.</span></html>");
        });
        for (ModernButton b : new ModernButton[]{fail, crit, restore, weak}) {
            ctl.add(left(b));
            ctl.add(Box.createVerticalStrut(8));
        }
        ctl.add(Box.createVerticalStrut(4));
        ctl.add(left(verdict));
        JScrollPane ctlScroll = ScrollBox.of(ctl);
        ctlScroll.setPreferredSize(new Dimension(240, 10));
        add(ctlScroll, BorderLayout.WEST);

        JPanel right = Theme.transparent(new BorderLayout(0, 10));
        JPanel cmp = Theme.transparent(new GridLayout(1, 4, 10, 0));
        cmp.add(cComp);
        cmp.add(cShare);
        cmp.add(cEff);
        cmp.add(cAvg);
        right.add(cmp, BorderLayout.NORTH);
        right.add(scroll(chart), BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    private static String names(Graph g, List<Integer> l) {
        if (l.isEmpty()) return "yo'q";
        StringBuilder sb = new StringBuilder();
        for (int v : l) sb.append(sb.isEmpty() ? "" : ", ").append(g.label(v));
        return sb.toString();
    }

    private static String bridges(Graph g, List<int[]> l) {
        if (l.isEmpty()) return "yo'q";
        StringBuilder sb = new StringBuilder();
        for (int[] b : l) sb.append(sb.isEmpty() ? "" : ", ").append(g.label(b[0])).append("–").append(g.label(b[1]));
        return sb.toString();
    }

    @Override
    public void refresh() {
        Graph g = app.graph();
        AnalysisResult r = app.result();
        int sel = nodes.getSelectedIndex();
        nodes.removeAllItems();
        for (int i = 0; i < g.n(); i++) nodes.addItem(g.label(i));
        if (r == null || r.n == 0) {
            impacts = List.of();
            chart.setBars("Ma'lumot yo'q", List.of());
            return;
        }
        if (cached != r) {
            impacts = Robustness.impacts(g, r.stats);
            cached = r;
        }
        if (sel < 0 || sel >= g.n()) sel = impacts.isEmpty() ? 0 : impacts.get(0).node();
        nodes.setSelectedIndex(sel);
        List<BarChartPanel.Bar> bars = new ArrayList<>();
        double mx = impacts.isEmpty() ? 1 : Math.max(1e-9, impacts.get(0).drop());
        for (int q = 0; q < Math.min(12, impacts.size()); q++) {
            Robustness.Impact im = impacts.get(q);
            double t = im.drop() / mx;
            bars.add(new BarChartPanel.Bar(g.label(im.node()), im.drop() * 100,
                    String.format("−%.1f%%", im.drop() * 100), Theme.heat(t)));
        }
        chart.setBars("Tugun yo'qolsa samaradorlik qancha tushadi (eng kritiklar)", bars);
        showStats(r.stats, null);
        verdict.setText("<html>Tugunni tanlab <b>«Ishdan chiqarish»</b>ni bosing yoki grafda tugunni o'ng tugma bilan bosing.</html>");
    }

    private void showStats(Robustness.Stats b, Robustness.Stats a) {
        cComp.set(b.components(), a == null ? null : (double) a.components(), "%.0f");
        cShare.set(b.connectedShare() * 100, a == null ? null : a.connectedShare() * 100, "%.0f%%");
        cEff.set(b.efficiency(), a == null ? null : a.efficiency(), "%.3f");
        cAvg.set(b.avgDist(), a == null ? null : a.avgDist(), "%.2f");
    }

    /** Tugunni olib tashlash simulyatsiyasi (MainFrame chaqiradi). */
    public void simulate(int v) {
        Graph g = app.graph();
        AnalysisResult r = app.result();
        if (r == null || v < 0 || v >= g.n()) return;
        nodes.setSelectedIndex(v);
        Robustness.Impact im = Robustness.impactOf(g, r.stats, v);
        app.graphPanel().clearHighlights();
        app.graphPanel().setRemoved(v);
        showStats(r.stats, im.after());
        int rank = 1;
        for (Robustness.Impact x : impacts) {
            if (x.node() == v) break;
            rank++;
        }
        boolean cut = r.cuts.articulation().contains(v);
        Color c = im.drop() > 0.25 ? Theme.RED : im.drop() > 0.1 ? Theme.YELLOW : Theme.GREEN;
        String lvl = im.drop() > 0.25 ? "KRITIK" : im.drop() > 0.1 ? "O'RTACHA" : "KAM TA'SIR";
        verdict.setText("<html><span style='color:" + Theme.hex(Theme.darker(c)) + "'><b>" + lvl + "</b></span>: "
                + "<b>" + g.label(v) + "</b> yo'qolsa samaradorlik <b>" + String.format("%.1f%%", im.drop() * 100)
                + "</b> ga tushadi" + (cut ? ", graf <b>" + im.after().components() + "</b> bo'lakka ajraladi" : "")
                + ".<br>Kritiklik reytingi: <b>" + rank + " / " + g.n() + "</b></html>");
    }

    private void restore() {
        app.graphPanel().setRemoved(-1);
        app.graphPanel().clearHighlights();
        AnalysisResult r = app.result();
        if (r != null) showStats(r.stats, null);
        verdict.setText("<html><span style='color:" + Theme.hex(Theme.darker(Theme.GREEN)) + "'><b>Tarmoq tiklandi.</b></span></html>");
    }

    @Override
    public void onShow() {
        app.graphPanel().clearHighlights();
    }

    @Override
    public void onHide() {
        app.graphPanel().setRemoved(-1);
    }

    /** Oldin → keyin taqqoslash kartasi. */
    private static class Cmp extends RoundedPanel {
        private final JLabel before = Theme.label("—", Font.BOLD, 20, Theme.TEXT);
        private final JLabel after = Theme.label("", Font.BOLD, 13, Theme.MUTED);
        private final boolean higherBetter;

        Cmp(String title, Color c, boolean higherBetter) {
            super(new BorderLayout(0, 2));
            this.higherBetter = higherBetter;
            accent(c, true);
            setBorder(Theme.pad(10, 12, 10, 12));
            add(Theme.label(title, Font.BOLD, 11.5f, Theme.MUTED), BorderLayout.NORTH);
            add(before, BorderLayout.CENTER);
            add(after, BorderLayout.SOUTH);
        }

        void set(double b, Double a, String fmt) {
            before.setText(String.format(fmt, b));
            if (a == null) {
                after.setText("hozir");
                after.setForeground(Theme.MUTED);
                return;
            }
            boolean worse = higherBetter ? a < b - 1e-9 : a > b + 1e-9;
            after.setText("→ " + (Double.isInfinite(a) ? "∞" : String.format(fmt, a)) + (worse ? "  ▼" : "  ="));
            after.setForeground(worse ? Theme.darker(Theme.RED) : Theme.darker(Theme.GREEN));
        }
    }
}
