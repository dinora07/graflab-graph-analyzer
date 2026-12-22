package graflab.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Chiziqli grafik: PageRank yaqinlashishi va hujum simulyatsiyasi uchun.
 */
public class LineChartPanel extends JPanel {

    public record Series(String name, double[] x, double[] y, Color color, boolean dashed) {
    }

    private List<Series> series = new ArrayList<>();
    private String title = "", xLabel = "";
    private double marker = -1;

    public LineChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 220));
    }

    public void setSeries(String title, String xLabel, List<Series> s) {
        this.title = title;
        this.xLabel = xLabel;
        this.series = s;
        repaint();
    }

    /** Vertikal belgi (masalan, tanlangan iteratsiya). */
    public void setMarker(double x) {
        marker = x;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.hq(g);
        g.setColor(Theme.TEXT);
        g.setFont(Theme.font(Font.BOLD, 13));
        g.drawString(title, 4, 16);
        double xmax = 1e-9, ymax = 1e-9, ymin = 0;
        for (Series s : series) {
            for (double v : s.x()) xmax = Math.max(xmax, v);
            for (double v : s.y()) ymax = Math.max(ymax, v);
        }
        ymax *= 1.08;
        int pl = 46, pr = 12, pt = 28, pb = 42 + ((series.size() + 3) / 4) * 16;
        int w = getWidth() - pl - pr, h = getHeight() - pt - pb;
        if (w < 20 || h < 20) {
            g.dispose();
            return;
        }
        g.setFont(Theme.font(Font.PLAIN, 10.5f));
        for (int i = 0; i <= 4; i++) {
            double v = ymin + (ymax - ymin) * i / 4;
            int y = pt + h - (int) (h * i / 4.0);
            g.setColor(Theme.BORDER);
            g.drawLine(pl, y, pl + w, y);
            g.setColor(Theme.MUTED);
            String s = String.format("%.2f", v);
            g.drawString(s, pl - 6 - g.getFontMetrics().stringWidth(s), y + 4);
        }
        for (int i = 0; i <= 5; i++) {
            double v = xmax * i / 5;
            int x = pl + (int) (w * i / 5.0);
            String s = xmax <= 1.0001 ? String.format("%.1f", v) : String.valueOf(Math.round(v));
            g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, pt + h + 15);
        }
        g.drawString(xLabel, pl + w - g.getFontMetrics().stringWidth(xLabel), pt + h + 29);
        if (marker >= 0) {
            int mx = pl + (int) (w * marker / xmax);
            g.setColor(Theme.alpha(Theme.PINK, 120));
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{4, 4}, 0));
            g.drawLine(mx, pt, mx, pt + h);
        }
        for (Series s : series) {
            Path2D p = new Path2D.Double();
            for (int i = 0; i < s.x().length; i++) {
                double x = pl + w * s.x()[i] / xmax, y = pt + h - h * (s.y()[i] - ymin) / (ymax - ymin);
                if (i == 0) p.moveTo(x, y);
                else p.lineTo(x, y);
            }
            g.setColor(s.color());
            g.setStroke(s.dashed() ? new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{7, 5}, 0)
                    : new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
            int last = s.x().length - 1;
            if (last >= 0) {
                double x = pl + w * s.x()[last] / xmax, y = pt + h - h * (s.y()[last] - ymin) / (ymax - ymin);
                g.fill(new Ellipse2D.Double(x - 4, y - 4, 8, 8));
            }
        }
        // legenda
        g.setFont(Theme.font(Font.PLAIN, 11.5f));
        int rows = 1, tx = pl;
        for (Series s : series) {
            int iw = Math.max(54, g.getFontMetrics().stringWidth(s.name()) + 30);
            if (tx > pl && tx + iw > getWidth() - 8) {
                rows++;
                tx = pl;
            }
            tx += iw;
        }
        int lx = pl, ly = getHeight() - rows * 16 + 2;
        for (Series s : series) {
            String nm0 = s.name().length() > 26 ? s.name().substring(0, 26) : s.name();
            int iw0 = Math.max(54, g.getFontMetrics().stringWidth(nm0) + 30);
            if (lx > pl && lx + iw0 > getWidth() - 8) {
                lx = pl;
                ly += 16;
            }
            g.setColor(s.color());
            g.setStroke(new BasicStroke(3f));
            g.drawLine(lx, ly - 4, lx + 14, ly - 4);
            g.setColor(Theme.MUTED);
            String nm = s.name().length() > 26 ? s.name().substring(0, 26) : s.name();
            g.drawString(nm, lx + 19, ly);
            lx += iw0;
        }
        g.dispose();
    }
}
