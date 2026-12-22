package graflab.ui.tabs;

import graflab.ui.RoundedPanel;
import graflab.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Rangli "tabletka" tugmalari bilan bo'limlarni almashtiruvchi panel.
 */
public class TabsPanel extends RoundedPanel {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = Theme.transparent(cards);
    private final JPanel bar = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final List<AlgoTab> tabs = new ArrayList<>();
    private final List<TabButton> buttons = new ArrayList<>();
    private AlgoTab current;

    public TabsPanel() {
        super(new BorderLayout(0, 10));
        add(bar, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }

    public void addTab(AlgoTab t) {
        tabs.add(t);
        content.add(t, t.title());
        TabButton b = new TabButton(t);
        buttons.add(b);
        bar.add(b);
        if (current == null) select(t.title());
    }

    public void select(String title) {
        for (AlgoTab t : tabs) {
            if (t.title().equals(title)) {
                if (current != null && current != t) current.onHide();
                current = t;
                cards.show(content, title);
                t.refresh();
                t.onShow();
            }
        }
        for (TabButton b : buttons) b.repaint();
    }

    public void refreshAll() {
        for (AlgoTab t : tabs) t.refresh();
        if (current != null) current.onShow();
    }

    public AlgoTab current() {
        return current;
    }

    private class TabButton extends JComponent {
        private final AlgoTab tab;
        private boolean hover;

        TabButton(AlgoTab tab) {
            this.tab = tab;
            setFont(Theme.font(Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    select(tab.title());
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

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(tab.title()) + 40, 34);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.hq(g);
            boolean on = tab == current;
            Color c = tab.color();
            RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 12, 12);
            g.setColor(on ? c : hover ? Theme.tint(c) : Color.WHITE);
            g.fill(r);
            g.setColor(on ? Theme.darker(c) : hover ? c : Theme.BORDER);
            g.draw(r);
            g.setColor(on ? Color.WHITE : c);
            g.fillOval(13, getHeight() / 2 - 4, 8, 8);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(on ? Color.WHITE : Theme.TEXT);
            g.drawString(tab.title(), 28, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
