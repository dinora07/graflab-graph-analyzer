package graflab.ui;

import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Yumaloq burchakli chegara (matn maydonlari uchun). */
public class RoundBorder extends AbstractBorder {

    private final Color color;
    private final int arc;

    public RoundBorder(Color color, int arc) {
        this.color = color;
        this.arc = arc;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.hq(g2);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new RoundRectangle2D.Double(x + .6, y + .6, w - 1.2, h - 1.2, arc, arc));
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(2, 2, 2, 2);
    }
}
