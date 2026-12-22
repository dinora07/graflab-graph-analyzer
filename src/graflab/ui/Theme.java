package graflab.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dastur dizayni: ranglar, shriftlar va yordamchi metodlar.
 * Asos — oq; urg'u ranglari — qizil, sariq, yashil, pushti.
 */
public final class Theme {

    public static final Color BG = new Color(0xF3F4F8);
    public static final Color CARD = Color.WHITE;
    public static final Color SOFT = new Color(0xF6F7FA);
    public static final Color BORDER = new Color(0xE3E5EC);
    public static final Color TEXT = new Color(0x1F2333);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color EDGE = new Color(0xB4B8C5);

    public static final Color RED = new Color(0xEF4444);
    public static final Color YELLOW = new Color(0xF59E0B);
    public static final Color GREEN = new Color(0x10B981);
    public static final Color PINK = new Color(0xEC4899);
    public static final Color[] PALETTE = {RED, YELLOW, GREEN, PINK};

    public static final String FAMILY = pickFamily();
    public static final String MONO = "Consolas";

    private Theme() {
    }

    private static String pickFamily() {
        String[] names = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String want : new String[]{"Segoe UI", "Inter", "Arial"})
            for (String n : names) if (n.equalsIgnoreCase(want)) return n;
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(FAMILY, style, 1).deriveFont(style, size);
    }

    public static Font mono(int style, float size) {
        return new Font(MONO, style, 1).deriveFont(style, size);
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    public static Color mix(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Juda och fon (kartochkalar uchun). */
    public static Color tint(Color c) {
        return mix(c, Color.WHITE, 0.9);
    }

    public static Color darker(Color c) {
        return mix(c, Color.BLACK, 0.22);
    }

    /** Issiqlik shkalasi: yashil (past) -> sariq -> pushti -> qizil (yuqori). */
    public static Color heat(double t) {
        t = Math.max(0, Math.min(1, t));
        double[] at = {0, .38, .7, 1};
        Color[] cs = {GREEN, YELLOW, PINK, RED};
        for (int i = 1; i < at.length; i++)
            if (t <= at[i]) return mix(cs[i - 1], cs[i], (t - at[i - 1]) / (at[i] - at[i - 1]));
        return RED;
    }

    public static boolean isLight(Color c) {
        return (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255 > 0.66;
    }

    public static void hq(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    /** Ko'p qatorli matn (HTML bilan avtomatik o'raladi). */
    public static JLabel wrap(String html, float size, Color color) {
        JLabel l = new WrapLabel("<html>" + html + "</html>");
        l.setFont(font(Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    public static JPanel row(int gap, Component... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        for (Component c : cs) p.add(c);
        return p;
    }

    public static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    public static EmptyBorder pad(int t, int l, int b, int r) {
        return new EmptyBorder(t, l, b, r);
    }

    public static void styleField(JComponent c) {
        c.setFont(font(Font.PLAIN, 13));
        c.setForeground(TEXT);
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(BORDER, 10), pad(5, 8, 5, 8)));
    }

    public static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
