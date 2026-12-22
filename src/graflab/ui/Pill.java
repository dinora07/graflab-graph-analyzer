package graflab.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Rangli "tabletka" belgisi: och fon, rangli chegara va matn. */
public class Pill extends JLabel {

    private Color color;
    private boolean solid;

    public Pill(String text, Color color) {
        super(text);
        this.color = color;
        setFont(Theme.font(Font.BOLD, 12));
        setBorder(Theme.pad(4, 11, 4, 11));
        setHorizontalAlignment(CENTER);
        apply();
    }

    public Pill solid() {
        solid = true;
        apply();
        return this;
    }

    public void setColor(Color c) {
        color = c;
        apply();
        repaint();
    }

    private void apply() {
        setForeground(solid ? Color.WHITE : Theme.darker(color));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.hq(g2);
        RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, getHeight(), getHeight());
        g2.setColor(solid ? color : Theme.tint(color));
        g2.fill(r);
        if (!solid) {
            g2.setColor(Theme.mix(color, Color.WHITE, 0.45));
            g2.draw(r);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
