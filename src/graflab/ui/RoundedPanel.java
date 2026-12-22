package graflab.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Yumaloq burchakli oq kartochka: yumshoq soya, ingichka chegara va ixtiyoriy rangli chiziq.
 */
public class RoundedPanel extends JPanel {

    private int arc = 18;
    private Color fill = Theme.CARD;
    private Color stroke = Theme.BORDER;
    private Color accent;          // chap tomondagi rangli chiziq
    private boolean accentTop;     // yoki tepadagi
    private boolean shadow = true;

    public RoundedPanel(LayoutManager lm) {
        super(lm);
        setOpaque(false);
        setBorder(Theme.pad(14, 16, 14, 16));
    }

    public RoundedPanel fill(Color c) {
        fill = c;
        repaint();
        return this;
    }

    public RoundedPanel stroke(Color c) {
        stroke = c;
        repaint();
        return this;
    }

    public RoundedPanel accent(Color c, boolean top) {
        accent = c;
        accentTop = top;
        repaint();
        return this;
    }

    public RoundedPanel arc(int a) {
        arc = a;
        return this;
    }

    public RoundedPanel shadow(boolean s) {
        shadow = s;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.hq(g2);
        int w = getWidth(), h = getHeight();
        int sh = shadow ? 4 : 0;
        if (shadow) {
            for (int i = 0; i < 4; i++) {
                g2.setColor(new Color(30, 30, 60, 6 - i));
                g2.fill(new RoundRectangle2D.Double(i * .5, i + 1.0, w - i, h - sh + 1.0, arc + i, arc + i));
            }
        }
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1.0, h - sh - 1.0, arc, arc);
        g2.setColor(fill);
        g2.fill(shape);
        if (accent != null) {
            Shape old = g2.getClip();
            g2.clip(shape);
            g2.setColor(accent);
            if (accentTop) g2.fillRect(0, 0, w, 4);
            else g2.fillRect(0, 0, 5, h);
            g2.setClip(old);
        }
        g2.setColor(stroke);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(shape);
        g2.dispose();
    }

    @Override
    public Insets getInsets() {
        Insets in = super.getInsets();
        return new Insets(in.top, in.left + (accent != null && !accentTop ? 4 : 0), in.bottom + (shadow ? 4 : 0), in.right);
    }
}
