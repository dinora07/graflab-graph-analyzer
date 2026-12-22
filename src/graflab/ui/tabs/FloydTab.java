package graflab.ui.tabs;

import graflab.algo.AnalysisResult;
import graflab.algo.FloydWarshall;
import graflab.algo.Insights;
import graflab.model.Graph;
import graflab.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Floyd–Warshall qadamma-qadam: har bir k qadamda matritsa qanday yangilanishini ko'rsatadi.
 */
public class FloydTab extends AlgoTab {

    private final MatrixPanel matrix = new MatrixPanel();
    private final Pill stepPill = new Pill("Qadam —", Theme.YELLOW);
    private final JLabel head = Theme.label("Algoritmni ishga tushiring", Font.BOLD, 15, Theme.TEXT);
    private final JLabel explain = Theme.wrap("«Ishga tushirish» tugmasini bosing: har bir qadamda yangi oraliq tugun k orqali yo'llar tekshiriladi.", 12.5f, Theme.MUTED);
    private final InfoBox boxK = new InfoBox("Joriy k (oraliq tugun)", Theme.YELLOW);
    private final InfoBox boxCh = new InfoBox("Yangilangan kataklar", Theme.PINK);
    private final InfoBox boxF = new InfoBox("Formula", Theme.GREEN);
    private final ModernButton prev = ModernButton.ghost("← Oldingi"), next = ModernButton.ghost("Keyingi →");
    private final ModernButton auto = new ModernButton("Avto", Theme.YELLOW);
    private final JComboBox<String> from = new JComboBox<>(), to = new JComboBox<>();
    private final JLabel pathLbl = Theme.wrap("", 12.5f, Theme.TEXT);
    private final Timer timer;
    private int step = -1;

    public FloydTab(AppContext app) {
        super(app, "Floyd–Warshall qadamma-qadam", Theme.YELLOW);
        setLayout(new BorderLayout(14, 0));
        timer = new Timer(1100, e -> {
            if (!go(step + 1)) stopAuto();
        });

        // boshqaruv
        JPanel ctl = Theme.transparent(null);
        ctl.setLayout(new BoxLayout(ctl, BoxLayout.Y_AXIS));
        ModernButton run = new ModernButton("Ishga tushirish", Theme.PINK);
        run.addActionListener(e -> go(0));
        ModernButton finish = new ModernButton("Yakunlash", Theme.GREEN);
        finish.addActionListener(e -> {
            stopAuto();
            AnalysisResult r = app.result();
            if (r != null) go(r.floyd.steps.size() - 1);
        });
        prev.addActionListener(e -> go(step - 1));
        next.addActionListener(e -> go(step + 1));
        auto.addActionListener(e -> {
            if (timer.isRunning()) stopAuto();
            else {
                AnalysisResult r = app.result();
                if (r == null || r.n == 0) return;
                if (step < 0 || step >= r.floyd.steps.size() - 1) go(0);
                timer.start();
                auto.setText("Pauza");
            }
        });
        ctl.add(full(run));
        ctl.add(Box.createVerticalStrut(8));
        ctl.add(full(grid(prev, next)));
        ctl.add(Box.createVerticalStrut(8));
        ctl.add(full(grid(auto, finish)));
        ctl.add(Box.createVerticalStrut(6));
        ctl.add(full(Theme.wrap("Avto rejim: har 1.1 soniyada keyingi qadam", 11, Theme.MUTED)));
        ctl.add(Box.createVerticalStrut(14));
        ctl.add(full(Theme.label("Eng qisqa yo'l", Font.BOLD, 13.5f, Theme.TEXT)));
        ctl.add(Box.createVerticalStrut(6));
        from.setFont(Theme.font(Font.PLAIN, 13));
        to.setFont(Theme.font(Font.PLAIN, 13));
        ctl.add(full(grid(from, to)));
        ctl.add(Box.createVerticalStrut(6));
        ModernButton show = new ModernButton("Yo'lni ko'rsatish", Theme.YELLOW);
        show.addActionListener(e -> showPath(from.getSelectedIndex(), to.getSelectedIndex()));
        ctl.add(full(show));
        ctl.add(Box.createVerticalStrut(6));
        ctl.add(full(pathLbl));
        JScrollPane ctlScroll = ScrollBox.of(ctl);
        ctlScroll.setPreferredSize(new Dimension(240, 10));
        add(ctlScroll, BorderLayout.WEST);

        // matritsa
        JPanel right = Theme.transparent(new BorderLayout(12, 8));
        JPanel top = Theme.transparent(new BorderLayout(10, 4));
        JPanel tl = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tl.add(stepPill);
        tl.add(head);
        top.add(tl, BorderLayout.NORTH);
        top.add(explain, BorderLayout.CENTER);
        right.add(top, BorderLayout.NORTH);
        matrix.setEmptyText("Graf bo'sh");
        matrix.setOnClick(this::showPath);
        right.add(scroll(matrix), BorderLayout.CENTER);
        JPanel boxes = Theme.transparent(new GridLayout(3, 1, 0, 8));
        boxes.add(boxK);
        boxes.add(boxCh);
        boxes.add(boxF);
        boxF.set("<html>d[i][j] = min(d[i][j],<br>&nbsp;&nbsp;d[i][k] + d[k][j])</html>");
        JScrollPane boxScroll = ScrollBox.of(boxes);
        boxScroll.setPreferredSize(new Dimension(220, 10));
        right.add(boxScroll, BorderLayout.EAST);
        add(right, BorderLayout.CENTER);
    }

    private static JPanel grid(JComponent a, JComponent b) {
        JPanel p = Theme.transparent(new GridLayout(1, 2, 8, 0));
        p.add(a);
        p.add(b);
        return p;
    }

    private static JComponent full(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    private void stopAuto() {
        timer.stop();
        auto.setText("Avto");
    }

    /** k-qadamga o'tadi. @return o'tildimi */
    private boolean go(int s) {
        AnalysisResult r = app.result();
        if (r == null || r.n == 0) return false;
        List<FloydWarshall.Step> steps = r.floyd.steps;
        if (s < 0 || s >= steps.size()) return false;
        step = s;
        render();
        return true;
    }

    private void render() {
        AnalysisResult r = app.result();
        Graph g = app.graph();
        String[] labels = labels(g);
        if (r == null || r.n == 0) {
            matrix.setData(null, labels, null, -1, false);
            return;
        }
        int total = r.floyd.steps.size() - 1;
        if (step < 0) {
            // boshlanmagan: yakuniy matritsani ko'rsatamiz
            matrix.setData(r.floyd.dist, labels, null, -1, false);
            stepPill.setText("Yakuniy natija");
            head.setText("Barcha juftliklar orasidagi eng qisqa masofalar");
            explain.setText("<html>«Ishga tushirish» — boshlang'ich matritsadan boshlab har bir k qadamni ko'rish. Katakni bosing — yo'l grafda ko'rsatiladi.</html>");
            boxK.set("—");
            boxCh.set("—");
            app.graphPanel().setKNode(-1);
            prev.setEnabled(false);
            next.setEnabled(true);
            return;
        }
        FloydWarshall.Step st = r.floyd.steps.get(step);
        matrix.setData(st.dist(), labels, st.changed(), st.k(), false);
        stepPill.setText("Qadam " + step + " / " + total);
        if (st.k() < 0) {
            head.setText("Boshlang'ich matritsa");
            explain.setText("<html>Qo'shni tugunlar uchun qirra og'irligi, o'ziga 0, qolganlari <b>∞</b> (yo'l hali topilmagan).</html>");
            boxK.set("—");
            boxCh.set("0");
        } else {
            String k = g.label(st.k());
            head.setText("k = " + k + " orqali: " + st.changedCount() + " ta katak yangilandi");
            explain.setText("<html>Har bir (i, j) uchun <b>i → " + k + " → j</b> yo'li to'g'ridan-to'g'ri yo'ldan qisqami, tekshirildi. "
                    + "<span style='color:" + Theme.hex(Theme.PINK) + "'><b>Pushti</b></span> — qisqaroq yo'l topilgan kataklar, "
                    + "<span style='color:" + Theme.hex(Theme.darker(Theme.YELLOW)) + "'><b>sariq</b></span> — k qatori va ustuni.</html>");
            boxK.set(k + "  (" + (st.k() + 1) + "/" + r.n + ")");
            boxCh.set(String.valueOf(st.changedCount()));
        }
        app.graphPanel().setKNode(st.k());
        prev.setEnabled(step > 0);
        next.setEnabled(step < total);
    }

    private void showPath(int i, int j) {
        AnalysisResult r = app.result();
        Graph g = app.graph();
        if (r == null || i < 0 || j < 0 || i >= r.n || j >= r.n) return;
        if (from.getItemCount() == r.n) {
            from.setSelectedIndex(i);
            to.setSelectedIndex(j);
        }
        List<Integer> p = r.floyd.path(i, j);
        if (p.isEmpty()) {
            pathLbl.setText("<html><span style='color:" + Theme.hex(Theme.RED) + "'><b>" + g.label(i) + " → " + g.label(j)
                    + "</b>: yo'l mavjud emas (∞)</span></html>");
            app.graphPanel().clearHighlights();
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int q = 0; q < p.size(); q++) sb.append(q > 0 ? " → " : "").append(g.label(p.get(q)));
        String dist = Insights.fmt(r.floyd.dist[i][j]);
        pathLbl.setText("<html><b>" + sb + "</b><br>masofa = <b>" + dist + "</b>, " + (p.size() - 1) + " ta qirra</html>");
        app.graphPanel().highlightPath(p, "Eng qisqa yo'l: " + sb + " = " + dist);
    }

    private static String[] labels(Graph g) {
        String[] l = new String[g.n()];
        for (int i = 0; i < l.length; i++) l[i] = g.label(i);
        return l;
    }

    @Override
    public void refresh() {
        stopAuto();
        step = -1;
        Graph g = app.graph();
        from.removeAllItems();
        to.removeAllItems();
        for (int i = 0; i < g.n(); i++) {
            from.addItem(g.label(i));
            to.addItem(g.label(i));
        }
        if (g.n() > 1) to.setSelectedIndex(g.n() - 1);
        pathLbl.setText("");
        render();
    }

    @Override
    public void onHide() {
        stopAuto();
        app.graphPanel().setKNode(-1);
    }

    public void autoPlay() {
        go(0);
        timer.start();
        auto.setText("Pauza");
    }

    public void pathDemo(int i, int j) {
        showPath(i, j);
    }

    /** Kichik ma'lumot qutisi. */
    static class InfoBox extends RoundedPanel {
        private final JLabel v = Theme.label("—", Font.BOLD, 14, Theme.TEXT);

        InfoBox(String title, Color c) {
            super(new BorderLayout(0, 3));
            fill(Theme.tint(c)).stroke(Theme.mix(c, Color.WHITE, .5)).shadow(false);
            setBorder(Theme.pad(8, 12, 8, 12));
            add(Theme.label(title, Font.BOLD, 11, Theme.darker(c)), BorderLayout.NORTH);
            v.setFont(Theme.mono(Font.BOLD, 13));
            add(v, BorderLayout.CENTER);
        }

        void set(String s) {
            v.setText(s);
        }
    }
}
