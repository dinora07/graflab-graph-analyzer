package graflab.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Sarlavhali kartochka: rangli raqam belgisi + nom, ostida tarkib (body).
 */
public class SectionCard extends RoundedPanel {

    private final JPanel body;
    private final JPanel head;

    public SectionCard(String number, String title, Color accent) {
        super(new BorderLayout(0, 10));
        head = Theme.transparent(new BorderLayout(10, 0));
        JPanel left = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.add(new Badge(number, accent));
        left.add(Theme.label(title, Font.BOLD, 14.5f, Theme.TEXT));
        head.add(left, BorderLayout.WEST);
        add(head, BorderLayout.NORTH);
        body = Theme.transparent(null);
        add(body, BorderLayout.CENTER);
    }

    public JPanel body() {
        return body;
    }

    public void setRight(JComponent c) {
        head.add(c, BorderLayout.EAST);
    }

    /** Doira ichidagi raqam. */
    public static class Badge extends JComponent {
        private final String text;
        private final Color color;

        public Badge(String text, Color color) {
            this.text = text;
            this.color = color;
            setPreferredSize(new Dimension(24, 24));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.hq(g2);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, 24, 24, 9, 9);
            g2.setColor(Theme.isLight(color) ? Theme.TEXT : Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 12.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (24 - fm.stringWidth(text)) / 2f, (24 - fm.getHeight()) / 2f + fm.getAscent());
            g2.dispose();
        }
    }
}
