package graflab.ui;

import graflab.algo.Insights;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.BiConsumer;

/**
 * Matritsani chizadi: Floyd–Warshall masofalari (yangilangan kataklar pushti, k qator/ustun sariq)
 * yoki issiqlik xaritasi (λ matritsasi). Katakni bosish mumkin.
 */
public class MatrixPanel extends JPanel {

    private double[][] data;
    private String[] labels;
    private boolean[][] changed;
    private int k = -1;
    private boolean heat;
    private int selR = -1, selC = -1, hovR = -1, hovC = -1;
    private BiConsumer<Integer, Integer> onClick;
    private String empty = "Ma'lumot yo'q";
    private static final int HEAD = 46;

    public MatrixPanel() {
        setOpaque(false);
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int[] rc = cellAt(e.getPoint());
                if (rc[0] != hovR || rc[1] != hovC) {
                    hovR = rc[0];
                    hovC = rc[1];
                    setCursor(Cursor.getPredefinedCursor(hovR >= 0 && onClick != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovR = hovC = -1;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int[] rc = cellAt(e.getPoint());
                if (rc[0] >= 0 && onClick != null && rc[0] != rc[1]) {
                    selR = rc[0];
                    selC = rc[1];
                    repaint();
                    onClick.accept(rc[0], rc[1]);
                }
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    public void setData(double[][] data, String[] labels, boolean[][] changed, int k, boolean heat) {
        this.data = data;
        this.labels = labels;
        this.changed = changed;
        this.k = k;
        this.heat = heat;
        selR = selC = -1;
        revalidate();
        repaint();
    }

    public void setEmptyText(String s) {
        empty = s;
    }

    public void setOnClick(BiConsumer<Integer, Integer> c) {
        onClick = c;
    }

    private int n() {
        return data == null ? 0 : data.length;
    }

    private int cellW() {
        return n() > 12 ? 44 : 52;
    }

    private int cellH() {
        return n() > 12 ? 26 : 30;
    }

    @Override
    public Dimension getPreferredSize() {
        int n = n();
        return new Dimension(HEAD + n * (cellW() + 4) + 10, 30 + n * (cellH() + 4) + 10);
    }

    private int x0() {
        return Math.max(HEAD, (getWidth() - (n() * (cellW() + 4))) / 2 + HEAD / 2);
    }

    private int[] cellAt(Point p) {
        int n = n();
        int x = p.x - x0(), y = p.y - 30;
        if (x < 0 || y < 0) return new int[]{-1, -1};
        int c = x / (cellW() + 4), r = y / (cellH() + 4);
        if (r >= n || c >= n) return new int[]{-1, -1};
        return new int[]{r, c};
    }

    private static String code(String l) {
        return l.length() <= 3 ? l : l.substring(0, 3).toUpperCase();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.hq(g);
        int n = n();
        if (n == 0) {
            g.setColor(Theme.MUTED);
            g.setFont(Theme.font(Font.PLAIN, 13));
            g.drawString(empty, 20, 30);
            g.dispose();
            return;
        }
        double mx = 0;
        for (double[] row : data) for (double v : row) if (v < Double.POSITIVE_INFINITY) mx = Math.max(mx, v);
        int cw = cellW(), ch = cellH(), x0 = x0();
        g.setFont(Theme.font(Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        for (int j = 0; j < n; j++) {
            String s = code(labels[j]);
            g.setColor(j == k ? Theme.darker(Theme.YELLOW) : Theme.MUTED);
            g.drawString(s, x0 + j * (cw + 4) + (cw - fm.stringWidth(s)) / 2, 20);
        }
        for (int i = 0; i < n; i++) {
            String s = code(labels[i]);
            int y = 30 + i * (ch + 4);
            g.setFont(Theme.font(Font.BOLD, 12));
            g.setColor(i == k ? Theme.darker(Theme.YELLOW) : Theme.MUTED);
            g.drawString(s, x0 - 10 - g.getFontMetrics().stringWidth(s), y + ch / 2 + 5);
            for (int j = 0; j < n; j++) {
                int x = x0 + j * (cw + 4);
                double v = data[i][j];
                RoundRectangle2D r = new RoundRectangle2D.Double(x, y, cw, ch, 9, 9);
                Color fill = Theme.SOFT, text = Theme.TEXT;
                boolean ch1 = changed != null && changed[i][j];
                if (i == j) {
                    fill = new Color(0xF0F1F5);
                    text = Theme.MUTED;
                } else if (heat) {
                    double t = mx > 0 ? v / mx : 0;
                    fill = Theme.mix(Color.WHITE, Theme.heat(t), v == 0 ? 0.12 : 0.35);
                    text = Theme.darker(Theme.heat(t));
                } else if (ch1) {
                    fill = Theme.PINK;
                    text = Color.WHITE;
                }
                g.setColor(fill);
                g.fill(r);
                if ((i == k || j == k) && !ch1 && i != j) {
                    g.setColor(Theme.YELLOW);
                    g.setStroke(new BasicStroke(2f));
                    g.draw(r);
                }
                if ((i == selR && j == selC) || (i == hovR && j == hovC && onClick != null && i != j)) {
                    g.setColor(Theme.TEXT);
                    g.setStroke(new BasicStroke(2f));
                    g.draw(r);
                }
                String t = i == j && heat ? "—" : Insights.fmt(v);
                if (t.length() > 6) t = String.format("%.1f", v);
                g.setFont(Theme.mono(Font.BOLD, n > 12 ? 11 : 12.5f));
                FontMetrics f2 = g.getFontMetrics();
                g.setColor(text);
                g.drawString(t, x + (cw - f2.stringWidth(t)) / 2, y + (ch + f2.getAscent()) / 2 - 2);
            }
        }
        g.dispose();
    }
}
