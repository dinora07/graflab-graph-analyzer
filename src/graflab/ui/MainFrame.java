package graflab.ui;

import graflab.algo.AnalysisResult;
import graflab.algo.GraphAnalyzer;
import graflab.model.Graph;
import graflab.model.Samples;
import graflab.ui.GraphPanel.ColorMode;
import graflab.ui.tabs.*;

import javax.swing.*;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Asosiy oyna: chapda boshqaruv, markazda graf va algoritm bo'limlari, o'ngda natijalar.
 * Barcha panellar AppContext orqali bog'lanadi.
 */
public class MainFrame extends JFrame implements AppContext {

    private Graph graph;
    private AnalysisResult result;
    private double damping = 0.85;

    private final GraphPanel graphPanel;
    private final ControlPanel control;
    private final ResultPanel results;
    private final TabsPanel tabs = new TabsPanel();
    private final CentralityTab centralityTab;
    private final FloydTab floydTab;
    private final ConnectivityTab connectivityTab;
    private final RobustnessTab robustnessTab;
    private final PageRankTab pageRankTab;
    private final DemoBar demo = new DemoBar();

    public MainFrame(String sampleKey) {
        super("Graf markaziyligi tahlilchisi — Barcha juftliklar orasidagi bog'lanish darajasi");
        graph = Samples.build(sampleKey);
        result = GraphAnalyzer.analyze(graph, damping);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        graphPanel = new GraphPanel(this);
        control = new ControlPanel(this);
        results = new ResultPanel(this);
        centralityTab = new CentralityTab(this);
        floydTab = new FloydTab(this);
        connectivityTab = new ConnectivityTab(this);
        robustnessTab = new RobustnessTab(this);
        pageRankTab = new PageRankTab(this);
        tabs.addTab(centralityTab);
        tabs.addTab(floydTab);
        tabs.addTab(connectivityTab);
        tabs.addTab(robustnessTab);
        tabs.addTab(pageRankTab);
        tabs.addTab(new TheoryTab(this));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(new HeaderPanel(demo::start), BorderLayout.NORTH);

        JPanel body = Theme.transparent(new BorderLayout(14, 0));
        body.setBorder(Theme.pad(14, 14, 14, 14));
        body.add(side(control, 310), BorderLayout.WEST);
        body.add(side(results, 330), BorderLayout.EAST);

        JPanel center = Theme.transparent(new BorderLayout(0, 10));
        demo.setVisible(false);
        center.add(demo, BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, graphPanel, tabs);
        split.setResizeWeight(0.48);
        split.setBorder(null);
        split.setOpaque(false);
        split.setDividerSize(12);
        split.setContinuousLayout(true);
        split.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        Theme.hq(g);
                        g.setColor(Theme.BORDER);
                        int w = 46, x = (getWidth() - w) / 2;
                        g.fillRoundRect(x, getHeight() / 2 - 2, w, 4, 4, 4);
                        g.dispose();
                    }
                };
            }
        });
        graphPanel.setMinimumSize(new Dimension(300, 260));
        tabs.setMinimumSize(new Dimension(300, 240));
        center.add(split, BorderLayout.CENTER);
        body.add(center, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        refreshAll("Tayyor: «" + sampleKey + "» namunasi yuklandi va tahlil qilindi");
        setMinimumSize(new Dimension(1280, 780));
        setSize(1600, 950);
        setLocationRelativeTo(null);
    }

    private static JScrollPane side(JComponent c, int w) {
        JScrollPane sp = ScrollBox.of(c);
        sp.setPreferredSize(new Dimension(w, 100));
        return sp;
    }

    // ------------------------------------------------------------ AppContext

    @Override
    public Graph graph() {
        return graph;
    }

    @Override
    public AnalysisResult result() {
        return result;
    }

    @Override
    public GraphPanel graphPanel() {
        return graphPanel;
    }

    @Override
    public void graphChanged(String message) {
        try {
            result = GraphAnalyzer.analyze(graph, damping);
            graphPanel.setRemoved(-1);
            graphPanel.clearHighlights();
            refreshAll(message);
        } catch (RuntimeException ex) {
            status("Xatolik: " + ex.getMessage(), true);
        }
    }

    private void refreshAll(String message) {
        control.sync();
        results.update();
        tabs.refreshAll();
        int top = result.top();
        if (top >= 0) graphPanel.setVerdict("Eng markaziy: " + graph.label(top), Theme.RED);
        else graphPanel.setVerdict(null, Theme.RED);
        graphPanel.repaint();
        if (message != null) status(message + "  ·  " + String.format("%.1f ms", result.totalMs()), false);
    }

    @Override
    public void setGraph(Graph g, String message) {
        graph = g;
        graphPanel.resetAll();
        graphChanged(message);
    }

    @Override
    public void status(String message, boolean error) {
        control.setStatus(message, error);
    }

    @Override
    public double damping() {
        return damping;
    }

    @Override
    public void setDamping(double d) {
        if (Math.abs(d - damping) < 1e-9) return;
        damping = d;
        graphChanged(String.format("PageRank qayta hisoblandi: d = %.2f", d));
    }

    @Override
    public void simulateFailure(int node) {
        if (node < 0 || node >= graph.n()) return;
        tabs.select(robustnessTab.title());
        robustnessTab.simulate(node);
        status("Simulyatsiya: «" + graph.label(node) + "» ishdan chiqarildi (graf o'zgarmadi — «Tiklash»)", false);
    }

    @Override
    public void showTab(String name) {
        tabs.select(name);
    }

    private void loadSample(String key) {
        setGraph(Samples.build(key), null);
    }

    // ------------------------------------------------------------ namoyish rejimi

    private record Step(String title, String text, Runnable action) {
    }

    /** Dasturni jonli ko'rsatish uchun qadamma-qadam ssenariy. */
    private class DemoBar extends RoundedPanel {
        private final List<Step> steps = new ArrayList<>();
        private final JLabel num = Theme.label("", Font.BOLD, 12, Color.WHITE);
        private final JLabel title = Theme.label("", Font.BOLD, 16, Theme.TEXT);
        private final JLabel text = Theme.wrap("", 13, Theme.TEXT);
        private final ModernButton back = ModernButton.ghost("← Orqaga");
        private final ModernButton next = new ModernButton("Keyingi →", Theme.PINK);
        private int i;

        DemoBar() {
            super(new BorderLayout(14, 0));
            accent(Theme.PINK, false);
            fill(Theme.mix(Theme.PINK, Color.WHITE, .94));
            setBorder(Theme.pad(12, 20, 12, 14));
            JPanel left = Theme.transparent(new BorderLayout(0, 4));
            JPanel tl = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
            num.setOpaque(true);
            num.setBackground(Theme.PINK);
            num.setBorder(Theme.pad(3, 9, 3, 9));
            tl.add(num);
            tl.add(title);
            left.add(tl, BorderLayout.NORTH);
            left.add(text, BorderLayout.CENTER);
            add(left, BorderLayout.CENTER);
            JPanel btns = Theme.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            ModernButton close = ModernButton.ghost("Yopish  ×");
            back.addActionListener(e -> show(i - 1));
            next.addActionListener(e -> {
                if (i + 1 < steps.size()) show(i + 1);
                else stop();
            });
            close.addActionListener(e -> stop());
            btns.add(back);
            btns.add(next);
            btns.add(close);
            JPanel bw = Theme.transparent(new GridBagLayout());
            bw.add(btns);
            add(bw, BorderLayout.EAST);
            build();
        }

        private void build() {
            steps.add(new Step("Graf — tugunlar va qirralar",
                    "Ijtimoiy tarmoq: har bir tugun — odam, qirra — tanishlik. Dastur bitta tugma bilan 7 ta algoritmni bajaradi: "
                            + "o'ngda <b>eng markaziy tugun</b> va ko'rsatkichlar paydo bo'ladi.",
                    () -> {
                        loadSample("social");
                        centralityTab.setModeByName(ColorMode.PALETTE);
                        showTab(centralityTab.title());
                    }));
            steps.add(new Step("Bog'lanish darajasi (Degree)",
                    "Tugun rangi va o'lchami — darajasiga mos. <b>A</b> 5 ta tugun bilan bevosita bog'langan: deg(A) = 5, C<sub>D</sub>(A) = 5/5 = 1.",
                    () -> centralityTab.setModeByName(ColorMode.DEGREE)));
            steps.add(new Step("Betweenness — «ko'prik» tugun",
                    "B, C, D bir-biriga faqat <b>A</b> orqali yetadi — eng qisqa yo'llarning aksariyati A dan o'tadi. Brandes algoritmi O(V·E).",
                    () -> centralityTab.setModeByName(ColorMode.BETWEENNESS)));
            steps.add(new Step("Floyd–Warshall qadamma-qadam",
                    "Har bir k qadamda <b>d[i][j] = min(d[i][j], d[i][k] + d[k][j])</b>. Pushti kataklar — qisqaroq yo'l topilgan joylar. "
                            + "A→B to'g'ridan 4 emas — C orqali ham tekshiriladi.",
                    () -> {
                        loadSample("floyd");
                        showTab(floydTab.title());
                        floydTab.autoPlay();
                    }));
            steps.add(new Step("Eng qisqa yo'lni topish",
                    "Shahar yo'llari (og'irlikli). Floyd–Warshall natijasidan yo'l tiklanadi va grafda yuguruvchi chiziq bilan ko'rsatiladi. "
                            + "Matritsadagi istalgan katakni bosib ko'ring.",
                    () -> {
                        loadSample("city");
                        showTab(floydTab.title());
                        floydTab.pathDemo(0, graph.n() - 1);
                    }));
            steps.add(new Step("Juftliklar bog'lanish darajasi λ(u,v)",
                    "Ikki klaster bitta ko'prik bilan ulangan. Klaster ichida λ katta, klasterlar orasida <b>λ = 1</b> — "
                            + "bitta qirra uzilsa aloqa yo'qoladi. Grafda mustaqil yo'llar (Menger) ko'rsatilgan.",
                    () -> {
                        loadSample("bridge");
                        showTab(connectivityTab.title());
                        connectivityTab.demoPair();
                    }));
            steps.add(new Step("Barqarorlik: tugun ishdan chiqsa?",
                    "Eng kritik tugun olib tashlandi: graf bo'laklarga ajraldi, samaradorlik keskin tushdi. "
                            + "Grafdagi istalgan tugunni o'ng tugma bilan bosib ham sinash mumkin.",
                    () -> {
                        loadSample("robust");
                        AnalysisResult r = result;
                        int v = r.cuts.articulation().isEmpty() ? r.top() : AnalysisResult.argmax(r.betweenness);
                        simulateFailure(v);
                    }));
            steps.add(new Step("PageRank — yo'naltirilgan graf",
                    "Ko'p va muhim havola olgan sahifa yuqori baholanadi. Chapda iteratsiyalar bo'yicha yaqinlashish, "
                            + "d slayderini surib natija qanday o'zgarishini ko'ring.",
                    () -> {
                        loadSample("pagerank");
                        showTab(pageRankTab.title());
                    }));
            steps.add(new Step("Real misol: O'zbekiston yo'l tarmog'i",
                    "14 shahar, masofalar km da. Umumiy ball bo'yicha eng markaziy shahar o'ngda ko'rsatilgan — "
                            + "logistika markazini tanlashda aynan shu tahlil qo'llaniladi.",
                    () -> {
                        loadSample("uz");
                        showTab(centralityTab.title());
                        centralityTab.setModeByName(ColorMode.PALETTE);
                    }));
        }

        void start() {
            setVisible(true);
            show(0);
            revalidate();
        }

        void stop() {
            setVisible(false);
            getParent().revalidate();
            status("Namoyish yakunlandi — endi o'zingiz sinab ko'ring", false);
        }

        void show(int k) {
            if (k < 0 || k >= steps.size()) return;
            i = k;
            Step s = steps.get(k);
            num.setText((k + 1) + " / " + steps.size());
            title.setText(s.title());
            text.setText("<html>" + s.text() + "</html>");
            back.setEnabled(k > 0);
            next.setText(k + 1 < steps.size() ? "Keyingi →" : "Tugatish");
            s.action().run();
            status("Namoyish " + (k + 1) + "/" + steps.size() + ": " + s.title(), false);
        }
    }
}
