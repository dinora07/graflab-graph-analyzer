package graflab.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Gorizontal ustunli diagramma: har bir tugun uchun rangli chiziq va qiymat.
 */
public class BarChartPanel extends JPanel {

    public record Bar(String label, double value, String text, Color color) {
    }

    private List<Bar> bars = new ArrayList<>();
    private String title = "";

    public BarChartPanel() {
        setOpaque(false);
    }

    public void setBars(String title, List<Bar> bars) {
        this.title = title;
        this.bars = bars;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(260, 34 + bars.size() * 26);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.hq(g);
        g.setColor(Theme.TEXT);
        g.setFont(Theme.font(Font.BOLD, 13));
        g.drawString(title, 4, 16);
        double mx = 0;
        for (Bar b : bars) mx = Math.max(mx, Math.abs(b.value()));
        if (mx == 0) mx = 1;
        int labelW = 84, valueW = 62;
        int w = getWidth() - labelW - valueW - 12;
        int y = 30;
        for (Bar b : bars) {
            String l = b.label().length() > 10 ? b.label().substring(0, 10) : b.label();
            g.setFont(Theme.font(Font.BOLD, 11.5f));
            FontMetrics fm = g.getFontMetrics();
            int pw = Math.min(labelW - 6, fm.stringWidth(l) + 14);
            g.setColor(b.color());
            g.fill(new RoundRectangle2D.Double(4, y, pw, 20, 8, 8));
            g.setColor(Theme.isLight(b.color()) ? Theme.TEXT : Color.WHITE);
            g.drawString(l, 4 + (pw - fm.stringWidth(l)) / 2f, y + 14.5f);
            g.setColor(Theme.SOFT);
            g.fill(new RoundRectangle2D.Double(labelW, y + 5, w, 10, 10, 10));
            double fw = Math.max(4, w * Math.max(0, b.value()) / mx);
            g.setPaint(new GradientPaint(labelW, 0, b.color(), (float) (labelW + fw), 0, Theme.mix(b.color(), Color.WHITE, .3)));
            g.fill(new RoundRectangle2D.Double(labelW, y + 5, fw, 10, 10, 10));
            g.setColor(Theme.TEXT);
            g.setFont(Theme.mono(Font.BOLD, 12));
            fm = g.getFontMetrics();
            g.drawString(b.text(), getWidth() - 6 - fm.stringWidth(b.text()), y + 14.5f);
            y += 26;
        }
        g.dispose();
    }
}
