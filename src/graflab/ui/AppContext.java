package graflab.ui;

import graflab.algo.AnalysisResult;
import graflab.model.Graph;

/**
 * Panellar o'zaro bog'lanadigan umumiy interfeys (MainFrame amalga oshiradi).
 */
public interface AppContext {

    Graph graph();

    AnalysisResult result();

    GraphPanel graphPanel();

    /** Graf o'zgardi: qayta tahlil qilish va barcha panellarni yangilash. */
    void graphChanged(String message);

    /** Yangi graf yuklash (namunadan, matndan, tasodifiy). */
    void setGraph(Graph g, String message);

    void status(String message, boolean error);

    double damping();

    void setDamping(double d);

    /** Tugunni ishdan chiqarish simulyatsiyasi (Barqarorlik bo'limi). */
    void simulateFailure(int node);

    void showTab(String name);
}
