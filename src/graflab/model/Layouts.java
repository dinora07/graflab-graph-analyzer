package graflab.model;

import java.util.Random;

/**
 * Tugunlarni ekranda chiroyli joylashtirish (Fruchterman–Reingold kuch modeli).
 */
public final class Layouts {

    private Layouts() {
    }

    public static void force(Graph g, int iterations) {
        int n = g.n();
        if (n < 2) return;
        Random rnd = new Random(7);
        double[] x = new double[n], y = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = g.pos(i)[0] + (rnd.nextDouble() - 0.5) * 0.01;
            y[i] = g.pos(i)[1] + (rnd.nextDouble() - 0.5) * 0.01;
        }
        double k = Math.sqrt(1.0 / n) * 0.75;
        double t = 0.1;
        for (int it = 0; it < iterations; it++) {
            double[] dx = new double[n], dy = new double[n];
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    double ddx = x[i] - x[j], ddy = y[i] - y[j];
                    double d = Math.max(1e-4, Math.hypot(ddx, ddy));
                    double f = k * k / d;
                    dx[i] += ddx / d * f; dy[i] += ddy / d * f;
                    dx[j] -= ddx / d * f; dy[j] -= ddy / d * f;
                }
            }
            for (Edge e : g.edges()) {
                int a = e.u(), b = e.v();
                double ddx = x[a] - x[b], ddy = y[a] - y[b];
                double d = Math.max(1e-4, Math.hypot(ddx, ddy));
                double f = d * d / k;
                dx[a] -= ddx / d * f; dy[a] -= ddy / d * f;
                dx[b] += ddx / d * f; dy[b] += ddy / d * f;
            }
            for (int i = 0; i < n; i++) {
                dx[i] += (0.5 - x[i]) * 0.5;
                dy[i] += (0.5 - y[i]) * 0.5;
                double l = Math.max(1e-6, Math.hypot(dx[i], dy[i]));
                x[i] += dx[i] / l * Math.min(l, t);
                y[i] += dy[i] / l * Math.min(l, t);
                x[i] = Math.max(0.04, Math.min(0.96, x[i]));
                y[i] = Math.max(0.04, Math.min(0.96, y[i]));
            }
            t = Math.max(0.002, t * 0.985);
        }
        // natijani butun maydonga yoyamiz
        double minX = 1, maxX = 0, minY = 1, maxY = 0;
        for (int i = 0; i < n; i++) {
            minX = Math.min(minX, x[i]); maxX = Math.max(maxX, x[i]);
            minY = Math.min(minY, y[i]); maxY = Math.max(maxY, y[i]);
        }
        for (int i = 0; i < n; i++) {
            double nx = maxX - minX < 1e-6 ? 0.5 : 0.06 + 0.88 * (x[i] - minX) / (maxX - minX);
            double ny = maxY - minY < 1e-6 ? 0.5 : 0.06 + 0.88 * (y[i] - minY) / (maxY - minY);
            g.setPos(i, nx, ny);
        }
    }
}
