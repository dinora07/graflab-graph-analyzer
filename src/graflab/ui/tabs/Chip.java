package graflab.ui.tabs;

import graflab.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Tanlanadigan rangli "chip" tugmasi (rejimlarni almashtirish uchun). */
class Chip extends JComponent {

    private final String text;
    private final Color color;
    private boolean on, hover;

    Chip(String text, Color color, Runnable onClick) {
        this.text = text;
        this.color = color;
        setFont(Theme.font(Font.BOLD, 12.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    void setOn(boolean b) {
        on = b;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(getFontMetrics(getFont()).stringWidth(text) + 28, 30);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.hq(g);
        RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g.setColor(on ? color : hover ? Theme.tint(color) : Color.WHITE);
        g.fill(r);
        g.setColor(on ? Theme.darker(color) : Theme.mix(color, Color.WHITE, .45));
        g.draw(r);
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        g.setColor(on ? Color.WHITE : Theme.darker(color));
        g.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
    }
}
