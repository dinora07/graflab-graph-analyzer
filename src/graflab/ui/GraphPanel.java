package graflab.ui;

import graflab.algo.AnalysisResult;
import graflab.model.Edge;
import graflab.model.Graph;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Grafni chizuvchi panel: tugunlarni sudrash, tanlash, rangli markaziylik shkalasi,
 * eng qisqa yo'l va ko'priklarni animatsiya bilan ko'rsatish.
 */
public class GraphPanel extends RoundedPanel {

    public enum ColorMode {
        PALETTE("Palitra"), DEGREE("Daraja"), CLOSENESS("Closeness"), BETWEENNESS("Betweenness"), PAGERANK("PageRank");
        public final String title;

        ColorMode(String t) {
            title = t;
        }
    }

    private final AppContext app;
    private ColorMode mode = ColorMode.PALETTE;
    private final Set<Integer> hlNodes = new HashSet<>();
    private final Set<Integer> hlEdges = new HashSet<>();
    private final Set<Integer> bridgeEdges = new HashSet<>();
    private final Set<Integer> cutNodes = new HashSet<>();
    private int removed = -1, selected = -1, kNode = -1;
    private String verdict;
    private Color verdictColor = Theme.RED;
    private String caption;
    private double[] metricOverride;
    private float dash;
    private int drag = -1;
    private boolean moved;
    private final Timer anim;

    public GraphPanel(AppContext app) {
        super(new BorderLayout());
        this.app = app;
        setPreferredSize(new Dimension(700, 430));
        anim = new Timer(40, e -> {
            // faza manfiy bo'lmasligi kerak: 660 — barcha chiziq naqshlari uzunligiga karrali
            dash -= 1.2f;
            if (dash < 0) dash += 660f;
            if (!hlEdges.isEmpty() || kNode >= 0 || !bridgeEdges.isEmpty()) repaint();
        });
        anim.start();
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int i = hit(e.getPoint());
                if (e.isPopupTrigger()) {
                    popup(e, i);
                    return;
                }
                drag = i;
                moved = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (drag < 0) return;
                Rectangle a = area();
                app.graph().setPos(drag, (e.getX() - a.x) / (double) a.width, (e.getY() - a.y) / (double) a.height);
                moved = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    popup(e, hit(e.getPoint()));
                    return;
                }
                if (drag >= 0 && !moved) {
                    selected = selected == drag ? -1 : drag;
                    repaint();
                }
                drag = -1;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e) && hit(e.getPoint()) < 0) {
                    Rectangle a = area();
                    try {
                        int idx = app.graph().addNode(null, (e.getX() - a.x) / (double) a.width, (e.getY() - a.y) / (double) a.height);
                        app.graphChanged("Yangi tugun qo'shildi: " + app.graph().label(idx));
                    } catch (IllegalArgumentException ex) {
                        app.status(ex.getMessage(), true);
                    }
                }
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    // ------------------------------------------------------------ boshqaruv

    public void setColorMode(ColorMode m) {
        mode = m;
        metricOverride = null;
        repaint();
    }

    public ColorMode colorMode() {
        return mode;
    }

    /** PageRank iteratsiyalarini ko'rsatish uchun vaqtinchalik qiymatlar. */
    public void setMetricOverride(double[] values) {
        metricOverride = values;
        repaint();
    }

    public void clearHighlights() {
        hlNodes.clear();
        hlEdges.clear();
        bridgeEdges.clear();
        cutNodes.clear();
        kNode = -1;
        caption = null;
        repaint();
    }

    public void resetAll() {
        clearHighlights();
        removed = -1;
        selected = -1;
        metricOverride = null;
    }

    /** Yo'lni (tugunlar ketma-ketligi) grafda ajratib ko'rsatadi. */
    public void highlightPath(List<Integer> path, String text) {
        clearHighlights();
        Graph g = app.graph();
        hlNodes.addAll(path);
        for (int q = 0; q + 1 < path.size(); q++) {
            int k = g.findEdge(path.get(q), path.get(q + 1));
            if (k >= 0) hlEdges.add(k);
        }
        caption = text;
        repaint();
    }

    public void highlightEdges(Set<Integer> edges, Set<Integer> nodes, String text) {
        clearHighlights();
        hlEdges.addAll(edges);
        hlNodes.addAll(nodes);
        caption = text;
        repaint();
    }

    public void showWeakPoints(List<Integer> cuts, List<int[]> bridges) {
        clearHighlights();
        cutNodes.addAll(cuts);
        Graph g = app.graph();
        for (int[] b : bridges) {
            int k = g.findEdge(b[0], b[1]);
            if (k < 0) k = g.findEdge(b[1], b[0]);
            if (k >= 0) bridgeEdges.add(k);
        }
        caption = "Pushti — ko'priklar, qizil halqa — kesish tugunlari";
        repaint();
    }

    public void setKNode(int k) {
        kNode = k;
        repaint();
    }

    public void setRemoved(int node) {
        removed = node;
        repaint();
    }

    public int removed() {
        return removed;
    }

    public void setVerdict(String text, Color c) {
        verdict = text;
        verdictColor = c;
        repaint();
    }

    // ------------------------------------------------------------ geometriya

    private Rectangle area() {
        Insets in = getInsets();
        int x = in.left + 40, y = in.top + 62;
        return new Rectangle(x, y, Math.max(10, getWidth() - in.right - 40 - x), Math.max(10, getHeight() - in.bottom - 58 - y));
    }

    private Point2D center(int i) {
        Rectangle a = area();
        double[] p = app.graph().pos(i);
        return new Point2D.Double(a.x + p[0] * a.width, a.y + p[1] * a.height);
    }

    private double[] metric() {
        if (metricOverride != null) return metricOverride;
        AnalysisResult r = app.result();
        if (r == null || r.n != app.graph().n()) return null;
        return switch (mode) {
            case PALETTE -> null;
            case DEGREE -> toDouble(r.degree);
            case CLOSENESS -> r.closeness;
            case BETWEENNESS -> r.betweenness;
            case PAGERANK -> r.pagerank;
        };
    }

    private static double[] toDouble(int[] a) {
        double[] d = new double[a.length];
        for (int i = 0; i < a.length; i++) d[i] = a[i];
        return d;
    }

    private double radius(int i, double[] m, double mx) {
        if (m == null) return 22;
        return 16 + 16 * (mx > 0 ? m[i] / mx : 0);
    }

    private int hit(Point p) {
        Graph g = app.graph();
        double[] m = metric();
        double mx = max(m);
        for (int i = g.n() - 1; i >= 0; i--) if (center(i).distance(p) <= radius(i, m, mx) + 4) return i;
        return -1;
    }

    private static double max(double[] a) {
        double m = 0;
        if (a != null) for (double v : a) m = Math.max(m, v);
        return m;
    }

    private void popup(MouseEvent e, int i) {
        if (i < 0) return;
        Graph g = app.graph();
        JPopupMenu pm = new JPopupMenu();
        JMenuItem sim = new JMenuItem("Ishdan chiqarish (simulyatsiya): " + g.label(i));
        sim.addActionListener(a -> app.simulateFailure(i));
        JMenuItem ren = new JMenuItem("Nomini o'zgartirish");
        ren.addActionListener(a -> {
            String s = JOptionPane.showInputDialog(this, "Yangi nom:", g.label(i));
            if (s != null && !s.isBlank()) {
                g.setLabel(i, s.trim().length() > 14 ? s.trim().substring(0, 14) : s.trim());
                app.graphChanged("Tugun nomi o'zgartirildi");
            }
        });
        JMenuItem del = new JMenuItem("Tugunni o'chirish");
        del.addActionListener(a -> {
            String l = g.label(i);
            g.removeNode(i);
            resetAll();
            app.graphChanged("Tugun o'chirildi: " + l);
        });
        pm.add(sim);
        pm.add(ren);
        pm.addSeparator();
        pm.add(del);
        pm.show(this, e.getX(), e.getY());
    }

    // ------------------------------------------------------------ chizish

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Theme.hq(g);
        Graph gr = app.graph();
        Insets in = getInsets();
        int w = getWidth();

        // nuqtali fon
        g.setColor(new Color(0, 0, 0, 16));
        for (int x = in.left + 10; x < w - in.right - 6; x += 22)
            for (int y = in.top + 50; y < getHeight() - in.bottom - 40; y += 22) g.fillOval(x, y, 2, 2);

        // sarlavha
        g.setColor(Theme.TEXT);
        g.setFont(Theme.font(Font.BOLD, 15));
        g.drawString("Graf vizualizatsiyasi", in.left + 4, in.top + 14);
        g.setColor(Theme.MUTED);
        g.setFont(Theme.font(Font.PLAIN, 11.5f));
        g.drawString("tugunni sudrang · ikki marta bosing — yangi tugun · o'ng tugma — menyu", in.left + 168, in.top + 14);
        g.setColor(Theme.TEXT);
        g.setFont(Theme.mono(Font.BOLD, 13));
        g.drawString("V = " + gr.n() + "   E = " + gr.m() + (gr.isDirected() ? "   yo'naltirilgan" : "") + (gr.isWeighted() ? "   og'irlikli" : ""),
                in.left + 4, in.top + 38);
        if (verdict != null && gr.n() > 0) drawPill(g, verdict, verdictColor, w - in.right - 8, in.top + 6, true);

        if (gr.n() == 0) {
            g.setColor(Theme.MUTED);
            g.setFont(Theme.font(Font.BOLD, 15));
            String s = "Graf bo'sh — chap paneldan namunani yuklang yoki bu yerni ikki marta bosing";
            g.drawString(s, (w - g.getFontMetrics().stringWidth(s)) / 2, getHeight() / 2);
            drawLegend(g, null);
            g.dispose();
            return;
        }

        double[] m = metric();
        double mx = max(m);
        List<Edge> edges = gr.edges();

        // qirralar
        for (int k = 0; k < edges.size(); k++) {
            Edge e = edges.get(k);
            Point2D a = center(e.u()), b = center(e.v());
            double ra = radius(e.u(), m, mx), rb = radius(e.v(), m, mx);
            double dx = b.getX() - a.getX(), dy = b.getY() - a.getY(), len = Math.max(1, Math.hypot(dx, dy));
            double ux = dx / len, uy = dy / len;
            double off = gr.isDirected() && gr.findEdge(e.v(), e.u()) >= 0 && gr.findEdge(e.v(), e.u()) != k ? 7 : 0;
            double nx = -uy * off, ny = ux * off;
            double x1 = a.getX() + ux * (ra + 2) + nx, y1 = a.getY() + uy * (ra + 2) + ny;
            double x2 = b.getX() - ux * (rb + 4) + nx, y2 = b.getY() - uy * (rb + 4) + ny;
            boolean gone = removed >= 0 && e.touches(removed);
            Color col = Theme.EDGE;
            Stroke st = new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
            if (bridgeEdges.contains(k)) {
                col = Theme.PINK;
                st = new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
            }
            if (hlEdges.contains(k)) {
                g.setColor(Theme.alpha(Theme.YELLOW, 70));
                g.setStroke(new BasicStroke(11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(x1, y1, x2, y2));
                col = Theme.YELLOW;
                st = new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{12, 8}, dash);
            }
            if (gone) {
                col = Theme.alpha(Theme.EDGE, 90);
                st = new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5, 6}, 0);
            }
            g.setColor(col);
            g.setStroke(st);
            g.draw(new Line2D.Double(x1, y1, x2, y2));
            if (gr.isDirected()) arrow(g, x2, y2, ux, uy, col);
            if (gr.isWeighted()) {
                String t = Graph.fmtWeight(e.w());
                g.setFont(Theme.mono(Font.BOLD, 12));
                FontMetrics fm = g.getFontMetrics();
                double mxp = (a.getX() + b.getX()) / 2 + nx * 1.6, myp = (a.getY() + b.getY()) / 2 + ny * 1.6;
                int tw = fm.stringWidth(t) + 12;
                RoundRectangle2D rr = new RoundRectangle2D.Double(mxp - tw / 2.0, myp - 10, tw, 20, 10, 10);
                g.setColor(Color.WHITE);
                g.fill(rr);
                g.setStroke(new BasicStroke(1f));
                g.setColor(hlEdges.contains(k) ? Theme.YELLOW : Theme.BORDER);
                g.draw(rr);
                g.setColor(Theme.TEXT);
                g.drawString(t, (float) (mxp - fm.stringWidth(t) / 2.0), (float) (myp + 4.5));
            }
        }

        // tugunlar
        for (int i = 0; i < gr.n(); i++) {
            Point2D c = center(i);
            double r = radius(i, m, mx);
            Color col = m == null ? Theme.PALETTE[i % 4] : Theme.heat(mx > 0 ? m[i] / mx : 0);
            boolean gone = i == removed;
            Composite old = g.getComposite();
            if (gone) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
            // nur
            g.setColor(Theme.alpha(col, 40));
            g.fill(new Ellipse2D.Double(c.getX() - r - 7, c.getY() - r - 7, 2 * r + 14, 2 * r + 14));
            if (hlNodes.contains(i)) {
                g.setColor(Theme.YELLOW);
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6, 5}, dash));
                g.draw(new Ellipse2D.Double(c.getX() - r - 7, c.getY() - r - 7, 2 * r + 14, 2 * r + 14));
            }
            if (cutNodes.contains(i)) {
                g.setColor(Theme.RED);
                g.setStroke(new BasicStroke(3.5f));
                g.draw(new Ellipse2D.Double(c.getX() - r - 7, c.getY() - r - 7, 2 * r + 14, 2 * r + 14));
            }
            if (i == kNode) {
                g.setColor(Theme.YELLOW);
                g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{9, 6}, dash));
                g.draw(new Ellipse2D.Double(c.getX() - r - 11, c.getY() - r - 11, 2 * r + 22, 2 * r + 22));
            }
            // shar
            RadialGradientPaint rg = new RadialGradientPaint(new Point2D.Double(c.getX() - r / 3, c.getY() - r / 3), (float) (r * 1.4),
                    new float[]{0f, .55f, 1f}, new Color[]{Theme.mix(col, Color.WHITE, .38), col, Theme.darker(col)});
            g.setPaint(rg);
            g.fill(new Ellipse2D.Double(c.getX() - r, c.getY() - r, 2 * r, 2 * r));
            if (i == selected) {
                g.setColor(Theme.TEXT);
                g.setStroke(new BasicStroke(2.5f));
                g.draw(new Ellipse2D.Double(c.getX() - r - 3, c.getY() - r - 3, 2 * r + 6, 2 * r + 6));
            }
            String full = gr.label(i);
            String code = full.length() <= 3 ? full : full.substring(0, 3).toUpperCase();
            g.setFont(Theme.font(Font.BOLD, code.length() > 2 ? 12.5f : 15f));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(Theme.isLight(col) ? Theme.TEXT : Color.WHITE);
            g.drawString(code, (float) (c.getX() - fm.stringWidth(code) / 2.0), (float) (c.getY() + fm.getAscent() / 2.0 - 2));
            float below = (float) (c.getY() + r + 15);
            if (full.length() > 3) {
                g.setFont(Theme.font(Font.BOLD, 11.5f));
                outlined(g, full, (float) c.getX(), below, Theme.TEXT);
                below += 13;
            }
            if (m != null) {
                g.setFont(Theme.mono(Font.BOLD, 11));
                outlined(g, mode == ColorMode.DEGREE && metricOverride == null ? String.valueOf((int) m[i]) : String.format("%.3f", m[i]),
                        (float) c.getX(), below, Theme.darker(col));
            }
            g.setComposite(old);
            if (gone) {
                g.setColor(Theme.RED);
                g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double s = r * 0.6;
                g.draw(new Line2D.Double(c.getX() - s, c.getY() - s, c.getX() + s, c.getY() + s));
                g.draw(new Line2D.Double(c.getX() + s, c.getY() - s, c.getX() - s, c.getY() + s));
            }
        }
        drawLegend(g, m);
        if (caption != null) {
            g.setFont(Theme.font(Font.BOLD, 12));
            drawPill(g, caption, Theme.YELLOW, w - in.right - 8, getHeight() - in.bottom - 30, false);
        }
        g.dispose();
    }

    private void outlined(Graphics2D g, String s, float cx, float y, Color c) {
        FontMetrics fm = g.getFontMetrics();
        float x = cx - fm.stringWidth(s) / 2f;
        g.setColor(new Color(255, 255, 255, 220));
        for (int dx = -2; dx <= 2; dx++)
            for (int dy = -2; dy <= 2; dy++) if (dx != 0 || dy != 0) g.drawString(s, x + dx, y + dy);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    private void arrow(Graphics2D g, double x, double y, double ux, double uy, Color c) {
        double s = 11;
        Path2D p = new Path2D.Double();
        p.moveTo(x, y);
        p.lineTo(x - ux * s - uy * s * .55, y - uy * s + ux * s * .55);
        p.lineTo(x - ux * s + uy * s * .55, y - uy * s - ux * s * .55);
        p.closePath();
        g.setColor(c);
        g.fill(p);
    }

    /** Matnni rangli tabletka ichida chizadi; right=true bo'lsa x — o'ng chekka. */
    private void drawPill(Graphics2D g, String text, Color c, int x, int y, boolean solid) {
        g.setFont(Theme.font(Font.BOLD, 12.5f));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 26, h = 28;
        RoundRectangle2D r = new RoundRectangle2D.Double(x - w, y, w, h, h, h);
        g.setColor(solid ? c : Theme.tint(c));
        g.fill(r);
        g.setColor(solid ? Theme.darker(c) : Theme.mix(c, Color.WHITE, .4));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(r);
        g.setColor(solid ? Color.WHITE : Theme.darker(c));
        g.drawString(text, x - w + 13, y + (h - fm.getHeight()) / 2 + fm.getAscent());
    }

    private void drawLegend(Graphics2D g, double[] m) {
        Insets in = getInsets();
        int y = getHeight() - in.bottom - 12, x = in.left + 4;
        g.setFont(Theme.font(Font.PLAIN, 12));
        if (m != null) {
            g.setColor(Theme.MUTED);
            g.drawString(mode.title + ":  past", x, y);
            x += g.getFontMetrics().stringWidth(mode.title + ":  past") + 8;
            for (int i = 0; i < 120; i++) {
                g.setColor(Theme.heat(i / 119.0));
                g.fillRect(x + i, y - 9, 1, 9);
            }
            g.setColor(Theme.MUTED);
            g.drawString("yuqori", x + 128, y);
            return;
        }
        Object[][] items = {{Theme.RED, "Tugun", 0}, {Theme.EDGE, "Qirra", 1}, {Theme.YELLOW, "Eng qisqa yo'l", 2},
                {Theme.PINK, "Ko'prik", 1}, {Theme.RED, "Kesish tuguni", 3}};
        for (Object[] it : items) {
            Color c = (Color) it[0];
            int kind = (Integer) it[2];
            g.setColor(c);
            if (kind == 0) g.fillOval(x, y - 10, 10, 10);
            else if (kind == 3) {
                g.setStroke(new BasicStroke(2f));
                g.drawOval(x, y - 10, 10, 10);
            } else {
                g.setStroke(kind == 2 ? new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5, 4}, 0) : new BasicStroke(3f));
                g.drawLine(x, y - 5, x + 18, y - 5);
            }
            x += kind == 0 || kind == 3 ? 16 : 24;
            g.setColor(Theme.MUTED);
            g.drawString((String) it[1], x, y);
            x += g.getFontMetrics().stringWidth((String) it[1]) + 18;
        }
    }
}
