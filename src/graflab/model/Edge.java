package graflab.model;

/**
 * Grafning bitta qirrasi: u va v tugunlar orasidagi bog'lanish, w — og'irligi.
 */
public record Edge(int u, int v, double w) {

    /** Qirra berilgan tugunga tutashganmi? */
    public boolean touches(int node) {
        return u == node || v == node;
    }
}
