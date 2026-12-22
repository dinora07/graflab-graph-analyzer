package graflab.ui.tabs;

import graflab.ui.AppContext;
import graflab.ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Pastki paneldagi algoritm bo'limlari uchun umumiy asos.
 */
public abstract class AlgoTab extends JPanel {

    protected final AppContext app;
    private final String title;
    private final Color color;

    protected AlgoTab(AppContext app, String title, Color color) {
        this.app = app;
        this.title = title;
        this.color = color;
        setOpaque(false);
        setBorder(Theme.pad(4, 2, 2, 2));
    }

    public String title() {
        return title;
    }

    public Color color() {
        return color;
    }

    /** Graf yoki natija o'zgarganda chaqiriladi. */
    public abstract void refresh();

    /** Bo'lim ochilganda (grafni bo'yash va hokazo). */
    public void onShow() {
    }

    /** Bo'limdan chiqilganda (animatsiyani to'xtatish). */
    public void onHide() {
    }

    protected static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(14);
        sp.getHorizontalScrollBar().setUnitIncrement(14);
        return sp;
    }
}
