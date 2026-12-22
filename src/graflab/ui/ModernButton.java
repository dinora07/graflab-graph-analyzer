package graflab.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Zamonaviy tugma: yumaloq, rangli, sichqoncha ustiga kelganda yorishadi.
 * ghost() — oq fonli, chegarali ikkinchi darajali tugma.
 */
public class ModernButton extends JButton {

    private Color base;
    private boolean ghost;
    private boolean hover, pressed;

    public ModernButton(String text, Color base) {
        super(text);
        this.base = base;
        setFont(Theme.font(Font.BOLD, 13));
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(Theme.pad(9, 14, 9, 14));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public static ModernButton ghost(String text) {
        ModernButton b = new ModernButton(text, Color.WHITE);
        b.ghost = true;
        b.setForeground(Theme.TEXT);
        return b;
    }

    public void setBase(Color c) {
        base = c;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.hq(g2);
        int w = getWidth(), h = getHeight();
        RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, w - 1.0, h - 1.0, 12, 12);
        Color c;
        if (!isEnabled()) c = ghost ? Theme.SOFT : Theme.mix(base, Color.WHITE, 0.55);
        else if (pressed) c = ghost ? Theme.SOFT : Theme.darker(base);
        else if (hover) c = ghost ? Theme.SOFT : Theme.mix(base, Color.WHITE, 0.12);
        else c = base;
        if (!ghost && isEnabled() && hover) {
            g2.setColor(Theme.alpha(base, 60));
            g2.fill(new RoundRectangle2D.Double(1, 3, w - 2, h - 2, 12, 12));
        }
        g2.setColor(c);
        g2.fill(r);
        if (ghost) {
            g2.setColor(hover ? Theme.mix(Theme.BORDER, Theme.TEXT, .25) : Theme.BORDER);
            g2.draw(r);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
