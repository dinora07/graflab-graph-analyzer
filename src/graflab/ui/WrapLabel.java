package graflab.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;
import java.awt.*;

/**
 * HTML matnli yorliq: berilgan kenglikka qarab qatorlarga bo'linadi va
 * balandligini o'zi hisoblaydi (oddiy JLabel bitta qatorga cho'zilib, kesilib qoladi).
 */
public class WrapLabel extends JLabel {

    private static final int PREF_W = 280;
    private int lastW = -1;

    public WrapLabel(String html) {
        super(html);
        setVerticalAlignment(TOP);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        View v = (View) getClientProperty(BasicHTML.propertyKey);
        if (v == null || isPreferredSizeSet()) return d;
        Insets in = getInsets();
        int w = getWidth() > 0 ? getWidth() : Math.min(d.width, PREF_W);
        int inner = Math.max(40, w - in.left - in.right);
        v.setSize(inner, Integer.MAX_VALUE);
        int h = (int) Math.ceil(v.getPreferredSpan(View.Y_AXIS)) + in.top + in.bottom;
        return new Dimension(Math.min(d.width, PREF_W), h);
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension p = getPreferredSize();
        return new Dimension(40, p.height);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        super.setBounds(x, y, w, h);
        if (w != lastW) {
            lastW = w;
            SwingUtilities.invokeLater(this::revalidate);
        }
    }

    @Override
    public void setText(String text) {
        super.setText(text);
        lastW = -1;
    }
}
