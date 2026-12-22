package graflab.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Yuqori sarlavha: logotip, dastur nomi, mavzu va belgilar; pastida rangli chiziq.
 */
public class HeaderPanel extends JPanel {

    public HeaderPanel(Runnable onDemo) {
        super(new BorderLayout(14, 0));
        setBackground(Color.WHITE);
        setBorder(Theme.pad(12, 20, 16, 20));

        JPanel left = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.add(new Logo());
        JPanel titles = Theme.transparent(new GridLayout(2, 1, 0, 0));
        titles.add(Theme.label("GRAF MARKAZIYLIGI TAHLILCHISI", Font.BOLD, 21, Theme.TEXT));
        titles.add(Theme.label("Barcha juftliklar orasidagi bog'lanish darajasini aniqlash va graf markaziyligini hisoblash algoritmlari",
                Font.PLAIN, 13, Theme.MUTED));
        left.add(titles);
        add(left, BorderLayout.WEST);

        JPanel right = Theme.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        right.add(new Pill("Algoritmlarni loyihalash", Theme.YELLOW));
        right.add(new Pill("Sharipova Dinora · 3-kurs", Theme.PINK));
        ModernButton demo = new ModernButton("Namoyish rejimi  →", Theme.PINK);
        demo.addActionListener(e -> onDemo.run());
        right.add(demo);
        add(right, BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        int h = getHeight(), w = getWidth();
        Color[] cs = Theme.PALETTE;
        int seg = w / 4;
        for (int i = 0; i < 4; i++) {
            Color a = new Color[]{Theme.RED, Theme.PINK, Theme.YELLOW, Theme.GREEN}[i];
            Color b = new Color[]{Theme.PINK, Theme.YELLOW, Theme.GREEN, Theme.GREEN}[i];
            g.setPaint(new GradientPaint(i * seg, 0, a, (i + 1) * seg, 0, b));
            g.fillRect(i * seg, h - 4, i == 3 ? w - 3 * seg : seg, 4);
        }
        g.dispose();
    }

    /** Graf ko'rinishidagi gradientli logotip. */
    static class Logo extends JComponent {
        Logo() {
            setPreferredSize(new Dimension(50, 50));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.hq(g);
            g.setPaint(new GradientPaint(0, 0, Theme.RED, 50, 50, Theme.YELLOW));
            g.fill(new RoundRectangle2D.Double(0, 0, 50, 50, 16, 16));
            g.setPaint(new GradientPaint(0, 50, Theme.alpha(Theme.PINK, 200), 50, 0, Theme.alpha(Theme.GREEN, 120)));
            g.fill(new RoundRectangle2D.Double(0, 0, 50, 50, 16, 16));
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double[][] p = {{14, 15}, {36, 13}, {13, 36}, {37, 36}};
            for (double[] q : p) g.draw(new Line2D.Double(25, 25, q[0], q[1]));
            g.fill(new Ellipse2D.Double(19, 19, 12, 12));
            for (double[] q : p) g.fill(new Ellipse2D.Double(q[0] - 4.5, q[1] - 4.5, 9, 9));
            g.dispose();
        }
    }
}
