package graflab.ui.tabs;

import graflab.algo.AnalysisResult;
import graflab.algo.Insights;
import graflab.model.Graph;
import graflab.ui.*;
import graflab.ui.GraphPanel.ColorMode;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Markaziylik ko'rsatkichlari jadvali va tanlangan ko'rsatkich bo'yicha reyting.
 */
public class CentralityTab extends AlgoTab {

    private static final String[] COLS = {"Tugun", "Daraja", "Degree C", "Closeness", "Betweenness", "PageRank", "Umumiy ball"};

    private final DefaultTableModel model = new DefaultTableModel(COLS, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 ? String.class : c == 1 ? Integer.class : Double.class;
        }
    };
    private final JTable table = new JTable(model);
    private final BarChartPanel chart = new BarChartPanel();
    private final JLabel info = Theme.wrap("", 12.5f, Theme.TEXT);
    private final Map<ColorMode, Chip> chips = new EnumMap<>(ColorMode.class);
    private ColorMode mode = ColorMode.DEGREE;
    private double[] colMax = new double[COLS.length];

    public CentralityTab(AppContext app) {
        super(app, "Markaziylik", Theme.RED);
        setLayout(new BorderLayout(0, 10));

        JPanel top = Theme.transparent(new BorderLayout(0, 6));
        JPanel chipRow = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chipRow.add(Theme.label("Grafni bo'yash:", Font.BOLD, 12.5f, Theme.MUTED));
        Color[] cs = {Theme.MUTED, Theme.RED, Theme.YELLOW, Theme.GREEN, Theme.PINK};
        for (ColorMode m : ColorMode.values()) {
            Chip c = new Chip(m.title, cs[m.ordinal()], () -> setMode(m));
            chips.put(m, c);
            chipRow.add(c);
        }
        top.add(chipRow, BorderLayout.NORTH);
        top.add(info, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        styleTable();
        JPanel center = Theme.transparent(new BorderLayout(14, 0));
        RoundedPanel tw = new RoundedPanel(new BorderLayout());
        tw.shadow(false).stroke(Theme.BORDER);
        tw.setBorder(Theme.pad(4, 4, 4, 4));
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        tw.add(sp);
        center.add(tw, BorderLayout.CENTER);
        JScrollPane chartScroll = scroll(chart);
        chartScroll.setPreferredSize(new Dimension(340, 10));
        center.add(chartScroll, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);
        setMode(ColorMode.DEGREE);
    }

    private void styleTable() {
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(Theme.tint(Theme.PINK));
        table.setSelectionForeground(Theme.TEXT);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader h = table.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setFont(Theme.font(Font.BOLD, 12));
                l.setForeground(Theme.MUTED);
                l.setBackground(Theme.SOFT);
                l.setOpaque(true);
                l.setHorizontalAlignment(c == 0 ? LEFT : CENTER);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, colColor(c)), Theme.pad(6, 8, 6, 8)));
                return l;
            }
        });
        h.setPreferredSize(new Dimension(10, 34));
        table.setDefaultRenderer(Object.class, new HeatRenderer());
        table.setDefaultRenderer(Integer.class, new HeatRenderer());
        table.setDefaultRenderer(Double.class, new HeatRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int vr = table.getSelectedRow();
            if (vr < 0) return;
            int i = table.convertRowIndexToModel(vr);
            AnalysisResult r = app.result();
            Graph g = app.graph();
            if (r == null || i >= r.n) return;
            app.graphPanel().highlightEdges(Set.of(), Set.of(i), g.label(i) + ": daraja " + r.degree[i]
                    + ", closeness " + Insights.fmt(r.closeness[i]) + ", betweenness " + Insights.fmt(r.betweenness[i])
                    + ", PageRank " + Insights.fmt(r.pagerank[i]));
        });
    }

    private static Color colColor(int c) {
        return switch (c) {
            case 1, 2 -> Theme.RED;
            case 3 -> Theme.YELLOW;
            case 4 -> Theme.GREEN;
            case 5 -> Theme.PINK;
            case 6 -> Theme.PINK;
            default -> Theme.BORDER;
        };
    }

    private class HeatRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            int mc = t.convertColumnIndexToModel(c);
            String text = v instanceof Double d ? Insights.fmt(d) : String.valueOf(v);
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, text, sel, false, r, c);
            l.setBorder(Theme.pad(0, 6, 0, 6));
            l.setHorizontalAlignment(mc == 0 ? LEFT : CENTER);
            l.setFont(mc == 0 ? Theme.font(Font.BOLD, 13) : Theme.mono(Font.PLAIN, 13));
            l.setForeground(Theme.TEXT);
            if (!sel) {
                Color bg = Color.WHITE;
                if (mc > 0 && v instanceof Number num && colMax[mc] > 0) {
                    double q = num.doubleValue() / colMax[mc];
                    bg = Theme.mix(Color.WHITE, colColor(mc), 0.05 + 0.32 * q);
                    if (q >= 0.999) l.setFont(Theme.mono(Font.BOLD, 13));
                }
                l.setBackground(bg);
            }
            return l;
        }
    }

    private void setMode(ColorMode m) {
        mode = m;
        chips.forEach((k, c) -> c.setOn(k == m));
        if (isShowing()) {
            app.graphPanel().setColorMode(m);
            app.graphPanel().clearHighlights();
        }
        updateChart();
    }

    private double[] metric(AnalysisResult r) {
        return switch (mode) {
            case DEGREE -> r.degreeC;
            case CLOSENESS -> r.closeness;
            case BETWEENNESS -> r.betweenness;
            case PAGERANK -> r.pagerank;
            case PALETTE -> r.score;
        };
    }

    private void updateChart() {
        AnalysisResult r = app.result();
        Graph g = app.graph();
        String[] texts = {
                "<b>Umumiy ball</b> — to'rtala ko'rsatkichning (eng kattasiga nisbatan) o'rtachasi. Graf palitra ranglarida.",
                "<b>Degree centrality</b> = deg(v) / (n − 1). Ko'p bevosita aloqaga ega tugun — «mashhur».",
                "<b>Closeness</b> = (r / (n−1)) · (r / Σ d(v,u)). Hammaga eng yaqin tugun — xabar tez tarqatadi (Floyd–Warshall masofalari asosida).",
                "<b>Betweenness</b> = Σ σ<sub>st</sub>(v) / σ<sub>st</sub>. Eng qisqa yo'llar ko'p o'tadigan «ko'prik» tugun (Brandes algoritmi).",
                "<b>PageRank</b>: PR(v) = (1−d)/n + d · Σ PR(u)/out(u). Muhim tugunlardan havola olgan tugun muhimroq."
        };
        info.setText("<html>" + texts[mode.ordinal()] + "<br><span style='color:" + Theme.hex(Theme.MUTED)
                + "'>Jadval qatorini bosing — tugun grafda ajratiladi.</span></html>");
        if (r == null || r.n == 0) {
            chart.setBars("Ma'lumot yo'q", List.of());
            return;
        }
        double[] v = metric(r);
        Integer[] idx = new Integer[r.n];
        for (int i = 0; i < r.n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Double.compare(v[b], v[a]));
        double mx = Math.max(1e-12, v[idx[0]]);
        Color c = switch (mode) {
            case DEGREE -> Theme.RED;
            case CLOSENESS -> Theme.YELLOW;
            case BETWEENNESS -> Theme.GREEN;
            default -> Theme.PINK;
        };
        List<BarChartPanel.Bar> bars = new ArrayList<>();
        for (int q = 0; q < Math.min(12, r.n); q++) {
            int i = idx[q];
            bars.add(new BarChartPanel.Bar(g.label(i), v[i], Insights.fmt(v[i]),
                    Theme.mix(Color.WHITE, c, 0.35 + 0.65 * v[i] / mx)));
        }
        String name = mode == ColorMode.PALETTE ? "Umumiy ball" : mode.title;
        chart.setBars(name + " bo'yicha reyting (top " + bars.size() + ")", bars);
    }

    @Override
    public void refresh() {
        AnalysisResult r = app.result();
        Graph g = app.graph();
        model.setRowCount(0);
        Arrays.fill(colMax, 0);
        if (r != null) {
            for (int i = 0; i < r.n; i++) {
                Object[] row = {g.label(i), r.degree[i], r.degreeC[i], r.closeness[i], r.betweenness[i], r.pagerank[i], r.score[i]};
                model.addRow(row);
                for (int c = 1; c < row.length; c++) colMax[c] = Math.max(colMax[c], ((Number) row[c]).doubleValue());
            }
        }
        updateChart();
    }

    @Override
    public void onShow() {
        app.graphPanel().setColorMode(mode);
        app.graphPanel().clearHighlights();
    }

    @Override
    public void onHide() {
        app.graphPanel().setColorMode(ColorMode.PALETTE);
    }

    public void setModeByName(ColorMode m) {
        setMode(m);
    }
}
