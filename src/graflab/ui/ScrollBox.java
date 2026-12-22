package graflab.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Faqat vertikal aylantiriladigan konteyner: ichidagi panel doim ko'rinadigan kenglikka moslashadi
 * (o'ngdan kesilib qolmaydi).
 */
public class ScrollBox extends JPanel implements Scrollable {

    private ScrollBox(JComponent c) {
        super(new BorderLayout());
        setOpaque(false);
        add(c, BorderLayout.NORTH);
    }

    public static JScrollPane of(JComponent c) {
        JScrollPane sp = new JScrollPane(new ScrollBox(c), ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
        return Math.max(16, r.height - 40);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
