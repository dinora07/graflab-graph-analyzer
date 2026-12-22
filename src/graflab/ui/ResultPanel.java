package graflab.ui;

import graflab.algo.AnalysisResult;
import graflab.algo.Insights;
import graflab.model.Graph;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * O'ng panel: "Grafni tahlil qilish" tugmasi, asosiy xulosa, ko'rsatkichlar, yetakchilar,
 * zaif nuqtalar va avtomatik xulosalar.
 */
public class ResultPanel extends JPanel {

    private final AppContext app;
    private final RoundedPanel verdict = new RoundedPanel(new BorderLayout(12, 4));
    private final JLabel verdictTitle = Theme.wrap("", 17, Theme.darker(Theme.RED));
    private final JLabel verdictText = Theme.wrap("", 12.5f, Theme.TEXT);
    private final Kpi kN = new Kpi("Tugunlar (V)", Theme.RED), kM = new Kpi("Qirralar (E)", Theme.YELLOW),
            kC = new Kpi("Komponentlar", Theme.GREEN), kT = new Kpi("Bajarilish vaqti", Theme.PINK);
    private final Leader lDeg = new Leader("DARAJA", Theme.RED), lClo = new Leader("CLOSENESS", Theme.YELLOW),
            lBet = new Leader("BETWEENNESS", Theme.GREEN), lPr = new Leader("PAGERANK", Theme.PINK);
    private final JLabel weak = Theme.wrap("", 12.5f, Theme.TEXT);
    private final JLabel summary = Theme.wrap("", 12.5f, Theme.TEXT);

    public ResultPanel(AppContext app) {
        this.app = app;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        ModernButton run = new ModernButton("Grafni tahlil qilish", Theme.GREEN);
        run.setFont(Theme.font(Font.BOLD, 15));
        run.setBorder(Theme.pad(13, 14, 13, 14));
        run.addActionListener(e -> app.graphChanged("Tahlil yakunlandi: 7 ta algoritm bajarildi"));
        add(full(run));
        add(Box.createVerticalStrut(12));

        // asosiy xulosa
        verdict.setBorder(Theme.pad(14, 16, 14, 16));
        JComponent icon = new JComponent() {
            {
                setPreferredSize(new Dimension(46, 46));
            }

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Theme.hq(g);
                g.setColor(Theme.RED);
                g.fillOval(0, 0, 46, 46);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // toj
                int[] xs = {12, 12, 18, 23, 28, 34, 34};
                int[] ys = {32, 18, 25, 15, 25, 18, 32};
                g.drawPolyline(xs, ys, xs.length);
                g.drawLine(12, 32, 34, 32);
                g.dispose();
            }
        };
        verdict.add(icon, BorderLayout.WEST);
        JPanel vt = Theme.transparent(new BorderLayout(0, 4));
        vt.add(verdictTitle, BorderLayout.NORTH);
        vt.add(verdictText, BorderLayout.CENTER);
        verdict.add(vt, BorderLayout.CENTER);
        add(full(verdict));
        add(Box.createVerticalStrut(12));

        JPanel kpis = Theme.transparent(new GridLayout(2, 2, 10, 10));
        kpis.add(kN);
        kpis.add(kM);
        kpis.add(kC);
        kpis.add(kT);
        add(full(kpis));
        add(Box.createVerticalStrut(12));

        JPanel leaders = Theme.transparent(new GridLayout(2, 2, 10, 10));
        leaders.add(lDeg);
        leaders.add(lClo);
        leaders.add(lBet);
        leaders.add(lPr);
        add(full(Theme.label("  Markaziylik yetakchilari", Font.BOLD, 13.5f, Theme.TEXT)));
        add(Box.createVerticalStrut(8));
        add(full(leaders));
        add(Box.createVerticalStrut(12));

        RoundedPanel wk = new RoundedPanel(new BorderLayout(0, 6));
        wk.fill(Theme.tint(Theme.PINK)).stroke(Theme.mix(Theme.PINK, Color.WHITE, .55)).accent(Theme.PINK, false);
        wk.add(Theme.label("Zaif nuqtalar (Tarjan)", Font.BOLD, 14, Theme.darker(Theme.PINK)), BorderLayout.NORTH);
        wk.add(weak, BorderLayout.CENTER);
        ModernButton showWeak = new ModernButton("Grafda ko'rsatish", Theme.PINK);
        showWeak.addActionListener(e -> {
            AnalysisResult r = app.result();
            if (r != null) app.graphPanel().showWeakPoints(r.cuts.articulation(), r.cuts.bridges());
        });
        wk.add(showWeak, BorderLayout.SOUTH);
        add(full(wk));
        add(Box.createVerticalStrut(12));

        RoundedPanel sm = new RoundedPanel(new BorderLayout(0, 6));
        sm.fill(Theme.tint(Theme.GREEN)).stroke(Theme.mix(Theme.GREEN, Color.WHITE, .55)).accent(Theme.GREEN, false);
        sm.add(Theme.label("Xulosa", Font.BOLD, 14, Theme.darker(Theme.GREEN)), BorderLayout.NORTH);
        sm.add(summary, BorderLayout.CENTER);
        add(full(sm));
        add(Box.createVerticalGlue());
    }

    private static JComponent full(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height + 300));
        return c;
    }

    public void update() {
        Graph g = app.graph();
        AnalysisResult r = app.result();
        kN.set(String.valueOf(g.n()));
        kM.set(String.valueOf(g.m()));
        if (r == null || r.n == 0) {
            verdictTitle.setText("<html><b>Graf bo'sh</b></html>");
            verdictText.setText("<html>Chap paneldan namunani yuklang yoki tugun va qirralarni kiriting.</html>");
            verdict.fill(Theme.SOFT).stroke(Theme.BORDER);
            kC.set("0");
            kT.set("0 ms");
            for (Leader l : new Leader[]{lDeg, lClo, lBet, lPr}) l.set("—", "");
            weak.setText("<html>—</html>");
            summary.setText("<html>—</html>");
            return;
        }
        int top = r.top();
        verdict.fill(Theme.tint(Theme.RED)).stroke(Theme.mix(Theme.RED, Color.WHITE, .5));
        verdictTitle.setText("<html><b>ENG MARKAZIY TUGUN: " + g.label(top) + "</b></html>");
        verdictText.setText("<html>Umumiy ball <b>" + Insights.f2(r.score[top]) + "</b> — Degree, Closeness, Betweenness va PageRank o'rtachasi.</html>");
        kC.set(String.valueOf(r.stats.components()));
        kT.set(String.format("%.3f ms", r.totalMs()));
        int d = AnalysisResult.argmax(r.degree), c = AnalysisResult.argmax(r.closeness),
                b = AnalysisResult.argmax(r.betweenness), p = AnalysisResult.argmax(r.pagerank);
        lDeg.set(g.label(d), "deg = " + r.degree[d]);
        lClo.set(g.label(c), Insights.fmt(r.closeness[c]));
        lBet.set(g.label(b), Insights.fmt(r.betweenness[b]));
        lPr.set(g.label(p), Insights.fmt(r.pagerank[p]));
        StringBuilder w = new StringBuilder("<html>Kesish tugunlari: <b>");
        if (r.cuts.articulation().isEmpty()) w.append("yo'q");
        else for (int i = 0; i < r.cuts.articulation().size(); i++)
            w.append(i > 0 ? ", " : "").append(g.label(r.cuts.articulation().get(i)));
        w.append("</b><br>Ko'priklar: <b>");
        if (r.cuts.bridges().isEmpty()) w.append("yo'q");
        else for (int i = 0; i < r.cuts.bridges().size(); i++) {
            int[] br = r.cuts.bridges().get(i);
            w.append(i > 0 ? ", " : "").append(g.label(br[0])).append("–").append(g.label(br[1]));
        }
        weak.setText(w.append("</b></html>").toString());
        List<String> ins = Insights.build(g, r);
        StringBuilder s = new StringBuilder("<html>");
        for (String line : ins) s.append("• ").append(line).append("<br>");
        summary.setText(s.append("</html>").toString());
        revalidate();
    }

    /** Kichik ko'rsatkich kartochkasi. */
    static class Kpi extends RoundedPanel {
        private final JLabel value = Theme.label("0", Font.BOLD, 22, Theme.TEXT);

        Kpi(String title, Color c) {
            super(new BorderLayout(0, 2));
            accent(c, true);
            setBorder(Theme.pad(12, 12, 10, 12));
            add(Theme.label(title, Font.BOLD, 11.5f, Theme.MUTED), BorderLayout.NORTH);
            value.setFont(Theme.mono(Font.BOLD, 20));
            add(value, BorderLayout.CENTER);
        }

        void set(String v) {
            value.setText(v);
        }
    }

    /** Markaziylik yetakchisi kartochkasi. */
    static class Leader extends RoundedPanel {
        private final Pill node;
        private final JLabel val = Theme.label("", Font.BOLD, 13, Theme.TEXT);

        Leader(String title, Color c) {
            super(new BorderLayout(0, 6));
            fill(Theme.tint(c)).stroke(Theme.mix(c, Color.WHITE, .55)).shadow(false);
            setBorder(Theme.pad(10, 12, 10, 12));
            add(Theme.label(title, Font.BOLD, 11, Theme.darker(c)), BorderLayout.NORTH);
            node = new Pill("—", c).solid();
            JPanel row = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 6, 0));
            row.add(node);
            val.setFont(Theme.mono(Font.BOLD, 13));
            row.add(val);
            add(row, BorderLayout.CENTER);
        }

        void set(String label, String value) {
            node.setText(label);
            val.setText(value);
        }
    }
}
